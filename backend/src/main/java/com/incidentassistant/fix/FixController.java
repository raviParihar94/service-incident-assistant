package com.incidentassistant.fix;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** The team adds fixes and an approver publishes them. SecurityConfig decides who may do what. */
@RestController
@RequestMapping("/api/admin/fixes")
class FixController {
    private final FixService service;

    FixController(FixService service) {
        this.service = service;
    }

    @GetMapping
    List<Fix> all() {
        return service.all();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Fix create(@Valid @RequestBody FixRequest request, Principal user) {
        return service.create(request, user.getName());
    }

    @PutMapping("/{id}")
    Fix update(@PathVariable long id, @Valid @RequestBody FixRequest request, Principal user) {
        return service.update(id, request, user.getName());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }

    /** version: the version that the approver has read. */
    @PostMapping("/{id}/approve")
    Fix approve(@PathVariable long id, @RequestParam int version, Principal user) {
        return service.approve(id, version, user.getName());
    }

    @PostMapping("/{id}/retire")
    Fix retire(@PathVariable long id) {
        return service.retire(id);
    }
}
