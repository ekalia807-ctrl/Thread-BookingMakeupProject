public class Booking {
    private int id;
    private String namaKlien;
    private String paketMakeup;
    private String tanggalAcara;
    private int harga;

    public Booking(int id, String namaKlien, String paketMakeup, String tanggalAcara, int harga) {
        this.id = id;
        this.namaKlien = namaKlien;
        this.paketMakeup = paketMakeup;
        this.tanggalAcara = tanggalAcara;
        this.harga = harga;
    }

    public int getId() {
        return id;
    }

    public String getNamaKlien() {
        return namaKlien;
    }

    public String getPaketMakeup() {
        return paketMakeup;
    }

    public String getTanggalAcara() {
        return tanggalAcara;
    }

    public int getHarga() {
        return harga;
    }
}
