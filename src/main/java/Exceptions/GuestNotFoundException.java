package Exceptions;

public class GuestNotFoundException extends RuntimeException {
    public GuestNotFoundException(int id) {
        super("Guest with id: "+id+" is not found");
    }
}
