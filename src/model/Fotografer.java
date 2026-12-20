package model;

public class Fotografer extends Pengguna {
    private String spesialisasi;

    public Fotografer(int id, String nama, String noHp, String spesialisasi) {
        super(id, nama, noHp);
        this.spesialisasi = spesialisasi;
    }

    public String getSpesialisasi() {
        return spesialisasi;
    }

    @Override
    public String getInfo() {
        return nama + " [" + spesialisasi + "]";
    }
}