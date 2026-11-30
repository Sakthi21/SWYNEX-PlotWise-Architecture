package com.plotwise.controller;

import com.plotwise.dto.ArchitectProfileResponse;
import com.plotwise.model.VerificationStatus;
import com.plotwise.service.ArchitectService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/architects")
public class ArchitectDiscoveryController {

    private final ArchitectService architectService;

    public ArchitectDiscoveryController(ArchitectService architectService) {
        this.architectService = architectService;
    }

    @GetMapping
    public ResponseEntity<List<ArchitectProfileResponse>> browseArchitects(
            @RequestParam(required = false) VerificationStatus status,
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) Integer minExperience) {

        return ResponseEntity.ok(
                architectService.discoverArchitects(status, specialization, minExperience)
        );
    }

    @GetMapping("/{architectId}")
    public ResponseEntity<ArchitectProfileResponse> getArchitectProfile(
            @PathVariable Long architectId) {

        return ResponseEntity.ok(architectService.getArchitectPublicProfile(architectId));
    }
}

