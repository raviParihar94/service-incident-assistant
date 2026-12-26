package com.incidentassistant.chat;

import java.util.List;

record Solution(
        String problem,
        String type,
        String match,
        int similarCount,
        String likelyCause,
        String checklist,
        List<SolutionStep> steps) {}
