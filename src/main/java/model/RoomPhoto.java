package model;

import jakarta.persistence.*;

@Entity
@Table(name = "room_photos")
public class RoomPhoto{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "room", nullable = false)
    private Room room;

    @Column(nullable = false)
    private String path;

    @Column(name="is_main", nullable = false)
    private boolean isMain;

    public RoomPhoto() {}

    public RoomPhoto(int id, String path, int roomId, boolean isMain){
        this.id = id;
        this.path = path;
        this.isMain = isMain;
    }

    public int id(){return id;}
    public String path() {return path;}
    public boolean isMain() {return isMain;}
    public Room room(){return room;}

    public void setRoom(Room room)   { this.room = room; }
    public void setPath(String path)    { this.path = path; }
    public void setMain(boolean isMain) { this.isMain = isMain; }

}
