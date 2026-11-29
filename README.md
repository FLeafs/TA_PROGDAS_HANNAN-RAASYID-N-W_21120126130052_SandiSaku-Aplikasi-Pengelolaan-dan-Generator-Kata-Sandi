# SandiSaku - Aplikasi Pengelolaan dan Generator Kata Sandi

**SandiSaku** adalah aplikasi desktop Java dan JavaFX untuk mencatat akun contoh, membuat kata sandi acak, mengecek kekuatan sandi, serta membatalkan perubahan data lewat mekanisme **Undo** berbasis struktur data **Stack (LIFO)**.

Proyek ini disusun untuk memenuhi **Tugas Akhir Praktikum Pemrograman Dasar 2026**, Departemen Teknik Komputer, Universitas Diponegoro.

> **Catatan Keamanan (In-Memory Session Only):** Aplikasi ini adalah prototipe edukasi. Seluruh data akun hanya disimpan sementara di RAM selama aplikasi berjalan—tidak ada database, enkripsi vault, maupun penyimpanan ke file/disk. Begitu jendela ditutup, seluruh data akun hilang. Gunakan data contoh fiktif saja, bukan kredensial asli.

---

## Identitas Penyusun

* **Nama:** Hannan Raasyid Noor Widad
* **NIM:** 21120126130052
* **Program Studi:** Teknik Komputer - Universitas Diponegoro
* **Mata Kuliah:** Praktikum Pemrograman Dasar (2026)

---

## Fitur Utama

1. **Manajemen Akun via Modal Window + Pencarian Real-Time**
   * Menampilkan daftar akun kosong saat aplikasi pertama dibuka.
   * Tambah, ubah, dan hapus akun contoh lewat jendela popup sekunder (`Modality.APPLICATION_MODAL`) lengkap dengan validasi kolom kosong.
   * Pencarian dinamis *case-insensitive* berdasarkan label platform atau username melalui kotak `Cari akun...`.
2. **Penyamaran & Salin Kata Sandi**
   * Kata sandi pada kartu akun disamarkan secara default (`•••••••••`) dan tidak dicetak pada `toString()`.
   * Opsi **Tampilkan Kata Sandi** di dalam modal form untuk melihat sandi secara sementara.
   * Tombol **Salin** untuk menyalin kata sandi ke clipboard sistem dengan umpan balik `Disalin` selama 1,2 detik.
3. **Generator Kata Sandi Acak**
   * Membuat kata sandi acak dengan rentang panjang **4–64 karakter** (default `12`).
   * Pilihan kategori karakter: huruf besar (`A-Z`), huruf kecil (`a-z`), angka (`0-9`), dan simbol (`!@#`), disertai validasi jika panjang tidak valid atau seluruh kategori dinonaktifkan.
4. **Pengecek Kekuatan Kata Sandi**
   * Menilai sandi secara otomatis menjadi kategori `Kosong`, `Lemah` (panjang `< 8` atau skor `< 2`), `Sedang` (skor `>= 2`), atau `Kuat` (panjang `>= 8` dan skor variasi karakter `>= 3`).
   * Indikator status warna diperbarui langsung setiap kali teks sandi diketik atau di-generate.
5. **Undo (Stack LIFO) & Uji Struktur Data Queue (FIFO)**
   * Tombol **Undo** membatalkan aksi tambah, ubah, atau hapus akun terakhir dengan mengambil salinan daftar (*deep copy snapshot*) dari tumpukan `undoStack`.
   * Operasi antrean **Queue (FIFO)** (`enqueue()` dan `dequeue()`) turut diimplementasikan pada `ArrayManager` dan diverifikasi melalui `TestCLI` (antarmuka GUI dibuat fokus satu layar tanpa panel antrean terpisah).

---

## Implementasi 8 Modul Praktikum

