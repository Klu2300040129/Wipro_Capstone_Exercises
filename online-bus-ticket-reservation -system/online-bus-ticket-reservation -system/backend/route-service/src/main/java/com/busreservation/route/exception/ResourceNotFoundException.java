// ==========================================================================
// RESOURCE NOT FOUND EXCEPTION & GLOBAL HANDLER (ROUTE SERVICE)
// ==========================================================================
package com.busreservation.route.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
