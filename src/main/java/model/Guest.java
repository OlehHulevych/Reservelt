package model;

import jakarta.persistence.*;



@Entity
@Table(name = "guests")
public class Guest extends User{

    @Column(nullable = false)
    public String name;

    public Guest(){}

    public Guest(int id, String name, String email, String phone){
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }
    public String name()      { return name; }
    public void setName(String name)                {this.name= name;}



}