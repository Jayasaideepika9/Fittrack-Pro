package com.fittrackpro.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fittrackpro.auth.client.NotificationEmailClient;
import com.fittrackpro.auth.dto.AuthResponse;
import com.fittrackpro.auth.dto.ForgotPasswordRequest;
import com.fittrackpro.auth.dto.LoginRequest;
import com.fittrackpro.auth.dto.PasswordResetEmailRequest;
import com.fittrackpro.auth.dto.RegisterRequest;
import com.fittrackpro.auth.dto.ResetPasswordRequest;
import com.fittrackpro.auth.entity.AppUser;
import com.fittrackpro.auth.entity.Gym;
import com.fittrackpro.auth.entity.Role;
import com.fittrackpro.auth.repository.AppUserRepository;
import com.fittrackpro.auth.repository.GymRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private GymRepository gymRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserProfileProvisioningService userProfileProvisioningService;

    @Mock
    private NotificationEmailClient notificationEmailClient;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerShouldCreateUserAndReturnToken() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Trainer");
        request.setEmail("trainer@fittrackpro.com");
        request.setPassword("Trainer@123");
        request.setRole(Role.TRAINER);
        request.setGymCode("PC106");

        when(appUserRepository.existsByEmail("trainer@fittrackpro.com")).thenReturn(false);
        when(passwordEncoder.encode("Trainer@123")).thenReturn("encoded");
        when(gymRepository.existsById(any(String.class))).thenReturn(true);
        when(gymRepository.findById("PC106")).thenReturn(Optional.of(new Gym("PC106", "PowerCore Gym")));
        when(appUserRepository.save(any(AppUser.class))).thenAnswer(invocation -> {
            AppUser user = invocation.getArgument(0);
            if (user.getId() == null) {
                user.setId(1L);
            }
            return user;
        });
        when(jwtService.generateToken(any(AppUser.class))).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertEquals(1L, response.getId());
        assertEquals("jwt-token", response.getToken());
        assertEquals(Role.TRAINER, response.getRole());
        assertEquals("FTP-TR-0001", response.getTrainerCode());
        assertEquals(false, response.getTrainerApproved());
        verify(userProfileProvisioningService).provisionProfile(any(AppUser.class), any(),
                any(UserProfileProvisioningService.RegisterRequestSource.class), any(Boolean.class));
    }

    @Test
    void registerShouldRejectDuplicateEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("trainer@fittrackpro.com");

        when(appUserRepository.existsByEmail("trainer@fittrackpro.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> authService.register(request));
    }

    @Test
    void getTrainerOptionsShouldFilterByGymCode() {
        AppUser matchingTrainer = new AppUser(1L, "Priya Trainer", "priya@fittrackpro.com", "encoded", Role.TRAINER);
        matchingTrainer.setTrainerCode("FTP-TR-0001");
        matchingTrainer.setGymCode("PC106");
        matchingTrainer.setGymName("PowerCore Gym");

        when(gymRepository.existsById(any(String.class))).thenReturn(true);
        when(appUserRepository.findApprovedTrainersByGymCode(Role.TRAINER, "PC106")).thenReturn(List.of(matchingTrainer));

        var trainers = authService.getTrainerOptions("pc106");

        assertEquals(1, trainers.size());
        assertEquals("Priya Trainer", trainers.get(0).getName());
        assertEquals("PC106", trainers.get(0).getGymCode());
    }

    @Test
    void registerUserUnderTrainerShouldRequireMatchingGym() {
        RegisterRequest request = new RegisterRequest();
        request.setName("User");
        request.setEmail("user@fittrackpro.com");
        request.setPassword("User@123");
        request.setRole(Role.USER);
        request.setPersonalUse(false);
        request.setTrainerCode("FTP-TR-0001");

        when(appUserRepository.existsByEmail("user@fittrackpro.com")).thenReturn(false);
        when(appUserRepository.findByTrainerCode("FTP-TR-0001"))
                .thenReturn(Optional.of(new AppUser(1L, "Trainer", "trainer@fittrackpro.com", "encoded", Role.TRAINER)));

        assertThrows(IllegalArgumentException.class, () -> authService.register(request));
    }

    @Test
    void registerUserUnderTrainerShouldProvisionSelectedGymAndTrainer() {
        RegisterRequest request = new RegisterRequest();
        request.setName("User");
        request.setEmail("user@fittrackpro.com");
        request.setPassword("User@123");
        request.setRole(Role.USER);
        request.setPersonalUse(false);
        request.setTrainerCode("FTP-TR-0001");
        request.setGymCode("PC106");

        AppUser trainer = new AppUser(1L, "Priya Trainer", "trainer@fittrackpro.com", "encoded", Role.TRAINER);
        trainer.setTrainerCode("FTP-TR-0001");
        trainer.setGymCode("PC106");
        trainer.setGymName("PowerCore Gym");

        when(appUserRepository.existsByEmail("user@fittrackpro.com")).thenReturn(false);
        when(appUserRepository.findByTrainerCode("FTP-TR-0001")).thenReturn(Optional.of(trainer));
        when(passwordEncoder.encode("User@123")).thenReturn("encoded");
        when(appUserRepository.save(any(AppUser.class))).thenAnswer(invocation -> {
            AppUser user = invocation.getArgument(0);
            if (user.getId() == null) {
                user.setId(2L);
            }
            return user;
        });
        when(jwtService.generateToken(any(AppUser.class))).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertEquals(Role.USER, response.getRole());
        ArgumentCaptor<AppUser> trainerCaptor = ArgumentCaptor.forClass(AppUser.class);
        verify(userProfileProvisioningService).provisionProfile(any(AppUser.class), trainerCaptor.capture(),
                any(UserProfileProvisioningService.RegisterRequestSource.class), eq(false));
        assertEquals("FTP-TR-0001", trainerCaptor.getValue().getTrainerCode());
        assertEquals("PC106", trainerCaptor.getValue().getGymCode());
    }

    @Test
    void loginShouldReturnTokenForValidUser() {
        LoginRequest request = new LoginRequest();
        request.setEmail("user@fittrackpro.com");
        request.setPassword("123456");

        AppUser user = new AppUser(2L, "User", "user@fittrackpro.com", "encoded", Role.USER);
        when(appUserRepository.findByEmail("user@fittrackpro.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("user-token");

        AuthResponse response = authService.login(request);

        assertEquals("user-token", response.getToken());
        assertEquals(2L, response.getId());
    }

    @Test
    void forgotPasswordShouldStoreHashedOtpAndEmailPlainOtp() {
        ForgotPasswordRequest request = new ForgotPasswordRequest();
        request.setEmail("user@fittrackpro.com");
        AppUser user = new AppUser(2L, "User", "user@fittrackpro.com", "encoded", Role.USER);

        when(appUserRepository.findByEmail("user@fittrackpro.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode(any(String.class))).thenReturn("hashed-otp");

        authService.forgotPassword(request);

        assertEquals("hashed-otp", user.getPasswordResetCode());
        verify(appUserRepository).save(user);
        ArgumentCaptor<PasswordResetEmailRequest> emailCaptor =
                ArgumentCaptor.forClass(PasswordResetEmailRequest.class);
        verify(notificationEmailClient).sendPasswordResetEmail(emailCaptor.capture());
        assertEquals("user@fittrackpro.com", emailCaptor.getValue().getEmail());
        assertEquals(6, emailCaptor.getValue().getResetCode().length());
    }

    @Test
    void resetPasswordShouldValidateHashedOtpBeforeChangingPassword() {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setEmail("user@fittrackpro.com");
        request.setResetCode("ABC123");
        request.setNewPassword("new-password");
        AppUser user = new AppUser(2L, "User", "user@fittrackpro.com", "old-password", Role.USER);
        user.setPasswordResetCode("hashed-otp");
        user.setPasswordResetExpiresAt(LocalDateTime.now().plusMinutes(10));

        when(appUserRepository.findByEmail("user@fittrackpro.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("ABC123", "hashed-otp")).thenReturn(true);
        when(passwordEncoder.encode(eq("new-password"))).thenReturn("encoded-new-password");

        authService.resetPassword(request);

        assertEquals("encoded-new-password", user.getPassword());
        assertEquals(null, user.getPasswordResetCode());
        assertEquals(null, user.getPasswordResetExpiresAt());
        verify(appUserRepository).save(user);
    }
}
