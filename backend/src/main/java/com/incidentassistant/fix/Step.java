package com.incidentassistant.fix;

import java.util.List;

public record Step(int no, String instruction, String question, String explanation, List<Option> options) {}
