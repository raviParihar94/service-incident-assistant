package com.incidentassistant.fix;

import java.util.List;

/** A fix ready for the database: personal data hidden, search phrases prepared. */
record FixDraft(
        String problem,
        List<String> phrases,
        List<String> searchPhrases,
        String type,
        String screen,
        String errorCode,
        String likelyCause,
        String checklist,
        Audience audience,
        List<Step> steps) {}
