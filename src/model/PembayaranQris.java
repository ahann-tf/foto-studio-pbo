package model;

public class PembayaranQris implements Pembayaran {
    private String kodeQR;

    public PembayaranQris(String kodeQR) {
        this.kodeQR = kodeQR;
    }

    public String getKodeQR() {
        return kodeQR;
    }

    @Override
    public boolean bayar(double jumlah) {
        return jumlah > 0 && kodeQR != null && !kodeQR.isEmpty();
    }

    @Override
    public String getMetode() {
        return "QRIS";
    }
}