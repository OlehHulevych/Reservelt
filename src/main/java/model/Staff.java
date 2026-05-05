package model;

import enums.Role;
import jakarta.persistence.*;

@Entity
@Table(name = "staffs")
public class Staff extends User {

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    @Column(nullable = false, unique = true)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    public Staff() {}

    public Staff(String username, String passwordHash,
                String email, String phone, Role role) {
        this.username     = username;
        this.passwordHash = passwordHash;
        this.email        = email;
        this.phone        = phone;
        this.role         = role;
    }

    public String username()      { return username; }
    public String passwordHash()  { return passwordHash; }
    public Role role()            { return role; }

    public void setUsername(String username)         { this.username = username; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setRole(Role role) {
        this.role = role;
    }
}
