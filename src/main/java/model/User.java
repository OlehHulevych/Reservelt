package model;

import enums.Role;
import jakarta.persistence.*;


@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String phone;

    @Column (nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    public User() {}

    public User(String username, String passwordHash,
                String email, String phone, Role role) {
        this.username     = username;
        this.passwordHash = passwordHash;
        this.email        = email;
        this.phone        = phone;
        this.role         = role;
    }

    public int id()               { return id; }
    public String username()      { return username; }
    public String passwordHash()  { return passwordHash; }
    public String email()         { return email; }
    public String phone()         { return phone; }
    public Role role()            { return role; }

    public void setUsername(String username)         { this.username = username; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public void setEmail(String email)               { this.email = email; }
    public void setPhone(String phone)               { this.phone = phone; }
    public void setRole(String role)                   { switch (role){
        case "Receptionist":
            this.role = Role.RECEPTIONIST;
        case "Administrator":
            this.role = Role.ADMIN;
        case "Host":
            this.role = Role.GUEST;

    }}
}
