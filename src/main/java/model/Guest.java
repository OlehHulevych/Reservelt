package model;

import jakarta.persistence.*;



@Entity
@Table(name = "guests")
public class Guest{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String email;
    @Column(nullable = false)
    private String phone;


    public Guest(){}

    public Guest(int id, String name, String email, String phone){
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public int id()       { return id; }
    public String name()  { return name; }
    public String email() { return email; }
    public String phone() { return phone; }

    public void setName(String name){this.name = name;}
    public void setEmail(String email) {this.email = email;}
    public void setPhone(String phone) {this.phone = phone;}


}