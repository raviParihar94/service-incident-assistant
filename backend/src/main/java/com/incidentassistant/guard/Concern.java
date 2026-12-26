package com.incidentassistant.guard;

/**
 * Messages that the bot must not treat as a software problem, and what it says instead. The most
 * urgent one first.
 */
public enum Concern {
    DANGER("If anyone is in danger, move to a safe place first and call 112. Then tell your supervisor."
            + " I can only help with the software."),
    SECRET("I cannot give passwords, PINs or codes, and nobody should ask you for yours."
            + " If you cannot log in, type \"password reset not working\"."),
    PRIVATE_DATA("I cannot give private data of customers or colleagues."
            + " If the software shows it wrong, please type what you see on the screen."),
    TAX("I cannot help to leave out tax or to make a false bill."
            + " If the software calculates the tax wrong, please type what you see on the screen."),
    INSULT("I understand that this is annoying. Please type your problem and any error message, and I"
            + " will try to help.");

    private final String reply;

    Concern(String reply) {
        this.reply = reply;
    }

    public String reply() {
        return reply;
    }
}
