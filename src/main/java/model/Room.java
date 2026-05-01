package model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rooms")
public class Room{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(nullable = false)
    private String number;
    @Column(nullable = false)
    private String type;
    @Column(nullable = false)
    private int capacity;
    @Column(nullable = false)
    private double price;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<RoomPhoto> photos = new ArrayList<>();

    public Room() {}

    public Room(int id, String number, String type,
                int capacity, double price, List<RoomPhoto> photos) {
        this.id      = id;
        this.number  = number;
        this.type    = type;
        this.capacity = capacity;
        this.price   = price;
        this.photos  = photos;
    }

    public int id()              { return id; }
    public String number()       { return number; }
    public String type()         { return type; }
    public int capacity()        { return capacity; }
    public double pricePerNight(){ return price; }
    public List<RoomPhoto> photoList() { return photos; }



    public void setNumber(String number)   { this.number = number; }
    public void setType(String type)       { this.type = type; }
    public void setCapacity(int capacity)  { this.capacity = capacity; }
    public void setPrice(double price)     { this.price = price; }
}