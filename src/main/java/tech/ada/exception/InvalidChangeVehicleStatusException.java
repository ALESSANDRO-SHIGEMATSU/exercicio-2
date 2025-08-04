package tech.ada.exception;

public class InvalidChangeVehicleStatusException extends RuntimeException{
    public InvalidChangeVehicleStatusException(String message) {
        super(message);
    }
}
