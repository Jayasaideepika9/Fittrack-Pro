package com.fittrackpro.user.service;

import com.fittrackpro.user.dto.UserProfileCreateRequest;
import com.fittrackpro.user.dto.UserProfileRequest;
import com.fittrackpro.user.dto.UserProfileResponse;
import com.fittrackpro.user.entity.UserProfile;
import com.fittrackpro.user.repository.UserProfileRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class UserProfileService {

    private static final String OWNS_BILLIONS_EMAIL = "ownsbillions@gmail.com";
    private static final String OWNS_BILLIONS_GYM_NAME = "PowerCore Gym";
    private static final String OWNS_BILLIONS_GYM_CODE = "PC106";

    private final UserProfileRepository userProfileRepository;
    private final NotificationDispatchService notificationDispatchService;

    public UserProfileService(UserProfileRepository userProfileRepository, NotificationDispatchService notificationDispatchService) {
        this.userProfileRepository = userProfileRepository;
        this.notificationDispatchService = notificationDispatchService;
    }

    public UserProfileResponse create(UserProfileCreateRequest request) {
        if (userProfileRepository.existsById(request.getId())) {
            return mapToResponse(findEntity(request.getId()));
        }

        UserProfile profile = new UserProfile();
        profile.setId(request.getId());
        profile.setName(request.getName());
        profile.setEmail(request.getEmail());
        profile.setAssignedTrainerId(request.getTrainerId());
        profile.setAssignedTrainerCode(request.getTrainerCode());
        profile.setAssignedTrainerName(request.getTrainerName());
        profile.setPersonalUse(resolvePersonalUse(request.getTrainerId(), request.getPersonalUse()));
        profile.setAge(request.getAge());
        profile.setHeight(request.getHeight());
        profile.setWeight(request.getWeight());
        profile.setFitnessGoal(request.getFitnessGoal());
        profile.setGymName(resolveGymName(request.getEmail(), request.getGymName()));
        profile.setGymCode(resolveGymCode(request.getEmail(), request.getGymCode()));
        profile = userProfileRepository.save(profile);
        notificationDispatchService.notifyUser(profile.getId(), "Welcome to FitTrack Pro",
                "Your profile has been created. Complete your body metrics to unlock BMI insights.",
                "PROFILE");
        return mapToResponse(profile);
    }

    public UserProfileResponse getById(Long id) {
        return mapToResponse(findEntity(id));
    }

    public UserProfileResponse update(Long id, UserProfileRequest request) {
        UserProfile profile = findEntity(id);
        profile.setName(request.getName());
        profile.setEmail(request.getEmail());
        profile.setAge(request.getAge());
        profile.setHeight(request.getHeight());
        profile.setWeight(request.getWeight());
        profile.setFitnessGoal(request.getFitnessGoal());
        profile.setAssignedTrainerId(request.getAssignedTrainerId());
        profile.setAssignedTrainerCode(request.getAssignedTrainerCode());
        profile.setAssignedTrainerName(request.getAssignedTrainerName());
        profile.setPersonalUse(resolvePersonalUse(request.getAssignedTrainerId(), request.getPersonalUse()));
        profile.setGymName(resolveGymName(request.getEmail(), request.getGymName()));
        profile.setGymCode(resolveGymCode(request.getEmail(), request.getGymCode()));
        UserProfile savedProfile = userProfileRepository.save(profile);
        notificationDispatchService.notifyUser(savedProfile.getId(), "Profile updated",
                "Your body metrics and fitness profile were updated successfully.",
                "PROFILE");
        return mapToResponse(savedProfile);
    }

    public List<UserProfileResponse> getAll() {
        return userProfileRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    public Page<UserProfileResponse> getAll(Pageable pageable) {
        return userProfileRepository.findAll(pageable).map(this::mapToResponse);
    }

    public List<UserProfileResponse> getByTrainerId(Long trainerId) {
        return userProfileRepository.findByAssignedTrainerId(trainerId).stream().map(this::mapToResponse).toList();
    }

    public Page<UserProfileResponse> getByTrainerId(Long trainerId, Pageable pageable) {
        return userProfileRepository.findByAssignedTrainerId(trainerId, pageable).map(this::mapToResponse);
    }

    private UserProfile findEntity(Long id) {
        return userProfileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User profile not found"));
    }

    private UserProfileResponse mapToResponse(UserProfile profile) {
        Double bmi = calculateBmi(profile.getHeight(), profile.getWeight());
        return new UserProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getAge(),
                profile.getHeight(),
                profile.getWeight(),
                profile.getFitnessGoal(),
                bmi,
                bmi != null ? resolveBmiCategory(bmi) : "UNAVAILABLE",
                profile.getAssignedTrainerId(),
                profile.getAssignedTrainerCode(),
                profile.getAssignedTrainerName(),
                resolvePersonalUse(profile.getAssignedTrainerId(), profile.getPersonalUse()),
                resolveGymName(profile.getEmail(), profile.getGymName()),
                resolveGymCode(profile.getEmail(), profile.getGymCode())
        );
    }

    private String resolveGymName(String email, String gymName) {
        if (OWNS_BILLIONS_EMAIL.equalsIgnoreCase(String.valueOf(email))) {
            return OWNS_BILLIONS_GYM_NAME;
        }
        return gymName;
    }

    private String resolveGymCode(String email, String gymCode) {
        if (OWNS_BILLIONS_EMAIL.equalsIgnoreCase(String.valueOf(email))) {
            return OWNS_BILLIONS_GYM_CODE;
        }
        return gymCode;
    }

    private Double calculateBmi(Double height, Double weight) {
        if (height == null || weight == null || height <= 0) {
            return null;
        }
        double heightMeters = height / 100.0;
        double bmi = weight / (heightMeters * heightMeters);
        return Math.round(bmi * 100.0) / 100.0;
    }

    private String resolveBmiCategory(Double bmi) {
        if (bmi < 18.5) {
            return "UNDERWEIGHT";
        }
        if (bmi < 25) {
            return "NORMAL";
        }
        if (bmi < 30) {
            return "OVERWEIGHT";
        }
        return "OBESE";
    }

    private boolean resolvePersonalUse(Long trainerId, Boolean personalUse) {
        return trainerId == null || Boolean.TRUE.equals(personalUse);
    }
}
