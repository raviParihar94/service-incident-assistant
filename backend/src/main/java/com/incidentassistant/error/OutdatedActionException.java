package com.incidentassistant.error;

/** User ne aisa button dabaya jo ab chalta nahi. */
public class OutdatedActionException extends RuntimeException {
    public OutdatedActionException(String message) {
        super(message);
    }
}
