package com.fittrackpro.auth.service;

import com.fittrackpro.auth.dto.UserProfileCreateRequest;
import com.fittrackpro.auth.entity.AppUser;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class UserProfileProvisioningService {

    private final WebClient.Builder webClientBuilder;

    public UserProfileProvisioningService(WebClient.Builder webClientBuilder) {
        this.webClientBuilder = webClientBuilder;
    }

    public void provisionProfile(AppUser user, AppUser assignedTrainer, boolean personalUse) {
        provisionProfile(user, assignedTrainer, new RegisterRequestSource(null, null, null, null), personalUse);
    }

    public void provisionProfile(AppUser user, AppUser assignedTrainer, RegisterRequestSource source, boolean personalUse) {
        webClientBuilder.build()
                .post()
                .uri("lb://USER-SERVICE/users")
                .bodyValue(new UserProfileCreateRequest(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        assignedTrainer != null ? assignedTrainer.getId() : null,
                        assignedTrainer != null ? assignedTrainer.getTrainerCode() : null,
                        assignedTrainer != null ? assignedTrainer.getName() : null,
                        personalUse,
                        source.age(),
                        source.height(),
                        source.weight(),
                        source.fitnessGoal(),
                        assignedTrainer != null ? assignedTrainer.getGymName() : user.getGymName(),
                        assignedTrainer != null ? assignedTrainer.getGymCode() : user.getGymCode()
                ))
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    public record RegisterRequestSource(Integer age, Double height, Double weight, String fitnessGoal) {
    }
}
