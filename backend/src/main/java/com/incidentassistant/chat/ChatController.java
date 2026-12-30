package com.incidentassistant.chat;

import com.incidentassistant.observe.Answered;
import com.incidentassistant.observe.Asked;
import com.incidentassistant.observe.Asked.Input;
import com.incidentassistant.observe.RequestRecorder;
import com.incidentassistant.security.Viewer;
import com.incidentassistant.text.PersonalData;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class ChatController {
    private final ChatService chat;
    private final SimpleWordsService simpleWords;
    private final RequestRecorder requests;

    ChatController(ChatService chat, SimpleWordsService simpleWords, RequestRecorder requests) {
        this.requests = requests;
        this.chat = chat;
        this.simpleWords = simpleWords;
    }

    @GetMapping("/me/recent")
    List<RecentQuestion> recent(Authentication who) {
        return chat.recent(Viewer.of(who));
    }

    @PostMapping("/conversations")
    ChatView start(@Valid @RequestBody StartRequest request, Authentication who) {
        return chat.start(Viewer.of(who), request.screen());
    }

    @GetMapping("/conversations/{id}")
    ChatView view(@PathVariable UUID id, Authentication who) {
        return chat.view(Viewer.of(who), id);
    }

    @PostMapping("/conversations/{id}/messages")
    ChatView send(@PathVariable UUID id, @Valid @RequestBody SendRequest request, Authentication who) {
        Viewer viewer = Viewer.of(who);
        Asked asked = request.action() == null
                ? new Asked(viewer.name(), Input.TYPED, PersonalData.mask(request.text()))
                : new Asked(viewer.name(), Input.BUTTON, request.action());
        return requests.record(asked, () -> chat.send(viewer, id, request), ChatDescription::of);
    }

    @PostMapping("/conversations/{id}/simple-words")
    ResponseEntity<ChatView> simpleWords(@PathVariable UUID id, Authentication who) {
        if (!simpleWords.isAvailable()) return ResponseEntity.noContent().build();
        Viewer viewer = Viewer.of(who);
        Asked asked = new Asked(viewer.name(), Input.SIMPLER_WORDS, null);
        Optional<ChatView> added = requests.record(
                asked,
                () -> simpleWords.addSimpleWords(viewer, id),
                view -> view.map(ChatDescription::ofSimplerWords).orElse(Answered.nothing(id)));
        return added.map(ResponseEntity::ok).orElse(ResponseEntity.noContent().build());
    }
}
