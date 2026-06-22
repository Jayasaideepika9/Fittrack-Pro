package com.fittrackpro.auth.repository;

import com.fittrackpro.auth.entity.AppUser;
import com.fittrackpro.auth.entity.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmail(String email);

    Optional<AppUser> findByTrainerCode(String trainerCode);

    List<AppUser> findByRole(Role role);

    List<AppUser> findByRoleAndGymCodeIgnoreCase(Role role, String gymCode);

    boolean existsByEmail(String email);
}
