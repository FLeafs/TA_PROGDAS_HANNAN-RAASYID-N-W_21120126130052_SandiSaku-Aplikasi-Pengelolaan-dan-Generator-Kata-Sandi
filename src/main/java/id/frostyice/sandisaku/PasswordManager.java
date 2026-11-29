package id.frostyice.sandisaku;

import java.util.Random;

public class PasswordManager {

    // Kumpulan karakter untuk pembuatan kata sandi
    private static final String HURUF_BESAR = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String HURUF_KECIL = "abcdefghijklmnopqrstuvwxyz";
    private static final String ANGKA = "0123456789";
    private static final String SIMBOL = "!@#$%^&*()-_=+";

    // Menghasilkan kata sandi acak berdasarkan panjang dan pilihan karakter
    public static String generate(int panjang, boolean pakaiHurufBesar, boolean pakaiHurufKecil, boolean pakaiAngka, boolean pakaiSimbol) {
        String pool = "";
        if (pakaiHurufBesar) pool += HURUF_BESAR;
        if (pakaiHurufKecil) pool += HURUF_KECIL;
        if (pakaiAngka) pool += ANGKA;
        if (pakaiSimbol) pool += SIMBOL;

        if (pool.isEmpty() || panjang <= 0) {
            return "";
        }

        Random random = new Random();
        String hasil = "";
        for (int i = 0; i < panjang; i++) {
            int index = random.nextInt(pool.length());
            hasil += pool.charAt(index);
        }
        return hasil;
    }

    // Memeriksa kekuatan kata sandi dari teks (Lemah, Sedang, Kuat)
    public static String checkStrength(String password) {
        if (password == null || password.isEmpty()) {
            return "Kosong";
        }
        if (password.length() < 8) {
            return "Lemah";
        }

        boolean adaHurufBesar = false;
        boolean adaHurufKecil = false;
        boolean adaAngka = false;
        boolean adaSimbol = false;

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) {
                adaHurufBesar = true;
            } else if (Character.isLowerCase(c)) {
                adaHurufKecil = true;
            } else if (Character.isDigit(c)) {
                adaAngka = true;
            } else {
                adaSimbol = true;
            }
        }

        int skor = 0;
        if (adaHurufBesar) skor++;
        if (adaHurufKecil) skor++;
        if (adaAngka) skor++;
        if (adaSimbol) skor++;

        if (password.length() >= 8 && skor >= 3) {
            return "Kuat";
        } else if (skor >= 2) {
            return "Sedang";
        } else {
            return "Lemah";
        }
    }

    // Memeriksa kekuatan kata sandi langsung dari objek AccountManager (Overloading)
    public static String checkStrength(AccountManager account) {
        if (account == null) {
            return "Kosong";
        }
        return checkStrength(account.getPassword());
    }
}
