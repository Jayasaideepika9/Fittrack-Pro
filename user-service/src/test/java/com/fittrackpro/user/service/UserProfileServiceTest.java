package com.fittrackpro.user.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.fittrackpro.user.dto.UserProfileCreateRequest;
import com.fittrackpro.user.dto.UserProfileRequest;
import com.fittrackpro.user.dto.UserProfileResponse;
import com.fittrackpro.user.entity.UserProfile;
import com.fittrackpro.user.repository.UserProfileRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserProfileServiceTest {

    @Mock
    private UserProfileRepository userProfileRepository;

    @Mock
    private NotificationDispatchService notificationDispatchService;

    @InjectMocks
    private UserProfileService userProfileService;

    @Test
    void createShouldPersistProfile() {
        UserProfileCreateRequest request = new UserProfileCreateRequest();
        request.setId(2L);
        request.setName("User One");
        request.setEmail("user@fittrackpro.com");
        request.setPersonalUse(true);

        when(userProfileRepository.existsById(2L)).thenReturn(false);
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserProfileResponse response = userProfileService.create(request);

        assertEquals(2L, response.getId());
        assertEquals("User One", response.getName());
    }

    @Test
    void updateShouldModifyExistingProfile() {
        UserProfile existing = new UserProfile();
        existing.setId(2L);
        existing.setName("Old");
        existing.setEmail("old@fittrackpro.com");

        UserProfileRequest request = new UserProfileRequest();
        request.setName("Updated");
        request.setEmail("user@fittrackpro.com");
        request.setAge(24);
        request.setHeight(171.0);
        request.setWeight(67.0);
        request.setFitnessGoal("Muscle Gain");
        request.setAssignedTrainerId(9L);
        request.setAssignedTrainerCode("FTP-TR-0009");
        request.setAssignedTrainerName("Coach Mira");
        request.setPersonalUse(false);

        when(userProfileRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(userProfileRepository.save(any(UserProfile.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserProfileResponse response = userProfileService.update(2L, request);

        assertEquals("Updated", response.getName());
        assertEquals(24, response.getAge());
        assertEquals("Muscle Gain", response.getFitnessGoal());
        assertEquals(22.91, response.getBmi());
        assertEquals(9L, response.getAssignedTrainerId());
    }

    @Test
    void getByTrainerIdShouldSupportPagination() {
        UserProfile profile = new UserProfile();
        profile.setId(2L);
        profile.setName("User One");
        profile.setEmail("user@fittrackpro.com");
        PageRequest pageable = PageRequest.of(0, 10);
        when(userProfileRepository.findByAssignedTrainerId(9L, pageable))
                .thenReturn(new PageImpl<>(java.util.List.of(profile), pageable, 1));

        assertEquals(1, userProfileService.getByTrainerId(9L, pageable).getTotalElements());
    }
}
