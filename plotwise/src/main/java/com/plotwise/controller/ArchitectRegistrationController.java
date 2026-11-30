package com.plotwise.controller;

import com.plotwise.dto.ApiMessageResponse;
import com.plotwise.dto.ArchitectRegisterRequest;
import com.plotwise.service.ArchitectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/architect")
public class ArchitectRegistrationController {

    private final ArchitectService architectService;

    public ArchitectRegistrationController(ArchitectService architectService) {
        this.architectService = architectService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiMessageResponse> registerArchitect(
            @Valid @RequestBody ArchitectRegisterRequest request) {

        String message = architectService.registerArchitect(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiMessageResponse(message));
    }
}
