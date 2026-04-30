package enums;

public enum RoomAvailability {
    FREE,
    OCCUPIED;


    public String label(){
        return switch (this){
            case FREE -> "FREE";
            case OCCUPIED -> "OCCUPIED";
        };
    }


}
