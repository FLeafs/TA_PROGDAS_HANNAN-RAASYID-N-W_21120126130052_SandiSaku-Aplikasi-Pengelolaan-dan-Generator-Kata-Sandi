package id.frostyice.sandisaku;

public class ArrayManager {
    private Object[] data;
    private int capacity;
    private int size;

    // Constructor default dengan kapasitas 20
    public ArrayManager() {
        this.capacity = 20;
        this.data = new Object[20];
        this.size = 0;
    }

    // Constructor dengan kapasitas yang bisa ditentukan
    public ArrayManager(int capacity) {
        this.capacity = capacity;
        this.data = new Object[capacity];
        this.size = 0;
    }

    // Mengecek apakah data masih kosong
    public boolean isEmpty() {
        return size == 0;
    }

    // Mengecek apakah kapasitas sudah penuh
    public boolean isFull() {
        return size >= capacity;
    }

    // Mengambil jumlah data yang tersimpan saat ini
    public int size() {
        return size;
    }

    // Menambahkan data ke posisi teratas tumpukan (Stack)
    public void push(Object value) {
        if (isFull()) {
            System.out.println("Data sudah penuh!");
            return;
        }
        data[size] = value;
        size++;
    }

    // Mengambil dan menghapus data teratas tumpukan (Stack)
    public Object pop() {
        if (isEmpty()) {
            System.out.println("Data masih kosong!");
            return null;
        }
        size--;
        Object value = data[size];
        data[size] = null;
        return value;
    }

    // Melihat data teratas tumpukan tanpa menghapusnya
    public Object peek() {
        if (isEmpty()) {
            System.out.println("Data masih kosong!");
            return null;
        }
        return data[size - 1];
    }

    // Menambahkan data ke antrean paling belakang (Queue)
    public void enqueue(Object value) {
        push(value);
    }

    // Mengambil dan menghapus data antrean paling depan (Queue)
    public Object dequeue() {
        if (isEmpty()) {
            System.out.println("Antrean masih kosong!");
            return null;
        }
        return remove(0);
    }

    // Menambahkan data baru ke dalam array
    public void add(Object value) {
        push(value);
    }

    // Mengambil data berdasarkan nomor indeks
    public Object get(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        return data[index];
    }

    // Mengubah data pada nomor indeks tertentu
    public void set(int index, Object value) {
        if (index >= 0 && index < size) {
            data[index] = value;
        }
    }

    // Menghapus data pada nomor indeks tertentu dan menggeser sisa data ke kiri
    public Object remove(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        Object removedValue = data[index];
        for (int i = index; i < size - 1; i++) {
            data[i] = data[i + 1];
        }
        data[size - 1] = null;
        size--;
        return removedValue;
    }

    // Mengosongkan semua data di dalam array
    public void clear() {
        for (int i = 0; i < size; i++) {
            data[i] = null;
        }
        size = 0;
    }

    // Mencetak semua data yang tersimpan ke layar
    public void printAll() {
        if (isEmpty()) {
            System.out.println("Data kosong.");
            return;
        }
        System.out.print("Isi Data: ");
        for (int i = 0; i < size; i++) {
            System.out.print(data[i] + " ");
        }
        System.out.println();
    }
}
