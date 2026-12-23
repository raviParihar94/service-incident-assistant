package com.incidentassistant.upload;

import java.util.List;

/** ready: check mein jo jud sakte hain, add ke baad jo jud gaye. solved: inme se jo chat dikhayegi. */
record UploadReport(int rows, int ready, int solved, int alreadySaved, List<String> newTypes, List<String> ignoredColumns,
                    int problemCount, List<RowProblem> problems, List<NewIncident> sample) {}
