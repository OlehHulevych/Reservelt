package model;

import enums.Role;
import jakarta.persistence.*;


@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public int id;

    @Column(nullable = false)
    public String phone;
    @Column (nullable = false)
    public String email;
    public int id()               { return id; }

    public String email()         { return email; }
    public String phone()         { return phone; }


    public void setEmail(String email)               { this.email = email; }
    public void setPhone(String phone)               { this.phone = phone; }
}
