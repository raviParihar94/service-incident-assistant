package com.incidentassistant.error;

/** The user pressed a button that is no longer active. */
public class OutdatedActionException extends RuntimeException {
    public OutdatedActionException(String message) {
        super(message);
    }
}
