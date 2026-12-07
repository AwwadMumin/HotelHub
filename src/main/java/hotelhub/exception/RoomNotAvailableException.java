package hotelhub.exception;

public class RoomNotAvailableException extends HotelException {
    public RoomNotAvailableException(String message) {
        super("Room not available: " + message);
    }
}
