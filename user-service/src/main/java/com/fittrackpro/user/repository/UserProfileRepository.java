package com.fittrackpro.user.repository;

import com.fittrackpro.user.entity.UserProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    java.util.List<UserProfile> findByAssignedTrainerId(Long assignedTrainerId);

    Page<UserProfile> findByAssignedTrainerId(Long assignedTrainerId, Pageable pageable);
}
