package enums;

public enum Role {
    ADMIN,
    RECEPTIONIST,
    GUEST;

    public String label(){
        return switch (this){
            case ADMIN -> "Administrator";
            case RECEPTIONIST -> "Receptionist";
            case GUEST -> "Host";
        };
    }

    public boolean isAdmin(){
        return this == ADMIN;
    }

    public boolean canChangeReservation(){
        return this==ADMIN || this == RECEPTIONIST;
    }

    public boolean isGuestOnly(){
        return this == GUEST;
    }

    @Override
    public String toString(){
        return label();
    }
}
