package id.frostyice.sandisaku;

public class AccountManager {
    public String label;
    private String username;
    private String password;

    // Constructor untuk menginisialisasi label, username, dan password
    public AccountManager(String label, String username, String password) {
        this.label = label;
        this.username = username;
        this.password = password;
    }

    // Mengambil nilai label akun
    public String getLabel() {
        return label;
    }

    // Mengubah nilai label akun
    public void setLabel(String label) {
        this.label = label;
    }

    // Mengambil nilai username akun
    public String getUsername() {
        return username;
    }

    // Mengubah nilai username akun
    public void setUsername(String username) {
        this.username = username;
    }

    // Mengambil nilai password akun
    public String getPassword() {
        return password;
    }

    // Mengubah nilai password akun
    public void setPassword(String password) {
        this.password = password;
    }

    // Mendapatkan password yang disamarkan dengan tanda bintang
    public String getMaskedPassword() {
        if (password == null) {
            return "";
        }
        String hasil = "";
        for (int i = 0; i < password.length(); i++) {
            hasil = hasil + "*";
        }
        return hasil;
    }

    // Menampilkan format teks ringkas akun
    @Override
    public String toString() {
        return label + " (" + username + ")";
    }
}
