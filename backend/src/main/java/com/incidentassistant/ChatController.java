package com.incidentassistant;

import com.incidentassistant.Model.*;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
class ChatController {
    private final ChatService chat;
    private final ConversationRepository conversations;
    private final KnowledgeRepository knowledge;

    ChatController(ChatService chat, ConversationRepository conversations, KnowledgeRepository knowledge) {
        this.chat = chat; this.conversations = conversations; this.knowledge = knowledge;
    }

    @GetMapping("/me") Map<String, String> me(Authentication who) { return Map.of("name", who.getName(), "role", role(who)); }
    @GetMapping("/me/recent") List<Recent> recent(Authentication who) { return conversations.recent(who.getName()); }
    @GetMapping("/top-incidents") List<TopIncident> top(Authentication who) { return knowledge.top(internal(who)); }
    @GetMapping("/stats") Stats stats() { return knowledge.stats(); }
    @GetMapping("/common-questions") List<String> common() { return knowledge.common(); }

    @PostMapping("/conversations")
    ChatView start(@Valid @RequestBody StartRequest r, Authentication who) { return chat.start(who.getName(), internal(who), r.screen()); }

    @GetMapping("/conversations/{id}")
    ChatView view(@PathVariable UUID id, Authentication who) { return chat.view(who.getName(), internal(who), id); }

    @PostMapping("/conversations/{id}/messages")
    ChatView send(@PathVariable UUID id, @Valid @RequestBody SendRequest r, Authentication who) {
        return chat.send(who.getName(), internal(who), id, r);
    }

    @PostMapping("/conversations/{id}/simple-words")
    ResponseEntity<ChatView> simpleWords(@PathVariable UUID id, Authentication who) {
        return chat.simpleWords(who.getName(), internal(who), id).map(ResponseEntity::ok).orElse(ResponseEntity.noContent().build());
    }

    private static boolean internal(Authentication who) { return !role(who).equals("DEALER"); }

    private static String role(Authentication who) {
        return List.of("APPROVER", "TEAM").stream().filter(r -> who.getAuthorities().stream().anyMatch(a -> ("ROLE_" + r).equals(a.getAuthority()))).findFirst().orElse("DEALER");
    }
}
