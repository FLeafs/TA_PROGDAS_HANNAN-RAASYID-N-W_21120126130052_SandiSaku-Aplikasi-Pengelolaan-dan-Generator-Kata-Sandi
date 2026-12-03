package id.frostyice.sandisaku;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.InputStream;

public class Main extends Application {

    private ArrayManager daftarAkun = new ArrayManager(100);
    private ArrayManager undoStack = new ArrayManager(50);

    private Stage primaryStage;
    private Image appIcon;
    private VBox accountListContainer;
    private TextField inputCari;
    private Button undoButton;

    // Method utama yang dijalankan JavaFX saat aplikasi dimulai
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        muatFontGoogleSans();
        muatIkonAplikasi();
        if (appIcon != null) {
            primaryStage.getIcons().add(appIcon);
        }

        StackPane root = new StackPane();
        root.getStyleClass().add("app-root");
        root.setPadding(new Insets(20));

        VBox mainCard = new VBox(16);
        mainCard.getStyleClass().add("main-card");
        mainCard.setMaxWidth(440);
        mainCard.setPrefWidth(440);
        mainCard.setPadding(new Insets(26, 22, 22, 22));

        VBox header = createHeader();

        // Baris subjudul dan kolom pencarian ringkas
        Label sectionLabel = new Label("Akun Tersimpan");
        sectionLabel.getStyleClass().add("section-title");

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        inputCari = new TextField();
        inputCari.setPromptText("Cari akun...");
        inputCari.setPrefWidth(165);
        inputCari.getStyleClass().add("search-field");
        inputCari.textProperty().addListener((obs, lama, baru) -> renderAccountList());

        HBox sectionRow = new HBox(10, sectionLabel, headerSpacer, inputCari);
        sectionRow.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(sectionRow, new Insets(4, 0, -2, 2));

