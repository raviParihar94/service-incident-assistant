package com.incidentassistant.quality;

enum Outcome {
    /** Seedha sahi problem, ya fix na hone par "samajh nahi aaya". */
    CORRECT,
    /** Pakka nahi tha, par sahi problem options mein thi. */
    OFFERED,
    /** Sahi problem nahi mili, ya bekaar options dikhaye. Galat steps nahi diye. */
    MISSED,
    /** Doosri problem ke steps de diye. Sabse nuksaan wali galti. */
    WRONG
}
