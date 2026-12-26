package com.incidentassistant.chat;

import com.incidentassistant.security.Viewer;
import jakarta.validation.Valid;
import java.util.List;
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

    ChatController(ChatService chat, SimpleWordsService simpleWords) {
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
        return chat.send(Viewer.of(who), id, request);
    }

    @PostMapping("/conversations/{id}/simple-words")
    ResponseEntity<ChatView> simpleWords(@PathVariable UUID id, Authentication who) {
        return simpleWords
                .addSimpleWords(Viewer.of(who), id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }
}
