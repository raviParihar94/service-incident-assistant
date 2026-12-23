package com.incidentassistant.fix;

import java.util.List;

/** Database mein jaane ke liye taiyaar fix: personal data chhupa hua, search ke vaakya bane hue. */
record FixDraft(String problem, List<String> phrases, List<String> searchPhrases, String type, String screen, String errorCode,
                String likelyCause, String checklist, Audience audience, List<Step> steps) {}
