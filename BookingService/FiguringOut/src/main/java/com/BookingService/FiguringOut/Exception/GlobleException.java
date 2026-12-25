package com.BookingService.FiguringOut.Exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobleException {

    @ExceptionHandler(SeatsUnavailableException.class)
    public ResponseEntity<ApiError> handleSeatsUnavailable(SeatsUnavailableException exception) {
        return error(HttpStatus.CONFLICT, exception.getMessage());
    }

}
