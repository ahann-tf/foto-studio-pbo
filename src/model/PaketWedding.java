package model;

public class PaketWedding extends Paket {
    public static final String NAMA_STANDAR = "Wedding - Liputan Studio";
    public static final double HARGA_STANDAR = 1800000;
    public static final double BIAYA_TIM_PER_ORANG = 300000;
    public static final int JUMLAH_TIM_STANDAR = 2;
    public static final double BIAYA_LOKASI_STANDAR = 200000;

    private int jumlahTim;
    private double biayaLokasi;

    public PaketWedding(String namaPaket, double hargaDasar, int durasi, int jumlahTim, double biayaLokasi) {
        super(namaPaket, hargaDasar, durasi);
        this.jumlahTim = jumlahTim;
        this.biayaLokasi = biayaLokasi;
    }

    public int getJumlahTim() {
        return jumlahTim;
    }

    public double getBiayaLokasi() {
        return biayaLokasi;
    }

    @Override
    public String getSatuanDurasi() {
        return "hari";
    }

    @Override
    public double hitungHarga() {
        int hari = durasiEfektif();
        return hargaDasar * hari
                + jumlahTim * BIAYA_TIM_PER_ORANG * hari
                + biayaLokasi;
    }

    @Override
    public String getRincianHarga() {
        int hari = durasiEfektif();
        StringBuilder sb = new StringBuilder();
        sb.append("  Paket ").append(hari).append(" hari x ").append(rp(hargaDasar))
                .append(" : ").append(rp(hargaDasar * hari));
        if (jumlahTim > 0) {
            sb.append("\n  Tim ").append(jumlahTim).append(" org x ").append(hari).append(" hari x ")
                    .append(rp(BIAYA_TIM_PER_ORANG)).append(" : ")
                    .append(rp(jumlahTim * BIAYA_TIM_PER_ORANG * hari));
        }
        if (biayaLokasi > 0) {
            sb.append("\n  Biaya lokasi : ").append(rp(biayaLokasi));
        }
        return sb.toString();
    }
}