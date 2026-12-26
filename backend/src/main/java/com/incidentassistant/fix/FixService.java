package com.incidentassistant.fix;

import com.incidentassistant.error.NotAllowedException;
import com.incidentassistant.error.NotFoundException;
import com.incidentassistant.error.OutdatedActionException;
import com.incidentassistant.text.PersonalData;
import com.incidentassistant.text.TextNormalizer;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * A new or changed fix is a DRAFT. The chat uses it only after another person approved it. A fix that was approved
 * once is never
 * changed or deleted, so a mistake can be undone.
 */
@Service
class FixService {
    private final FixRepository fixes;
    private final TextNormalizer normalizer;

    FixService(FixRepository fixes, TextNormalizer normalizer) {
        this.fixes = fixes;
        this.normalizer = normalizer;
    }

    List<Fix> all() {
        return fixes.findAll();
    }

    @Transactional
    Fix create(FixRequest request, String user) {
        return fixes.insert(draft(request), user);
    }

    @Transactional
    Fix update(long id, FixRequest request, String user) {
        lockedDraft(id);
        return fixes.update(id, draft(request), user);
    }

    @Transactional
    Fix approve(long id, int version, String user) {
        Fix fix = locked(id);
        if (fix.status() == FixStatus.APPROVED || fix.version() != version)
            throw new OutdatedActionException("This fix was changed. Read it again before you approve it.");
        if (fix.isWorkOf(user))
            throw new NotAllowedException("You wrote or changed this fix, so another approver has to approve it.");
        fixes.retireOlder(id);
        fixes.approve(id, user);
        return fixes.find(id).orElseThrow();
    }

    /** One approver is enough here, because a wrong fix has to be stopped quickly. */
    @Transactional
    Fix retire(long id) {
        if (locked(id).status() != FixStatus.APPROVED) throw new OutdatedActionException("This fix is not in use.");
        fixes.retire(id);
        return fixes.find(id).orElseThrow();
    }

    @Transactional
    void delete(long id) {
        lockedDraft(id);
        fixes.delete(id);
    }

    private void lockedDraft(long id) {
        if (locked(id).status() != FixStatus.DRAFT)
            throw new OutdatedActionException(
                    "Only a draft can be changed or deleted. Make a new draft to change this fix.");
    }

    private Fix locked(long id) {
        return fixes.findAndLock(id).orElseThrow(NotFoundException::new);
    }

    private FixDraft draft(FixRequest request) {
        String problem = PersonalData.mask(request.problem());
        List<String> phrases = request.phrases() == null
                ? List.of()
                : request.phrases().stream().map(PersonalData::mask).distinct().toList();
        List<String> search = new ArrayList<>(List.of(normalizer.normalize(problem)));
        phrases.forEach(p -> search.add(normalizer.normalize(p)));
        return new FixDraft(
                problem,
                phrases,
                search,
                PersonalData.mask(request.type()),
                PersonalData.mask(request.screen()),
                request.errorCode(),
                PersonalData.mask(request.likelyCause()),
                PersonalData.mask(request.checklist()),
                request.audience(),
                steps(request.steps()));
    }

    /** Steps from the form run in order. If the last one does not help, the support team takes over. */
    private static List<Step> steps(List<StepRequest> requests) {
        List<Step> steps = new ArrayList<>();
        for (int no = 1; no <= requests.size(); no++) {
            StepRequest r = requests.get(no - 1);
            String next = no < requests.size() ? String.valueOf(no + 1) : Option.FAIL;
            String explanation =
                    r.explanation() == null || r.explanation().isBlank() ? null : PersonalData.mask(r.explanation());
            steps.add(new Step(
                    no,
                    PersonalData.mask(r.instruction()),
                    "Is the problem solved now?",
                    explanation,
                    List.of(new Option("Yes, solved", Option.DONE), new Option("No, still same", next))));
        }
        return steps;
    }
}
