// ==========================================================================
// PASSENGER NOT FOUND EXCEPTION
// ==========================================================================
package com.busreservation.passenger.exception;

public class PassengerNotFoundException extends RuntimeException {
    public PassengerNotFoundException(String message) {
        super(message);
    }
}
