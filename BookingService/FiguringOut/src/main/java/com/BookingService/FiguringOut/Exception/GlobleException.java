package main.java.com.BookingService.FiguringOut.Exception;

@GlobalExceptionHandler
public class GlobleException {

    class SeatsUnavailableException extends RuntimeException {

        public SeatsUnavailableException(String message) {
            super(message);
        }

    }

}
