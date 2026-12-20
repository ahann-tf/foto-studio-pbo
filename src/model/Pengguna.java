package model;

public class Pengguna {
    protected int id;
    protected String nama;
    protected String noHp;

    public Pengguna(int id, String nama, String noHp) {
        this.id = id;
        this.nama = nama;
        this.noHp = noHp;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getNoHp() {
        return noHp;
    }

    public String getInfo() {
        return nama + " (" + noHp + ")";
    }
}