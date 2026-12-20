package model;

public class PaketPremium extends Paket {
    public static final String NAMA_STANDAR = "Premium - Keluarga & Wisudah";
    public static final double HARGA_STANDAR = 550000;
    public static final int JUMLAH_CETAK_STANDAR = 5;
    public static final double BIAYA_CETAK_STANDAR = 10000;

    private int jumlahCetak;
    private double biayaCetakPerLembar;

    public PaketPremium(String namaPaket, double hargaDasar, int durasi, int jumlahCetak, double biayaCetakPerLembar) {
        super(namaPaket, hargaDasar, durasi);
        this.jumlahCetak = jumlahCetak;
        this.biayaCetakPerLembar = biayaCetakPerLembar;
    }

    public int getJumlahCetak() {
        return jumlahCetak;
    }

    public double getBiayaCetakPerLembar() {
        return biayaCetakPerLembar;
    }

    public double getTambahanPerJam() {
        return hargaDasar / 2;
    }

    @Override
    public String getSatuanDurasi() {
        return "jam";
    }

    @Override
    public double hitungHarga() {
        return hargaDasar
                + (durasiEfektif() - 1) * getTambahanPerJam()
                + jumlahCetak * biayaCetakPerLembar;
    }

    @Override
    public String getRincianHarga() {
        StringBuilder sb = new StringBuilder();
        sb.append("  Jam pertama : ").append(rp(hargaDasar));
        int tambahan = durasiEfektif() - 1;
        if (tambahan > 0) {
            sb.append("\n  Tambah ").append(tambahan).append(" jam x ").append(rp(getTambahanPerJam()))
                    .append(" : ").append(rp(tambahan * getTambahanPerJam()));
        }
        if (jumlahCetak > 0) {
            sb.append("\n  Cetak ").append(jumlahCetak).append(" lbr x ").append(rp(biayaCetakPerLembar))
                    .append(" : ").append(rp(jumlahCetak * biayaCetakPerLembar));
        }
        return sb.toString();
    }
}