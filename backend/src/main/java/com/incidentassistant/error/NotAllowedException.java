package com.incidentassistant.error;

/** The role is right, but this person must not do it. For example, nobody approves their own work. */
public class NotAllowedException extends RuntimeException {
    public NotAllowedException(String message) {
        super(message);
    }
}
