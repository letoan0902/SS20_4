package org.example.ss20_4.controller;

import lombok.RequiredArgsConstructor;
import org.example.ss20_4.dto.ClaimCertificateResponse;
import org.example.ss20_4.dto.ProgressResponse;
import org.example.ss20_4.entity.Student;
import org.example.ss20_4.service.StudyService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/elearning/study")
@RequiredArgsConstructor
public class StudyController {

    private final StudyService studyService;

    @GetMapping("/my-progress")
    public ProgressResponse getMyProgress(Authentication authentication) {
        return studyService.getMyProgress((Student) authentication.getPrincipal());
    }

    @PostMapping("/{courseId}/claim-certificate")
    public ClaimCertificateResponse claimCertificate(Authentication authentication, @PathVariable Long courseId) {
        return studyService.claimCertificate((Student) authentication.getPrincipal(), courseId);
    }
}