        accountListContainer = new VBox(10);
        ScrollPane scrollPane = new ScrollPane(accountListContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("account-scroll");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        // Baris tombol bawah bergaya Phantom Wallet (+ Tambah Akun & Undo)
        Button addButton = new Button("+ Tambah Akun");
        addButton.getStyleClass().add("btn-primary");
        addButton.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(addButton, Priority.ALWAYS);
        addButton.setOnAction(e -> bukaPopupForm(null, -1, false));

        undoButton = new Button("Undo");
        undoButton.getStyleClass().add("btn-secondary");
        undoButton.setDisable(true);
        undoButton.setOnAction(e -> handleUndo());

        HBox bottomButtons = new HBox(10, addButton, undoButton);
        bottomButtons.setAlignment(Pos.CENTER);
        VBox.setMargin(bottomButtons, new Insets(4, 0, 0, 0));

        mainCard.getChildren().addAll(header, sectionRow, scrollPane, bottomButtons);
        root.getChildren().add(mainCard);

        renderAccountList();

        Scene scene = new Scene(root, 480, 700);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        primaryStage.setTitle("Sandi Saku");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    // Membuat bagian header terpusat berisi logo outline, judul Sandi Saku, dan subjudul
    private VBox createHeader() {
        HBox logoTitleRow = new HBox(16);
        logoTitleRow.setAlignment(Pos.CENTER);
        logoTitleRow.setPadding(new Insets(4, 0, 4, 0));

        ImageView iconView = new ImageView();
        InputStream logoStream = getClass().getResourceAsStream("/logo.png");
        if (logoStream != null) {
            Image logoImg = new Image(logoStream);
            iconView.setImage(logoImg);
            iconView.setFitWidth(76);
            iconView.setPreserveRatio(true);
            iconView.setSmooth(true);
            iconView.setEffect(new DropShadow(20, Color.rgb(171, 159, 242, 0.22)));
        }

        Label titleLine1 = new Label("Sandi");
        titleLine1.getStyleClass().add("app-title");
        Label titleLine2 = new Label("Saku");
        titleLine2.getStyleClass().add("app-title");

        VBox titleBox = new VBox(-10, titleLine1, titleLine2);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        logoTitleRow.getChildren().addAll(iconView, titleBox);

        Label subtitleLabel = new Label("Pengelolaan & Generator Kata Sandi");
        subtitleLabel.getStyleClass().add("app-subtitle");

        VBox headerContainer = new VBox(4, logoTitleRow, subtitleLabel);
        headerContainer.setAlignment(Pos.CENTER);
        headerContainer.setPadding(new Insets(0, 0, 4, 0));
        return headerContainer;
    }

    // Menampilkan daftar kartu akun yang sesuai dengan filter pencarian
    private void renderAccountList() {
        accountListContainer.getChildren().clear();
        String kataKunci = (inputCari == null || inputCari.getText() == null)
                ? "" : inputCari.getText().toLowerCase().trim();

        if (daftarAkun.isEmpty()) {
            Label emptyLabel = new Label("Belum ada akun tersimpan");
            emptyLabel.getStyleClass().add("empty-label");
            emptyLabel.setMaxWidth(Double.MAX_VALUE);
            emptyLabel.setAlignment(Pos.CENTER);
            emptyLabel.setPadding(new Insets(40, 0, 0, 0));
            accountListContainer.getChildren().add(emptyLabel);
            undoButton.setDisable(undoStack.isEmpty());
            return;
        }

        int jumlahTampil = 0;
        for (int i = 0; i < daftarAkun.size(); i++) {
            AccountManager acc = (AccountManager) daftarAkun.get(i);
            boolean cocok = kataKunci.isEmpty()
                    || acc.getLabel().toLowerCase().contains(kataKunci)
                    || acc.getUsername().toLowerCase().contains(kataKunci);
            if (cocok) {
                accountListContainer.getChildren().add(createAccountCard(acc, i));
                jumlahTampil++;
            }
        }

        if (jumlahTampil == 0) {
            Label noMatchLabel = new Label("Akun tidak ditemukan");
            noMatchLabel.getStyleClass().add("empty-label");
            noMatchLabel.setMaxWidth(Double.MAX_VALUE);
            noMatchLabel.setAlignment(Pos.CENTER);
            noMatchLabel.setPadding(new Insets(30, 0, 0, 0));
            accountListContainer.getChildren().add(noMatchLabel);
        }

        undoButton.setDisable(undoStack.isEmpty());
    }

    // Membuat satu kartu akun tanpa ikon dengan nama, titik sandi, Salin, dan Edit
    private HBox createAccountCard(AccountManager acc, int index) {
        HBox card = new HBox(10);
        card.getStyleClass().add("account-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setCursor(Cursor.HAND);
        card.setOnMouseClicked(e -> bukaPopupForm(acc, index, true));

        Label platformLabel = new Label(acc.getLabel());
        platformLabel.getStyleClass().add("platform-name");

        Label userLabel = new Label(acc.getUsername());
        userLabel.getStyleClass().add("username-text");
        userLabel.setMaxWidth(175);

        VBox infoBox = new VBox(2, platformLabel, userLabel);
        infoBox.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label passwordLabel = new Label("•••••••••");
        passwordLabel.getStyleClass().add("password-dots");
        passwordLabel.setMinWidth(Region.USE_PREF_SIZE);

        Button copyBtn = new Button("Salin");
        copyBtn.getStyleClass().add("btn-action");
        copyBtn.setOnAction(e -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(acc.getPassword());
            Clipboard.getSystemClipboard().setContent(content);

            copyBtn.setText("Disalin");
            copyBtn.getStyleClass().setAll("btn-action-copied");
            PauseTransition pause = new PauseTransition(Duration.seconds(1.2));
            pause.setOnFinished(ev -> {
                copyBtn.setText("Salin");
                copyBtn.getStyleClass().setAll("btn-action");
            });
            pause.play();
        });

        Button editBtn = new Button("Edit");
        editBtn.getStyleClass().add("btn-action");
        editBtn.setOnAction(e -> bukaPopupForm(acc, index, false));

        HBox actionBox = new HBox(6, passwordLabel, copyBtn, editBtn);
        actionBox.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(infoBox, spacer, actionBox);
        return card;
    }

    // Memuat font Google Sans dari folder resources agar dapat dipakai di CSS
    private void muatFontGoogleSans() {
        InputStream regularStream = getClass().getResourceAsStream("/fonts/GoogleSans-Regular.ttf");
        if (regularStream != null) {
            Font.loadFont(regularStream, 14);
        }
        InputStream boldStream = getClass().getResourceAsStream("/fonts/GoogleSans-Bold.ttf");
        if (boldStream != null) {
            Font.loadFont(boldStream, 14);
        }
    }

    // Memuat ikon persegi aplikasi untuk toolbar dan taskbar jendela
    private void muatIkonAplikasi() {
        InputStream appIconStream = getClass().getResourceAsStream("/app-icon.jpg");
        if (appIconStream != null) {
            appIcon = new Image(appIconStream);
        }
    }

    // Membuka jendela popup modal untuk menambah, mengedit, atau menghapus akun

    private void bukaPopupForm(AccountManager akunEdit, int indeks, boolean viewOnly) {
        boolean modeEdit = (akunEdit != null && indeks >= 0);

        Stage popupStage = new Stage();
        popupStage.setTitle((viewOnly && modeEdit) ? "Detail Akun - " + akunEdit.getLabel()
                : (modeEdit ? "Edit Akun - " + akunEdit.getLabel() : "Tambah Akun Baru"));
        popupStage.initModality(Modality.APPLICATION_MODAL);
        popupStage.initOwner(primaryStage);
        popupStage.setResizable(false);
        if (appIcon != null) {
            popupStage.getIcons().add(appIcon);
        }

        Label judulPopup = new Label(viewOnly ? "Detail Akun" : (modeEdit ? "Detail & Edit Akun" : "Tambah Akun Baru"));
        judulPopup.getStyleClass().add("popup-title");

        Label subPopup = new Label(viewOnly
                ? "Lihat informasi dan kata sandi akun yang tersimpan."
                : (modeEdit
                        ? "Ubah, lihat sandi, atau hapus data akun yang dipilih."
                        : "Masukkan detail akun atau gunakan generator sandi."));
        subPopup.getStyleClass().add("popup-subtitle");
        VBox headerPopup = new VBox(3, judulPopup, subPopup);

        TextField txtLabel = new TextField(modeEdit ? akunEdit.getLabel() : "");
        txtLabel.setPromptText("Contoh: Google, GitHub");
        txtLabel.getStyleClass().add("popup-input");
        txtLabel.setEditable(!viewOnly);

        TextField txtUsername = new TextField(modeEdit ? akunEdit.getUsername() : "");
        txtUsername.setPromptText("Email atau @username");
        txtUsername.getStyleClass().add("popup-input");
        txtUsername.setEditable(!viewOnly);

        PasswordField txtPassword = new PasswordField();
        txtPassword.setPromptText("Kata sandi");
        txtPassword.getStyleClass().add("popup-input");
        txtPassword.setEditable(!viewOnly);
        if (modeEdit) txtPassword.setText(akunEdit.getPassword());

        TextField txtPasswordTeks = new TextField();
        txtPasswordTeks.setPromptText("Kata sandi");
        txtPasswordTeks.getStyleClass().add("popup-input");
        txtPasswordTeks.setEditable(!viewOnly);
        txtPasswordTeks.setManaged(false);
        txtPasswordTeks.setVisible(false);
        if (modeEdit) txtPasswordTeks.setText(akunEdit.getPassword());

        Label lblKekuatan = new Label("Kekuatan: Kosong");
        lblKekuatan.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

        Runnable updateKekuatan = () -> {
            String pass = txtPassword.isVisible() ? txtPassword.getText() : txtPasswordTeks.getText();
            String status = PasswordManager.checkStrength(pass);
            lblKekuatan.setText("Kekuatan: " + status);
            if (status.equals("Kuat")) {
                lblKekuatan.setTextFill(Color.web("#4ADE80"));
            } else if (status.equals("Sedang")) {
                lblKekuatan.setTextFill(Color.web("#FBBF24"));
            } else if (status.equals("Lemah")) {
                lblKekuatan.setTextFill(Color.web("#F85149"));
            } else {
                lblKekuatan.setTextFill(Color.web("#71717A"));
            }
        };

        txtPassword.textProperty().addListener((obs, lama, baru) -> {
            if (!txtPasswordTeks.isVisible()) txtPasswordTeks.setText(baru);
            updateKekuatan.run();
        });
        txtPasswordTeks.textProperty().addListener((obs, lama, baru) -> {
            if (txtPasswordTeks.isVisible()) txtPassword.setText(baru);
            updateKekuatan.run();
        });

        CheckBox chkLihat = new CheckBox("Tampilkan Kata Sandi");
        chkLihat.setTextFill(Color.web("#A1A1AA"));
        chkLihat.setCursor(Cursor.HAND);
        chkLihat.setOnAction(e -> {
            if (chkLihat.isSelected()) {
                txtPasswordTeks.setText(txtPassword.getText());
                txtPasswordTeks.setVisible(true);
                txtPasswordTeks.setManaged(true);
                txtPassword.setVisible(false);
                txtPassword.setManaged(false);
            } else {
                txtPassword.setText(txtPasswordTeks.getText());
                txtPassword.setVisible(true);
                txtPassword.setManaged(true);
                txtPasswordTeks.setVisible(false);
                txtPasswordTeks.setManaged(false);
            }
        });

        Region spacerPass = new Region();
        HBox.setHgrow(spacerPass, Priority.ALWAYS);
        HBox barisInfoPass = new HBox(chkLihat, spacerPass, lblKekuatan);
        barisInfoPass.setAlignment(Pos.CENTER_LEFT);
        updateKekuatan.run();

        // Bagian Generator Sandi Acak
        VBox boxGen = new VBox(8);
        boxGen.setPadding(new Insets(12));
        boxGen.getStyleClass().add("gen-box");

        Label lblGenJudul = new Label("Generator Sandi");
        lblGenJudul.getStyleClass().add("popup-label");

        Label lblPjg = new Label("Panjang:");
        lblPjg.setTextFill(Color.web("#8E8E93"));

        TextField txtPanjang = new TextField("12");
        txtPanjang.setPrefWidth(48);
        txtPanjang.setAlignment(Pos.CENTER);
        txtPanjang.getStyleClass().add("popup-input");

        CheckBox chkBesar = buatCheckOpsi("A-Z");
        CheckBox chkKecil = buatCheckOpsi("a-z");
        CheckBox chkAngka = buatCheckOpsi("0-9");
        CheckBox chkSimbol = buatCheckOpsi("!@#");

        HBox barisOpsi = new HBox(8, lblPjg, txtPanjang, chkBesar, chkKecil, chkAngka, chkSimbol);
        barisOpsi.setAlignment(Pos.CENTER_LEFT);

        Button btnAcak = new Button("Generate Sandi");
        btnAcak.getStyleClass().add("btn-secondary");
        btnAcak.setMaxWidth(Double.MAX_VALUE);
        btnAcak.setPadding(new Insets(8, 14, 8, 14));
        btnAcak.setOnAction(e -> {
            int pjg;
            try {
                pjg = Integer.parseInt(txtPanjang.getText().trim());
            } catch (NumberFormatException ex) {
                tampilkanAlert(Alert.AlertType.WARNING, "Peringatan", "Panjang sandi harus berupa angka!");
                return;
            }
            if (pjg < 8 || pjg > 64) {
                tampilkanAlert(Alert.AlertType.WARNING, "Peringatan", "Panjang sandi harus antara 8 hingga 64 karakter.");
                return;
            }
            if (!chkBesar.isSelected() && !chkKecil.isSelected() && !chkAngka.isSelected() && !chkSimbol.isSelected()) {
                tampilkanAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih minimal satu kelompok karakter!");
                return;
            }
            String gen = PasswordManager.generate(pjg, chkBesar.isSelected(), chkKecil.isSelected(), chkAngka.isSelected(), chkSimbol.isSelected());
            txtPassword.setText(gen);
            txtPasswordTeks.setText(gen);
            updateKekuatan.run();
        });

        boxGen.getChildren().addAll(lblGenJudul, barisOpsi, btnAcak);

        // Tombol Aksi Modal Popup
        HBox barisAksi = new HBox(10);
        barisAksi.setAlignment(Pos.CENTER_RIGHT);
        barisAksi.setPadding(new Insets(6, 0, 0, 0));

        if (modeEdit) {
            Button btnHapus = new Button("Hapus");
            btnHapus.getStyleClass().add("btn-danger");
            btnHapus.setOnAction(e -> {
                simpanSnapshotUndo();
                daftarAkun.remove(indeks);
                renderAccountList();
                popupStage.close();
            });

            Button btnSimpan = new Button("Simpan");
            btnSimpan.getStyleClass().add("btn-primary");
            btnSimpan.setPadding(new Insets(10, 22, 10, 22));
            btnSimpan.setOnAction(e -> {
                String l = txtLabel.getText().trim();
                String u = txtUsername.getText().trim();
                String p = txtPassword.isVisible() ? txtPassword.getText() : txtPasswordTeks.getText();
                if (l.isEmpty() || u.isEmpty() || p.isEmpty()) {
                    tampilkanAlert(Alert.AlertType.WARNING, "Peringatan", "Semua kolom wajib diisi!");
                    return;
                }
//                simpanSnapshotUndo();
                akunEdit.setLabel(l);
                akunEdit.setUsername(u);
                akunEdit.setPassword(p);
                renderAccountList();
                popupStage.close();
            });

            Region spacerAksi = new Region();
            HBox.setHgrow(spacerAksi, Priority.ALWAYS);
            barisAksi.getChildren().addAll(btnHapus, spacerAksi, btnSimpan);
        } else {
            Button btnBatal = new Button("Batal");
            btnBatal.getStyleClass().add("btn-secondary");
            btnBatal.setPadding(new Insets(10, 18, 10, 18));
            btnBatal.setOnAction(e -> popupStage.close());

            Button btnSimpan = new Button("Simpan");
            btnSimpan.getStyleClass().add("btn-primary");
            btnSimpan.setPadding(new Insets(10, 22, 10, 22));
            btnSimpan.setOnAction(e -> {
                String l = txtLabel.getText().trim();
                String u = txtUsername.getText().trim();
                String p = txtPassword.isVisible() ? txtPassword.getText() : txtPasswordTeks.getText();
                if (l.isEmpty() || u.isEmpty() || p.isEmpty()) {
                    tampilkanAlert(Alert.AlertType.WARNING, "Peringatan", "Semua kolom wajib diisi!");
                    return;
                }
//                simpanSnapshotUndo();
                daftarAkun.push(new AccountManager(l, u, p));
                renderAccountList();
                popupStage.close();
            });

            barisAksi.getChildren().addAll(btnBatal, btnSimpan);
        }

        VBox layoutPopup = new VBox(10,
                headerPopup,
                buatPopupLabel("Platform"), txtLabel,
                buatPopupLabel("Username"), txtUsername,
                buatPopupLabel("Kata Sandi"), txtPassword, txtPasswordTeks,
                barisInfoPass
        );
        if (!viewOnly) {
            layoutPopup.getChildren().addAll(boxGen, barisAksi);
        } else {
            HBox closeAksi = new HBox(10);
            closeAksi.setAlignment(Pos.CENTER);
            closeAksi.setPadding(new Insets(6, 0, 0, 0));

            Button btnClose = new Button("Close");
            btnClose.getStyleClass().add("btn-primary");
            btnClose.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(btnClose, Priority.ALWAYS);
            btnClose.setPadding(new Insets(10, 22, 10, 22));
            btnClose.setOnAction(e -> popupStage.close());

            closeAksi.getChildren().add(btnClose);
            layoutPopup.getChildren().add(closeAksi);
        }
        layoutPopup.setPadding(new Insets(20));
        layoutPopup.getStyleClass().add("popup-card");

        StackPane popupRoot = new StackPane(layoutPopup);
        popupRoot.setPadding(new Insets(12));
        popupRoot.getStyleClass().add("popup-root");

        Scene popupScene = new Scene(popupRoot, 420, viewOnly ? 410 : 560);
        popupScene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        popupStage.setScene(popupScene);
        popupStage.showAndWait();
    }

    // Menyimpan snapshot daftar akun sebelum perubahan untuk fitur Undo (Stack push)
    private void simpanSnapshotUndo() {
        ArrayManager snapshot = new ArrayManager(daftarAkun.size() + 10);
        for (int i = 0; i < daftarAkun.size(); i++) {
            AccountManager ak = (AccountManager) daftarAkun.get(i);
            snapshot.add(new AccountManager(ak.getLabel(), ak.getUsername(), ak.getPassword()));
        }
        undoStack.push(snapshot);
    }

    // Membatalkan aksi terakhir dengan mengambil snapshot dari Stack (LIFO pop)
    private void handleUndo() {
        if (undoStack.isEmpty()) {
            return;
        }
        ArrayManager snapshot = (ArrayManager) undoStack.pop();
        daftarAkun.clear();
        for (int i = 0; i < snapshot.size(); i++) {
            AccountManager ak = (AccountManager) snapshot.get(i);
            daftarAkun.add(new AccountManager(ak.getLabel(), ak.getUsername(), ak.getPassword()));
        }
        renderAccountList();
    }

    // Membuat checkbox opsi generator dengan tampilan seragam
    private CheckBox buatCheckOpsi(String teks) {
        CheckBox chk = new CheckBox(teks);
        chk.setSelected(true);
        chk.setTextFill(Color.web("#E0E0E8"));
        chk.setCursor(Cursor.HAND);
        return chk;
    }

    // Membuat label form untuk popup modal
    private Label buatPopupLabel(String teks) {
        Label lbl = new Label(teks);
        lbl.getStyleClass().add("popup-label");
        return lbl;
    }

    // Menampilkan kotak dialog peringatan atau informasi
    private void tampilkanAlert(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    // Titik masuk program untuk meluncurkan aplikasi JavaFX
    public static void main(String[] args) {
        launch(args);
    }
}
