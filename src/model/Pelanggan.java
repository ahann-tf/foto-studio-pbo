package model;

public class Pelanggan extends Pengguna {
    private String email;

    public Pelanggan(int id, String nama, String noHp, String email) {
        super(id, nama, noHp);
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getInfo() {
        return nama + " - " + noHp + " (" + email + ")";
    }
}