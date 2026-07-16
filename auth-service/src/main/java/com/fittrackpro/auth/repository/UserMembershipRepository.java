package com.fittrackpro.auth.repository;

import com.fittrackpro.auth.entity.UserMembership;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserMembershipRepository extends JpaRepository<UserMembership, Long> {

    Optional<UserMembership> findTopByUserIdOrderByExpiryDateDesc(Long userId);
}
