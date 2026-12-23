package com.incidentassistant.chat;

/** state: DONE, CURRENT or TODO */
record SolutionStep(int no, String instruction, String state) {}
