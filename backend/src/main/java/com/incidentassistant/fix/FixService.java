package com.incidentassistant.fix;

import com.incidentassistant.error.NotFoundException;
import com.incidentassistant.text.PersonalData;
import com.incidentassistant.text.TextNormalizer;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Fix ka safar: naya ho ya badla hua, hamesha DRAFT banta hai; manzoori ke baad hi chat use karti hai. */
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
    Fix update(long id, FixRequest request) {
        return fixes.update(id, draft(request)).orElseThrow(NotFoundException::new);
    }

    @Transactional
    Fix approve(long id, String user) {
        fixes.retireOlder(id);
        if (!fixes.approve(id, user)) throw new NotFoundException();
        return fixes.find(id).orElseThrow();
    }

    void delete(long id) {
        if (!fixes.delete(id)) throw new NotFoundException();
    }

    private FixDraft draft(FixRequest request) {
        String problem = PersonalData.mask(request.problem());
        List<String> phrases = request.phrases() == null ? List.of()
            : request.phrases().stream().map(PersonalData::mask).distinct().toList();
        List<String> search = new ArrayList<>(List.of(normalizer.normalize(problem)));
        phrases.forEach(p -> search.add(normalizer.normalize(p)));
        return new FixDraft(problem, phrases, search, PersonalData.mask(request.type()), PersonalData.mask(request.screen()),
            request.errorCode(), PersonalData.mask(request.likelyCause()), PersonalData.mask(request.checklist()),
            request.audience(), steps(request.steps()));
    }

    /** Form ke steps ek ke baad ek chalte hain; aakhri se bhi theek na ho to support team. */
    private static List<Step> steps(List<StepRequest> requests) {
        List<Step> steps = new ArrayList<>();
        for (int no = 1; no <= requests.size(); no++) {
            StepRequest r = requests.get(no - 1);
            String next = no < requests.size() ? String.valueOf(no + 1) : Option.FAIL;
            String explanation = r.explanation() == null || r.explanation().isBlank() ? null : PersonalData.mask(r.explanation());
            steps.add(new Step(no, PersonalData.mask(r.instruction()), "Is the problem solved now?", explanation,
                List.of(new Option("Yes, solved", Option.DONE), new Option("No, still same", next))));
        }
        return steps;
    }
}
