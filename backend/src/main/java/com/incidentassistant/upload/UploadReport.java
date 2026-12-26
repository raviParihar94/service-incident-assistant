package com.incidentassistant.upload;

import java.util.List;

/**
 * ready: rows that can be added, or were added. solved: how many of them the chat will show.
 * withSolution: how many of the solved ones say what was done.
 */
record UploadReport(
        int rows,
        int ready,
        int solved,
        int withSolution,
        int alreadySaved,
        List<String> newTypes,
        List<String> ignoredColumns,
        int problemCount,
        List<RowProblem> problems,
        List<NewIncident> sample) {}
