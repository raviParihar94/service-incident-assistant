package com.incidentassistant.upload;

import com.incidentassistant.incident.IncidentsAdded;
import com.incidentassistant.text.TextNormalizer;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reads and checks an Excel file, reports what would happen, and saves it when an approver says so. The file is
 * not kept.
 */
@Service
class UploadService {
    private static final int PROBLEMS_SHOWN = 50;
    private static final int SAMPLE = 5;

    private final WorkbookReader reader;
    private final UploadRepository uploads;
    private final TextNormalizer normalizer;
    private final ApplicationEventPublisher events;

    UploadService(
            WorkbookReader reader,
            UploadRepository uploads,
            TextNormalizer normalizer,
            ApplicationEventPublisher events) {
        this.reader = reader;
        this.uploads = uploads;
        this.normalizer = normalizer;
        this.events = events;
    }

    private record Checked(IncidentTable table, List<NewIncident> ready, int alreadySaved, List<RowProblem> problems) {}

    UploadReport check(InputStream file) {
        return report(checked(file));
    }

    @Transactional
    UploadReport add(InputStream file, Source source, String user) {
        Checked checked = checked(file);
        UploadReport report = report(checked);
        if (checked.ready().isEmpty()) return report;
        report.newTypes().forEach(uploads::addType);
        long uploadId = uploads.startUpload(user);
        List<NewIncident> added = checked.ready().stream()
                .filter(i -> uploads.add(i, normalizer.normalize(i.title()), source, uploadId))
                .toList();
        events.publishEvent(new IncidentsAdded());
        int takenMeanwhile = checked.ready().size() - added.size();
        return new UploadReport(
                report.rows(),
                added.size(),
                solved(added),
                withSolution(added),
                report.alreadySaved() + takenMeanwhile,
                report.newTypes(),
                report.ignoredColumns(),
                report.problemCount(),
                report.problems(),
                report.sample());
    }

    private Checked checked(InputStream file) {
        IncidentTable table = IncidentTable.from(reader.read(file));
        RowChecker checker = new RowChecker(table);
        List<NewIncident> good = new ArrayList<>();
        List<RowProblem> problems = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (SheetRow row : table.rows()) {
            try {
                NewIncident incident = checker.check(row);
                if (!seen.add(incident.ticketNo()))
                    throw new RowChecker.BadRow("This ticket number is in the file more than once.");
                good.add(incident);
            } catch (RowChecker.BadRow e) {
                problems.add(new RowProblem(row.number(), e.getMessage()));
            }
        }
        Set<String> saved =
                uploads.savedTicketNos(good.stream().map(NewIncident::ticketNo).toList());
        List<NewIncident> ready =
                good.stream().filter(i -> !saved.contains(i.ticketNo())).toList();
        return new Checked(table, ready, saved.size(), problems);
    }

    private UploadReport report(Checked c) {
        return new UploadReport(
                c.table().rows().size(),
                c.ready().size(),
                solved(c.ready()),
                withSolution(c.ready()),
                c.alreadySaved(),
                newTypes(c.ready()),
                c.table().ignoredColumns(),
                c.problems().size(),
                c.problems().stream().limit(PROBLEMS_SHOWN).toList(),
                c.ready().stream().limit(SAMPLE).toList());
    }

    /** Shown in the preview, so a misspelled type ("Job crad") is noticed before it is added. */
    private List<String> newTypes(List<NewIncident> ready) {
        Set<String> types = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        ready.forEach(i -> types.add(i.type()));
        uploads.types().forEach(types::remove);
        return List.copyOf(types);
    }

    private static int withSolution(List<NewIncident> incidents) {
        return (int) incidents.stream().filter(i -> i.solved() && i.saysHow()).count();
    }

    private static int solved(List<NewIncident> incidents) {
        return (int) incidents.stream().filter(NewIncident::solved).count();
    }
}
