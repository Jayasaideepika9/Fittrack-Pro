package com.fittrackpro.auth.controller;

import com.fittrackpro.auth.dto.AdminAccountRequest;
import com.fittrackpro.auth.dto.AdminAccountResponse;
import com.fittrackpro.auth.dto.AuthResponse;
import com.fittrackpro.auth.dto.ForgotPasswordRequest;
import com.fittrackpro.auth.dto.GymRequest;
import com.fittrackpro.auth.dto.GymResponse;
import com.fittrackpro.auth.dto.LoginRequest;
import com.fittrackpro.auth.dto.MessageResponse;
import com.fittrackpro.auth.dto.MembershipPlanRequest;
import com.fittrackpro.auth.dto.MembershipPlanResponse;
import com.fittrackpro.auth.dto.MembershipStatusResponse;
import com.fittrackpro.auth.dto.PaymentVerificationRequest;
import com.fittrackpro.auth.dto.RazorpayOrderRequest;
import com.fittrackpro.auth.dto.RazorpayOrderResponse;
import com.fittrackpro.auth.dto.RegisterRequest;
import com.fittrackpro.auth.dto.ResetPasswordRequest;
import com.fittrackpro.auth.dto.TrainerOptionResponse;
import com.fittrackpro.auth.service.AuthService;
import com.fittrackpro.auth.service.MembershipService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final MembershipService membershipService;

    public AuthController(AuthService authService, MembershipService membershipService) {
        this.authService = authService;
        this.membershipService = membershipService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }

    @GetMapping("/trainers")
    public List<TrainerOptionResponse> trainers(@RequestParam(required = false) String gymCode) {
        return authService.getTrainerOptions(gymCode);
    }

    @GetMapping("/gyms")
    public List<GymResponse> gyms() {
        return authService.getGyms();
    }

    @GetMapping("/membership-plans")
    public List<MembershipPlanResponse> membershipPlans() {
        return membershipService.getActivePlans();
    }

    @GetMapping("/membership/status/{userId}")
    public MembershipStatusResponse membershipStatus(@PathVariable Long userId) {
        return membershipService.statusFor(userId);
    }

    @PostMapping("/payments/razorpay/order")
    public RazorpayOrderResponse createRazorpayOrder(@Valid @RequestBody RazorpayOrderRequest request) {
        return membershipService.createOrder(request);
    }

    @PostMapping("/payments/razorpay/verify")
    public MembershipStatusResponse verifyRazorpayPayment(@Valid @RequestBody PaymentVerificationRequest request) {
        return membershipService.verifyPayment(request);
    }

    @GetMapping("/admin/accounts")
    public List<AdminAccountResponse> getAdminAccounts(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);
        return authService.getAdminAccounts();
    }

    @GetMapping("/admin/gyms")
    public List<GymResponse> getAdminGyms(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);
        return authService.getAllGyms();
    }

    @GetMapping("/admin/membership-plans")
    public List<MembershipPlanResponse> getAdminMembershipPlans(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        authService.requireAdmin(authorizationHeader);
        return membershipService.getAllPlans();
    }

    @PostMapping("/admin/membership-plans")
    @ResponseStatus(HttpStatus.CREATED)
    public MembershipPlanResponse createMembershipPlan(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
                                                       @Valid @RequestBody MembershipPlanRequest request) {
        authService.requireAdmin(authorizationHeader);
        return membershipService.createPlan(request);
    }

    @PutMapping("/admin/membership-plans/{id}")
    public MembershipPlanResponse updateMembershipPlan(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
                                                       @PathVariable Long id,
                                                       @Valid @RequestBody MembershipPlanRequest request) {
        authService.requireAdmin(authorizationHeader);
        return membershipService.updatePlan(id, request);
    }

    @DeleteMapping("/admin/membership-plans/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMembershipPlan(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
                                     @PathVariable Long id) {
        authService.requireAdmin(authorizationHeader);
        membershipService.deletePlan(id);
    }

    @PostMapping("/admin/gyms")
    @ResponseStatus(HttpStatus.CREATED)
    public GymResponse createGym(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
                                 @Valid @RequestBody GymRequest request) {
        authService.requireAdmin(authorizationHeader);
        return authService.createGym(request);
    }

    @PutMapping("/admin/gyms/{gymCode}")
    public GymResponse updateGym(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
                                 @PathVariable String gymCode,
                                 @Valid @RequestBody GymRequest request) {
        authService.requireAdmin(authorizationHeader);
        return authService.updateGym(gymCode, request);
    }

    @DeleteMapping("/admin/gyms/{gymCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGym(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
                          @PathVariable String gymCode) {
        authService.requireAdmin(authorizationHeader);
        authService.deleteGym(gymCode);
    }

    @PostMapping("/admin/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminAccountResponse createAdminAccount(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
                                                   @Valid @RequestBody AdminAccountRequest request) {
        authService.requireAdmin(authorizationHeader);
        return authService.createAdminAccount(request);
    }

    @PutMapping("/admin/accounts/{id}")
    public AdminAccountResponse updateAdminAccount(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
                                                   @PathVariable Long id,
                                                   @Valid @RequestBody AdminAccountRequest request) {
        authService.requireAdmin(authorizationHeader);
        return authService.updateAdminAccount(id, request);
    }

    @PutMapping("/admin/accounts/{id}/approve-trainer")
    public AdminAccountResponse approveTrainer(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
                                               @PathVariable Long id) {
        authService.requireAdmin(authorizationHeader);
        return authService.approveTrainer(id);
    }

    @DeleteMapping("/admin/accounts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAdminAccount(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
                                   @PathVariable Long id) {
        authService.requireAdmin(authorizationHeader);
        authService.deleteAdminAccount(id);
    }
}
