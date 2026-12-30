// ==========================================================================
// RESOURCE NOT FOUND EXCEPTION (BUS SERVICE)
// ==========================================================================
package com.busreservation.bus.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
