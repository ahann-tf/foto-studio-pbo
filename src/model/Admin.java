package model;

public class Admin extends Pengguna {
    private String username;
    private String password;

    public Admin(int id, String nama, String noHp, String username, String password) {
        super(id, nama, noHp);
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public boolean login(String user, String pass) {
        return this.username.equals(user) && this.password.equals(pass);
    }

    @Override
    public String getInfo() {
        return "Admin: " + nama + " (@" + username + ")";
    }
}