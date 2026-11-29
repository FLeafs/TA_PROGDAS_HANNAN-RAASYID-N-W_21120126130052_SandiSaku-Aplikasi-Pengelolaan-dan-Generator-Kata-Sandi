package id.frostyice.sandisaku;

public class TestCLI {

    // Method main untuk menjalankan pengujian seluruh class melalui CLI
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("        PENGUJIAN KELAS SANDISAKU         ");
        System.out.println("==========================================\n");

        // 1. Pengujian AccountManager
        System.out.println("--- 1. Uji AccountManager ---");
        AccountManager akun1 = new AccountManager("Google", "budi@gmail.com", "Rahasia#123");
        System.out.println("Label     : " + akun1.getLabel());
        System.out.println("Username  : " + akun1.getUsername());
        System.out.println("Password  : " + akun1.getMaskedPassword() + " (Masked)");
        System.out.println("toString  : " + akun1.toString());

        akun1.setLabel("Google Workspace");
        System.out.println("Setelah setLabel: " + akun1.getLabel());
        System.out.println();

        // 2. Pengujian PasswordManager
        System.out.println("--- 2. Uji PasswordManager ---");
        String passAcak = PasswordManager.generate(12, true, true, true, true);
        System.out.println("Generate (12 kar, lengkap): " + passAcak);

        System.out.println("Cek '123'         : " + PasswordManager.checkStrength("123"));
        System.out.println("Cek 'password123' : " + PasswordManager.checkStrength("password123"));
        System.out.println("Cek 'Rahasia#123' : " + PasswordManager.checkStrength("Rahasia#123"));

        // Uji method overloading checkStrength(AccountManager)
        System.out.println("Cek via Objek Akun: " + PasswordManager.checkStrength(akun1));
        System.out.println();

        // 3. Pengujian ArrayManager
        System.out.println("--- 3. Uji ArrayManager ---");
        ArrayManager array = new ArrayManager(10);

        // Uji List dasar
        System.out.println("[List] Tambah 3 akun:");
        AccountManager akun2 = new AccountManager("GitHub", "budi-dev", "GitPass#99");
        AccountManager akun3 = new AccountManager("Discord", "budi_gamer", "Disc1234");
        array.add(akun1);
        array.add(akun2);
        array.add(akun3);
        System.out.println("Jumlah akun tersimpan: " + array.size());
        array.printAll();

        // Uji Stack (LIFO)
        System.out.println("\n[Stack] Uji Push, Peek, dan Pop:");
        ArrayManager stackTest = new ArrayManager(5);
        stackTest.push("Data 1");
        stackTest.push("Data 2");
        stackTest.push("Data 3");
        System.out.println("Elemen teratas (peek): " + stackTest.peek());
        System.out.println("Pop elemen teratas    : " + stackTest.pop());
        System.out.println("Sisa data di Stack   : " + stackTest.size());

        // Uji Queue (FIFO)
        System.out.println("\n[Queue] Uji Enqueue dan Dequeue:");
        ArrayManager queueTest = new ArrayManager(5);
        queueTest.enqueue("Antrean 1");
        queueTest.enqueue("Antrean 2");
        queueTest.enqueue("Antrean 3");
        System.out.println("Dequeue elemen depan : " + queueTest.dequeue());
        System.out.println("Dequeue elemen depan : " + queueTest.dequeue());
        System.out.println("Sisa antrean         : " + queueTest.size());

        System.out.println("\n==========================================");
        System.out.println("         SEMUA PENGUJIAN SELESAI          ");
        System.out.println("==========================================");
    }
}
