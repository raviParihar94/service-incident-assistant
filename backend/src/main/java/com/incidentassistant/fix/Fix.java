package com.incidentassistant.fix;

import java.util.List;

public record Fix(
        long id,
        String problem,
        List<String> phrases,
        long categoryId,
        String type,
        long screenId,
        String screen,
        String likelyCause,
        String checklist,
        String errorCode,
        FixStatus status,
        Audience audience,
        String createdBy,
        String changedBy,
        String approvedBy,
        int version,
        List<Step> steps) {
    boolean isWorkOf(String user) {
        return user.equals(createdBy) || user.equals(changedBy);
    }

    public boolean usableBy(boolean internal) {
        return status == FixStatus.APPROVED && (internal || audience == Audience.ALL);
    }

    public Step step(int no) {
        return steps.get(no - 1);
    }
}
