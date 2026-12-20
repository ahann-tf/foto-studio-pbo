package model;

public class PembayaranTunai implements Pembayaran {
    private double uangDiterima;

    public PembayaranTunai(double uangDiterima) {
        this.uangDiterima = uangDiterima;
    }

    public double getKembalian(double total) {
        return Math.max(0, uangDiterima - total);
    }

    @Override
    public boolean bayar(double jumlah) {
        return uangDiterima >= jumlah;
    }

    @Override
    public String getMetode() {
        return "Tunai";
    }
}