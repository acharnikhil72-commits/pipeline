package main.java.com.BookingService.FiguringOut.Exception;

@ExceptionHandler
public class SeatsUnavailableException extends RuntimeException {

    public SeatsUnavailableException(String message) {
        super(message);
    }

}
