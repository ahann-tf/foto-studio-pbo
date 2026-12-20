package model;

public class PaketBasic extends Paket {
    public static final String NAMA_STANDAR = "Basic - Foto Studio";
    public static final double HARGA_STANDAR = 150000;

    public PaketBasic(String namaPaket, double hargaDasar, int durasi) {
        super(namaPaket, hargaDasar, durasi);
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
        return hargaDasar + (durasiEfektif() - 1) * getTambahanPerJam();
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
        return sb.toString();
    }
}