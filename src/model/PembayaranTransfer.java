package model;

public class PembayaranTransfer implements Pembayaran {
    private String namaBank;
    private String noRekening;

    public PembayaranTransfer(String namaBank, String noRekening) {
        this.namaBank = namaBank;
        this.noRekening = noRekening;
    }

    public String getNamaBank() {
        return namaBank;
    }

    public String getNoRekening() {
        return noRekening;
    }

    @Override
    public boolean bayar(double jumlah) {
        return jumlah > 0 && namaBank != null && !namaBank.isEmpty();
    }

    @Override
    public String getMetode() {
        return "Transfer (" + namaBank + ")";
    }
}