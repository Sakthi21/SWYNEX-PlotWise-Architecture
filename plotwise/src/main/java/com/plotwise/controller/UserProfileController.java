package com.plotwise.controller;

import com.plotwise.dto.ApiMessageResponse;
import com.plotwise.dto.ChangePasswordRequest;
import com.plotwise.dto.UpdateProfileRequest;
import com.plotwise.dto.UserResponse;
import com.plotwise.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserProfileController {

    private final UserService userService;

    public UserProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(userService.getProfile(authentication.getName()));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {

        return ResponseEntity.ok(userService.updateProfile(authentication.getName(), request));
    }

    @PatchMapping("/me/password")
    public ResponseEntity<ApiMessageResponse> changeMyPassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {

        userService.changePassword(authentication.getName(), request);
        return ResponseEntity.ok(new ApiMessageResponse("Password updated successfully"));
    }
}
