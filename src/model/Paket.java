package model;

import java.text.NumberFormat;
import java.util.Locale;

public abstract class Paket {
    protected String namaPaket;
    protected double hargaDasar;
    protected int durasi;

    public Paket(String namaPaket, double hargaDasar, int durasi) {
        this.namaPaket = namaPaket;
        this.hargaDasar = hargaDasar;
        this.durasi = durasi;
    }

    public String getNamaPaket() {
        return namaPaket;
    }

    public double getHargaDasar() {
        return hargaDasar;
    }

    public int getDurasi() {
        return durasi;
    }

    public abstract String getSatuanDurasi();

    public abstract double hitungHarga();

    public abstract String getRincianHarga();

    public String getDurasiTeks() {
        return durasi + " " + getSatuanDurasi();
    }

    protected int durasiEfektif() {
        return Math.max(durasi, 1);
    }

    protected static String rp(double nilai) {
        return "Rp " + NumberFormat.getInstance(Locale.forLanguageTag("id-ID")).format(nilai);
    }
}