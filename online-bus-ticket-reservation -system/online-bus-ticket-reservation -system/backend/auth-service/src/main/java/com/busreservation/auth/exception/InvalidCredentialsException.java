// ==========================================================================
// INVALID CREDENTIALS EXCEPTION
// Thrown when email or password authentication fails
// ==========================================================================
package com.busreservation.auth.exception;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
