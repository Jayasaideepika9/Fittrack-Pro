package com.fittrackpro.user.controller;

import com.fittrackpro.user.dto.UserProfileCreateRequest;
import com.fittrackpro.user.dto.UserProfileRequest;
import com.fittrackpro.user.dto.UserProfileResponse;
import com.fittrackpro.user.service.UserProfileService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserProfileController {

    private final UserProfileService userProfileService;

    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @org.springframework.web.bind.annotation.PostMapping
    @org.springframework.web.bind.annotation.ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public UserProfileResponse create(@Valid @RequestBody UserProfileCreateRequest request) {
        return userProfileService.create(request);
    }

    @GetMapping("/{id}")
    public UserProfileResponse getById(@PathVariable Long id) {
        return userProfileService.getById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public UserProfileResponse update(@PathVariable Long id, @Valid @RequestBody UserProfileRequest request) {
        return userProfileService.update(id, request);
    }

    @GetMapping
    @PreAuthorize("hasRole('TRAINER')")
    public List<UserProfileResponse> getAll() {
        return userProfileService.getAll();
    }

    @GetMapping("/page")
    @PreAuthorize("hasRole('TRAINER')")
    public Page<UserProfileResponse> getAllPage(Pageable pageable) {
        return userProfileService.getAll(pageable);
    }

    @GetMapping("/trainer/{trainerId}")
    @PreAuthorize("hasRole('TRAINER')")
    public List<UserProfileResponse> getByTrainerId(@PathVariable Long trainerId) {
        return userProfileService.getByTrainerId(trainerId);
    }

    @GetMapping("/trainer/{trainerId}/page")
    @PreAuthorize("hasRole('TRAINER')")
    public Page<UserProfileResponse> getByTrainerIdPage(@PathVariable Long trainerId, Pageable pageable) {
        return userProfileService.getByTrainerId(trainerId, pageable);
    }
}
