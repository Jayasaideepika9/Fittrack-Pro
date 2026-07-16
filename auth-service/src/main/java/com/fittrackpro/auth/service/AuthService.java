package com.fittrackpro.auth.service;

import com.fittrackpro.auth.client.NotificationEmailClient;
import com.fittrackpro.auth.dto.AdminAccountRequest;
import com.fittrackpro.auth.dto.AdminAccountResponse;
import com.fittrackpro.auth.dto.AuthResponse;
import com.fittrackpro.auth.dto.ForgotPasswordRequest;
import com.fittrackpro.auth.dto.GymRequest;
import com.fittrackpro.auth.dto.GymResponse;
import com.fittrackpro.auth.dto.LoginRequest;
import com.fittrackpro.auth.dto.MessageResponse;
import com.fittrackpro.auth.dto.PasswordResetEmailRequest;
import com.fittrackpro.auth.dto.RegisterRequest;
import com.fittrackpro.auth.dto.ResetPasswordRequest;
import com.fittrackpro.auth.dto.TrainerOptionResponse;
import com.fittrackpro.auth.entity.AppUser;
import com.fittrackpro.auth.entity.Gym;
import com.fittrackpro.auth.entity.Role;
import com.fittrackpro.auth.repository.AppUserRepository;
import com.fittrackpro.auth.repository.GymRepository;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.List;
import java.util.UUID;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private static final String OWNS_BILLIONS_EMAIL = "ownsbillions@gmail.com";
    private static final String OWNS_BILLIONS_GYM_CODE = "PC106";

    private final AppUserRepository appUserRepository;
    private final GymRepository gymRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserProfileProvisioningService userProfileProvisioningService;
    private final NotificationEmailClient notificationEmailClient;

    public AuthService(AppUserRepository appUserRepository,
                       GymRepository gymRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager,
                       UserProfileProvisioningService userProfileProvisioningService,
                       NotificationEmailClient notificationEmailClient) {
        this.appUserRepository = appUserRepository;
        this.gymRepository = gymRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userProfileProvisioningService = userProfileProvisioningService;
        this.notificationEmailClient = notificationEmailClient;
    }

    public AuthResponse register(RegisterRequest request) {
        if (request.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admin accounts cannot be created through registration");
        }
        if (appUserRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        AppUser assignedTrainer = resolveAssignedTrainer(request);
        boolean personalUse = resolvePersonalUse(request);

        AppUser user = new AppUser();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        if (request.getRole() == Role.TRAINER) {
            Gym gym = resolveGym(request.getGymCode());
            user.setGymCode(gym.getGymCode());
            user.setGymName(gym.getGymName());
            user.setExperienceYears(request.getExperienceYears());
            user.setSpecialization(request.getSpecialization());
            user.setRating(request.getRating());
        } else if (assignedTrainer != null) {
            user.setGymCode(assignedTrainer.getGymCode());
            user.setGymName(assignedTrainer.getGymName());
            user.setAssignedTrainerId(assignedTrainer.getId());
            user.setAssignedTrainerName(assignedTrainer.getName());
            user.setAssignedTrainerCode(assignedTrainer.getTrainerCode());
        }
        user = appUserRepository.save(user);
        if (request.getRole() == Role.TRAINER) {
            user.setTrainerCode(generateTrainerCode(user.getId()));
            user = appUserRepository.save(user);
        }
        userProfileProvisioningService.provisionProfile(
                user,
                assignedTrainer,
                new UserProfileProvisioningService.RegisterRequestSource(
                        request.getAge(),
                        request.getHeight(),
                        request.getWeight(),
                        request.getFitnessGoal()
                ),
                personalUse
        );

        return buildResponse(user);
    }

    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        AppUser user = appUserRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("No account found for that email"));
        String resetCode = generateResetCode();
        user.setPasswordResetCode(passwordEncoder.encode(resetCode));
        user.setPasswordResetExpiresAt(LocalDateTime.now().plusMinutes(20));
        appUserRepository.save(user);
        notificationEmailClient.sendPasswordResetEmail(
                new PasswordResetEmailRequest(user.getEmail(), user.getName(), resetCode)
        );
        return new MessageResponse("Password reset code sent to your email.");
    }

    public MessageResponse resetPassword(ResetPasswordRequest request) {
        AppUser user = appUserRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid reset code or email"));
        if (user.getPasswordResetExpiresAt() == null || user.getPasswordResetExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Reset code expired. Request a new one.");
        }
        if (user.getPasswordResetCode() == null
                || !passwordEncoder.matches(request.getResetCode(), user.getPasswordResetCode())) {
            throw new IllegalArgumentException("Invalid reset code or email");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setPasswordResetCode(null);
        user.setPasswordResetExpiresAt(null);
        appUserRepository.save(user);
        return new MessageResponse("Password has been reset successfully.");
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        AppUser user = appUserRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        user = ensureTrainerCode(user);

        return buildResponse(user);
    }

    public List<TrainerOptionResponse> getTrainerOptions(String gymCode) {
        ensureDefaultGyms();
        String normalizedGymCode = normalizeGymCode(gymCode);
        List<AppUser> trainers = normalizedGymCode == null
                ? appUserRepository.findByRole(Role.TRAINER)
                : appUserRepository.findByRoleAndGymCodeIgnoreCase(Role.TRAINER, normalizedGymCode);
        return trainers.stream()
                .map(this::ensureTrainerCode)
                .map(this::applyLegacyGymDefaults)
                .filter(user -> normalizedGymCode == null
                        || (user.getGymCode() != null && normalizedGymCode.equalsIgnoreCase(user.getGymCode())))
                .map(user -> new TrainerOptionResponse(user.getId(), user.getName(), user.getTrainerCode(),
                        user.getGymName(), user.getGymCode(), user.getExperienceYears(),
                        user.getSpecialization(), user.getRating()))
                .toList();
    }

    public List<GymResponse> getGyms() {
        ensureDefaultGyms();
        return gymRepository.findAll().stream()
                .filter(gym -> Boolean.TRUE.equals(gym.getActive()))
                .map(this::toGymResponse)
                .sorted(java.util.Comparator.comparing(GymResponse::getGymName))
                .toList();
    }

    public List<GymResponse> getAllGyms() {
        ensureDefaultGyms();
        return gymRepository.findAll().stream()
                .map(this::toGymResponse)
                .sorted(java.util.Comparator.comparing(GymResponse::getGymName))
                .toList();
    }

    public GymResponse createGym(GymRequest request) {
        ensureDefaultGyms();
        String gymCode = normalizeGymCode(request.getGymCode());
        if (gymRepository.existsById(gymCode)) {
            throw new IllegalArgumentException("Gym code already exists");
        }
        Gym gym = new Gym(gymCode, request.getGymName());
        applyGymRequest(gym, request);
        Gym saved = gymRepository.save(gym);
        return toGymResponse(saved);
    }

    public GymResponse updateGym(String gymCode, GymRequest request) {
        ensureDefaultGyms();
        String normalizedCode = normalizeGymCode(gymCode);
        Gym gym = gymRepository.findById(normalizedCode)
                .orElseThrow(() -> new IllegalArgumentException("Gym not found"));
        applyGymRequest(gym, request);
        Gym saved = gymRepository.save(gym);
        return toGymResponse(saved);
    }

    public void deleteGym(String gymCode) {
        ensureDefaultGyms();
        gymRepository.deleteById(normalizeGymCode(gymCode));
    }

    public List<AdminAccountResponse> getAdminAccounts() {
        return appUserRepository.findAll().stream()
                .filter(user -> user.getRole() != Role.ADMIN)
                .map(this::toAdminAccount)
                .toList();
    }

    public void requireAdmin(String authorizationHeader) {
        if (!jwtService.hasRole(authorizationHeader, Role.ADMIN)) {
            throw new IllegalArgumentException("Admin authorization is required");
        }
    }

    public AdminAccountResponse createAdminAccount(AdminAccountRequest request) {
        if (request.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admin accounts cannot be created here");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required for new accounts");
        }
        if (appUserRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }
        AppUser user = new AppUser();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());
        applyGymFromRequest(user, request.getGymCode());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user = appUserRepository.save(user);
        if (user.getRole() == Role.TRAINER) {
            user = ensureTrainerCode(user);
            user.setExperienceYears(request.getExperienceYears());
            user.setSpecialization(request.getSpecialization());
            user.setRating(request.getRating());
        }
        return toAdminAccount(user);
    }

    public AdminAccountResponse updateAdminAccount(Long id, AdminAccountRequest request) {
        AppUser user = appUserRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        if (user.getRole() == Role.ADMIN || request.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admin account cannot be edited here");
        }
        appUserRepository.findByEmail(request.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Email is already registered");
                });
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (user.getRole() == Role.TRAINER) {
            user = ensureTrainerCode(user);
            applyGymFromRequest(user, request.getGymCode());
            user.setExperienceYears(request.getExperienceYears());
            user.setSpecialization(request.getSpecialization());
            user.setRating(request.getRating());
        } else {
            user.setTrainerCode(null);
            user.setGymCode(null);
            user.setGymName(null);
            user.setExperienceYears(null);
            user.setSpecialization(null);
            user.setRating(null);
        }
        return toAdminAccount(appUserRepository.save(user));
    }

    public void deleteAdminAccount(Long id) {
        AppUser user = appUserRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
        if (user.getRole() == Role.ADMIN) {
            throw new IllegalArgumentException("Admin account cannot be deleted");
        }
        appUserRepository.delete(user);
    }

    private AuthResponse buildResponse(AppUser user) {
        user = applyLegacyGymDefaults(user);
        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getTrainerCode(),
                user.getGymName(),
                user.getGymCode(),
                jwtService.generateToken(user)
        );
    }

    private AppUser resolveAssignedTrainer(RegisterRequest request) {
        if (request.getRole() != Role.USER || resolvePersonalUse(request)) {
            return null;
        }
        String trainerCode = normalizeTrainerCode(request.getTrainerCode());
        if (trainerCode == null) {
            throw new IllegalArgumentException("Trainer code is required when user selects trainer-assisted mode");
        }
        AppUser trainer = appUserRepository.findByTrainerCode(trainerCode)
                .orElseThrow(() -> new IllegalArgumentException("Trainer code not found"));
        if (trainer.getRole() != Role.TRAINER) {
            throw new IllegalArgumentException("Provided trainer code does not belong to a trainer");
        }
        String requestedGymCode = normalizeGymCode(request.getGymCode());
        if (requestedGymCode == null) {
            throw new IllegalArgumentException("Gym is required when user selects trainer-assisted mode");
        }
        trainer = applyLegacyGymDefaults(trainer);
        if (trainer.getGymCode() == null || !requestedGymCode.equalsIgnoreCase(trainer.getGymCode())) {
            throw new IllegalArgumentException("Selected trainer does not belong to the selected gym");
        }
        return trainer;
    }

    private boolean resolvePersonalUse(RegisterRequest request) {
        return request.getRole() != Role.USER || Boolean.TRUE.equals(request.getPersonalUse());
    }

    private String normalizeTrainerCode(String trainerCode) {
        if (trainerCode == null || trainerCode.isBlank()) {
            return null;
        }
        return trainerCode.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeGymCode(String gymCode) {
        if (gymCode == null || gymCode.isBlank()) {
            return null;
        }
        return gymCode.trim().toUpperCase(Locale.ROOT);
    }

    private Gym resolveGym(String gymCode) {
        ensureDefaultGyms();
        String normalizedCode = normalizeGymCode(gymCode);
        if (normalizedCode == null) {
            throw new IllegalArgumentException("Gym is required for trainer registration");
        }
        return gymRepository.findById(normalizedCode)
                .orElseThrow(() -> new IllegalArgumentException("Gym code not found"));
    }

    private void applyGymFromRequest(AppUser user, String gymCode) {
        if (user.getRole() != Role.TRAINER) {
            return;
        }
        Gym gym = resolveGym(gymCode);
        user.setGymCode(gym.getGymCode());
        user.setGymName(gym.getGymName());
    }

    private void applyGymRequest(Gym gym, GymRequest request) {
        gym.setGymName(request.getGymName());
        gym.setAddress(request.getAddress());
        gym.setContact(request.getContact());
        gym.setDescription(request.getDescription());
        gym.setFacilities(request.getFacilities());
        gym.setActive(request.getActive() == null || Boolean.TRUE.equals(request.getActive()));
    }

    private GymResponse toGymResponse(Gym gym) {
        return new GymResponse(gym.getGymName(), gym.getGymCode(), gym.getAddress(), gym.getContact(),
                gym.getDescription(), gym.getFacilities(), gym.getActive());
    }

    private AppUser applyLegacyGymDefaults(AppUser user) {
        if (user == null) {
            return null;
        }
        if (OWNS_BILLIONS_EMAIL.equalsIgnoreCase(user.getEmail())) {
            Gym gym = resolveGym(OWNS_BILLIONS_GYM_CODE);
            user.setGymCode(gym.getGymCode());
            user.setGymName(gym.getGymName());
            return appUserRepository.save(user);
        }
        if (user.getRole() == Role.TRAINER && (user.getGymCode() == null || user.getGymCode().isBlank())) {
            Gym gym = resolveGym(OWNS_BILLIONS_GYM_CODE);
            user.setGymCode(gym.getGymCode());
            user.setGymName(gym.getGymName());
            return appUserRepository.save(user);
        }
        return user;
    }

    private void ensureDefaultGyms() {
        defaultGyms().forEach(gym -> {
            if (!gymRepository.existsById(gym.getGymCode())) {
                gymRepository.save(gym);
            }
        });
    }

    private List<Gym> defaultGyms() {
        return List.of(
                new Gym("IP101", "Iron Pulse Fitness"),
                new Gym("TS102", "Titan Strength Club"),
                new Gym("FZ103", "FlexZone Gym"),
                new Gym("EM104", "Elite Muscle Factory"),
                new Gym("BM105", "Beast Mode Fitness"),
                new Gym("PC106", "PowerCore Gym"),
                new Gym("UF107", "UrbanFit Studio"),
                new Gym("AS108", "Alpha Strength Arena"),
                new Gym("ZH109", "Zenith Fitness Hub"),
                new Gym("SI110", "Spartan Iron Club")
        );
    }

    private String generateTrainerCode(Long userId) {
        return "FTP-TR-" + String.format("%04d", userId);
    }

    private String generateResetCode() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase(Locale.ROOT);
    }

    private AppUser ensureTrainerCode(AppUser user) {
        if (user.getRole() == Role.TRAINER && (user.getTrainerCode() == null || user.getTrainerCode().isBlank())) {
            user.setTrainerCode(generateTrainerCode(user.getId()));
            return appUserRepository.save(user);
        }
        return user;
    }

    private AdminAccountResponse toAdminAccount(AppUser user) {
        user = applyLegacyGymDefaults(user);
        return new AdminAccountResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getTrainerCode(), user.getGymName(), user.getGymCode(), user.getExperienceYears(),
                user.getSpecialization(), user.getRating());
    }
}
