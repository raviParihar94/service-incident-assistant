package com.incidentassistant.upload;

import java.io.IOException;
import java.io.InputStream;
import java.security.Principal;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Team and approver can check a file. Only an approver can add it (see SecurityConfig). */
@RestController
@RequestMapping("/api/admin/incidents")
class UploadController {
    private static final String XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private final UploadService uploads;
    private final SampleFile sample;

    UploadController(UploadService uploads, SampleFile sample) {
        this.uploads = uploads;
        this.sample = sample;
    }

    @PostMapping("/check")
    UploadReport check(@RequestParam MultipartFile file) throws IOException {
        try (InputStream in = file.getInputStream()) {
            return uploads.check(in);
        }
    }

    @PostMapping
    UploadReport add(@RequestParam MultipartFile file, @RequestParam Source source, Principal user) throws IOException {
        try (InputStream in = file.getInputStream()) {
            return uploads.add(in, source, user.getName());
        }
    }

    @GetMapping("/sample")
    ResponseEntity<byte[]> sample() throws IOException {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, XLSX)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"incidents-sample.xlsx\"")
                .body(sample.create());
    }
}
