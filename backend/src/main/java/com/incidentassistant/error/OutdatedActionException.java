package com.incidentassistant.error;

/** The item was changed since the user looked at it, or the button is no longer active. */
public class OutdatedActionException extends RuntimeException {
    public OutdatedActionException(String message) {
        super(message);
    }
}
