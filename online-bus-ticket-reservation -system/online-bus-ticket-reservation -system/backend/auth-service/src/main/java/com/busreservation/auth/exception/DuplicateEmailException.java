// ==========================================================================
// DUPLICATE EMAIL EXCEPTION
// Thrown when registering an email address that already exists
// ==========================================================================
package com.busreservation.auth.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String message) {
        super(message);
    }
}
