// ==========================================================================
// USER NOT FOUND EXCEPTION
// Thrown when an auth user record cannot be located
// ==========================================================================
package com.busreservation.auth.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
