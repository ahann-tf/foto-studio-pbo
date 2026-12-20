package model;

public interface Pembayaran {
    boolean bayar(double jumlah);
    String getMetode();
}