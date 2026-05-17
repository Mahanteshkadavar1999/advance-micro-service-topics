package com.mk.profiling.controller;

import com.mk.profiling.client.PincodeClient;
import com.mk.profiling.dto.ProfileDto;
import com.mk.profiling.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
@Tag(name = "User Profile", description = "User profiling APIs")
public class ProfileController {

    private final ProfileService profileService;
    private final PincodeClient pincodeClient;

    @PostMapping
    @Operation(summary = "Create user profile")
    public ResponseEntity<ProfileDto.ApiResponse<ProfileDto.ProfileResponse>> createProfile(
            @RequestHeader("X-User-Id") Long userId,
            @RequestHeader("X-User-Mobile") String mobile,
            @Valid @RequestBody ProfileDto.CreateProfileRequest request) {
        ProfileDto.ProfileResponse response = profileService.createProfile(userId, mobile, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ProfileDto.ApiResponse.success("Profile created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get user profile")
    public ResponseEntity<ProfileDto.ApiResponse<ProfileDto.ProfileResponse>> getProfile(
            @RequestHeader("X-User-Id") Long userId) {
        ProfileDto.ProfileResponse response = profileService.getProfile(userId);
        return ResponseEntity.ok(ProfileDto.ApiResponse.success("Profile fetched", response));
    }

    @PutMapping
    @Operation(summary = "Update user profile")
    public ResponseEntity<ProfileDto.ApiResponse<ProfileDto.ProfileResponse>> updateProfile(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody ProfileDto.UpdateProfileRequest request) {
        ProfileDto.ProfileResponse response = profileService.updateProfile(userId, request);
        return ResponseEntity.ok(ProfileDto.ApiResponse.success("Profile updated", response));
    }

    @GetMapping("/pincode/{pincode}")
    @Operation(summary = "Validate and get details for a pincode")
    public ResponseEntity<ProfileDto.ApiResponse<PincodeClient.PincodeDetails>> getPincodeDetails(
            @PathVariable String pincode) {
        PincodeClient.PincodeDetails details = pincodeClient.fetchPincodeDetails(pincode);
        return ResponseEntity.ok(ProfileDto.ApiResponse.success("Pincode details", details));
    }

    // Internal endpoint called by other services
    @GetMapping("/internal/{userId}")
    @Operation(summary = "Internal: Get profile by userId")
    public ResponseEntity<ProfileDto.ProfileResponse> getProfileInternal(@PathVariable Long userId) {
        return ResponseEntity.ok(profileService.getProfile(userId));
    }

    @PatchMapping("/internal/{userId}/pan-verified")
    @Operation(summary = "Internal: Mark PAN as verified")
    public ResponseEntity<Void> markPanVerified(@PathVariable Long userId) {
        profileService.markPanVerified(userId);
        return ResponseEntity.ok().build();
    }
}