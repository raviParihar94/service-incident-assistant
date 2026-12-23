package com.incidentassistant.chat;

record Button(String label, String action) {
    static final Button EXPLAIN_MORE = new Button("Explain more", "more");
}
