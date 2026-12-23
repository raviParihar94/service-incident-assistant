package com.incidentassistant.quality;

enum Outcome {
    /** The right problem directly, or "not understood" when there is no fix. */
    CORRECT,
    /** Not sure, but the right problem was among the options. */
    OFFERED,
    /** The right problem was not found, or useless options were shown. No wrong steps were given. */
    MISSED,
    /** Steps of another problem were given. The most harmful mistake. */
    WRONG
}