| No | Modul Praktikum | Penerapan dalam Kode Program |
| :- | :--- | :--- |
| **1** | **Variabel, Tipe Data, & Array** | Penggunaan tipe primitif (`int`, `boolean`, `char`), `String`, serta penyimpanan berbasis array `Object[]` di `ArrayManager.java`. |
| **2** | **Pengkondisian** | Validasi input kosong pada form, pengecekan rentang panjang dan pilihan kategori generator, filter pencarian, serta percabangan penentuan label `Kosong` / `Lemah` / `Sedang` / `Kuat`. |
| **3** | **Perulangan** | Iterasi `for` untuk menyusun karakter sandi acak, menghitung skor karakter sandi, membuat string bintang `getMaskedPassword()`, menyalin *snapshot* Undo, menggeser elemen array saat `remove()`, dan menelusuri daftar akun. |
| **4** | **Function & Method** | Pemisahan logika ke method berparameter, bernilai balik (*return*), dan `void` seperti `generate(...)`, `checkStrength(...)`, `push()`, `pop()`, `enqueue()`, `dequeue()`, `simpanSnapshotUndo()`, dan `handleUndo()`. |
| **5** | **OOP I** *(Class, Object, Constructor)* | Pembagian tanggung jawab ke class `AccountManager`, `ArrayManager`, `PasswordManager`, `TestCLI`, dan `Main`, lengkap dengan *constructor* serta instansiasi objek. |
| **6** | **OOP II** *(Encapsulation, Polymorphism)* | Atribut `private` (`username`, `password` pada `AccountManager`; `data`, `capacity`, `size` pada `ArrayManager`) diakses lewat getter/setter, serta *method overloading* `checkStrength(String)` dan `checkStrength(AccountManager)` pada `PasswordManager`. |
| **7** | **Stack & Queue** | Implementasi struktur data **Stack (LIFO)** (`push`, `pop`, `peek`) untuk fitur **Undo** di GUI dan **Queue (FIFO)** (`enqueue`, `dequeue`) di `ArrayManager` yang diuji lewat `TestCLI`. |
| **8** | **GUI (JavaFX)** | Seluruh antarmuka grafis ditulis pada satu class `Main.java` (`extends Application`) memakai `Stage`, `Scene`, `StackPane`, `VBox`, `HBox`, `ScrollPane`, `TextField`, `PasswordField`, `CheckBox`, `Button`, `Alert`, `Modality.APPLICATION_MODAL`, font lokal Google Sans, dan `style.css`. |

---

## Struktur Proyek

```text
SandiSaku/
├── .gitignore
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── id/
        │       └── frostyice/
        │           └── sandisaku/
        │               ├── Main.java               # Satu-satunya class GUI JavaFX
        │               ├── AccountManager.java     # Model data akun & masking sandi
        │               ├── ArrayManager.java       # Struktur data Object[], Stack, Queue
        │               ├── PasswordManager.java    # Generator & strength checker (overload)
        │               └── TestCLI.java            # Pengujian kelas inti via terminal
        └── resources/
            ├── app-icon.jpg                        # Ikon aplikasi jendela utama & popup
            ├── logo.png                            # Logo header aplikasi
            ├── style.css                           # Stylesheet matte dark (Phantom Wallet style)
            └── fonts/
                ├── GoogleSans-Regular.ttf          # Font lokal reguler
                └── GoogleSans-Bold.ttf             # Font lokal tebal
```

---

## Teknologi yang Digunakan

* **Bahasa Pemrograman:** Java (OpenJDK 17)
* **Framework GUI:** JavaFX `17.0.10` (`javafx-controls` & CSS)
* **Build Tool:** Apache Maven (`javafx-maven-plugin 0.0.8`)

---

## Cara Menjalankan Aplikasi

1. **Clone repository ini:**
   ```bash
   git clone https://github.com/FLeafs/TA_PROGDAS_HANNAN-RAASYID-N-W_21120126130052_SandiSaku-Aplikasi-Pengelolaan-dan-Generator-Kata-Sandi.git
   cd TA_PROGDAS_HANNAN-RAASYID-N-W_21120126130052_SandiSaku-Aplikasi-Pengelolaan-dan-Generator-Kata-Sandi
   ```
2. **Jalankan aplikasi JavaFX menggunakan Maven:**
   ```bash
   mvn clean javafx:run
   ```
   *(Atau jalankan langsung class `id.frostyice.sandisaku.Main` melalui IntelliJ IDEA.)*

3. **Opsional — Jalankan pengujian CLI kelas inti:**
   ```bash
   mvn compile
   java -cp target/classes id.frostyice.sandisaku.TestCLI
   ```
