package com.cadence.lms.controller;

import com.cadence.lms.dto.LmsDtos.*;
import com.cadence.lms.security.CustomUserDetails;
import com.cadence.lms.service.CertificateService;
import com.cadence.lms.service.DiscussionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CommunityController {

    private final DiscussionService discussionService;
    private final CertificateService certificateService;

    public CommunityController(DiscussionService discussionService, CertificateService certificateService) {
        this.discussionService = discussionService;
        this.certificateService = certificateService;
    }

    @GetMapping("/api/courses/{courseId}/discussions")
    public List<DiscussionPostDto> listDiscussions(@PathVariable Long courseId) {
        return discussionService.listByCourse(courseId);
    }

    @PostMapping("/api/courses/{courseId}/discussions")
    public ResponseEntity<DiscussionPostDto> createDiscussion(@PathVariable Long courseId,
                                                              @Valid @RequestBody CreateDiscussionRequest request,
                                                              @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(discussionService.createPost(courseId, user.getId(), request));
    }

    @GetMapping("/api/certificates")
    public List<CertificateDto> listCertificates(@AuthenticationPrincipal CustomUserDetails user) {
        return certificateService.listUserCertificates(user.getId());
    }

    @PostMapping("/api/certificates/issue/{courseId}")
    public CertificateDto issueCertificate(@PathVariable Long courseId,
                                           @AuthenticationPrincipal CustomUserDetails user) {
        return certificateService.issueCertificate(user.getId(), courseId);
    }

    @GetMapping("/api/certificates/verify/{code}")
    public CertificateDto verifyCertificate(@PathVariable String code) {
        return certificateService.verifyCode(code);
    }
}
