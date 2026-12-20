package model;

import java.text.NumberFormat;
import java.util.Locale;

public class Booking {
    private int idBooking;
    private Pelanggan pelanggan;
    private Fotografer fotografer;
    private Paket paket;
    private Pembayaran pembayaran;
    private String tanggal;
    private String jam;
    private String status;

    public Booking(int idBooking, Pelanggan pelanggan, Fotografer fotografer, Paket paket, String tanggal, String jam) {
        this.idBooking = idBooking;
        this.pelanggan = pelanggan;
        this.fotografer = fotografer;
        this.paket = paket;
        this.tanggal = tanggal;
        this.jam = jam;
        this.status = "Menunggu Pembayaran";
    }

    public double getTotalHarga() {
        return paket != null ? paket.hitungHarga() : 0;
    }

    public boolean prosesBayar(Pembayaran metodePembayaran) {
        this.pembayaran = metodePembayaran;
        double total = getTotalHarga();
        if (metodePembayaran != null && metodePembayaran.bayar(total)) {
            this.status = "Lunas";
            return true;
        }
        return false;
    }

    public void batalkan() {
        this.status = "Dibatalkan";
    }

    public String cetakStruk() {
        String namaPelanggan = pelanggan != null ? pelanggan.getNama() : "-";
        String namaFotografer = fotografer != null ? fotografer.getNama() : "-";
        String namaPaket = paket != null
                ? paket.getNamaPaket() + " (" + paket.getDurasiTeks() + ")"
                : "-";
        String rincian = paket != null ? paket.getRincianHarga() : "  -";
        String metode = pembayaran != null ? pembayaran.getMetode() : "-";

        return "=== STRUK BOOKING FOTO STUDIO ===\n"
                + "ID Booking : " + idBooking + "\n"
                + "Pelanggan  : " + namaPelanggan + "\n"
                + "Fotografer : " + namaFotografer + "\n"
                + "Paket      : " + namaPaket + "\n"
                + "Jadwal     : " + tanggal + " " + jam + "\n"
                + "Rincian    :\n" + rincian + "\n"
                + "Metode     : " + metode + "\n"
                + "Total      : Rp " + formatRupiah(getTotalHarga()) + "\n"
                + "Status     : " + status;
    }

    private String formatRupiah(double nilai) {
        return NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(nilai);
    }

    public int getIdBooking() {
        return idBooking;
    }

    public void setIdBooking(int idBooking) {
        this.idBooking = idBooking;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getJam() {
        return jam;
    }

    public String getStatus() {
        return status;
    }
}