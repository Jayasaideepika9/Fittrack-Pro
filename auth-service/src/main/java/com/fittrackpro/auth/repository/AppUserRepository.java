package com.fittrackpro.auth.repository;

import com.fittrackpro.auth.entity.AppUser;
import com.fittrackpro.auth.entity.Role;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmail(String email);

    Optional<AppUser> findByTrainerCode(String trainerCode);

    List<AppUser> findByRole(Role role);

    List<AppUser> findByRoleAndGymCodeIgnoreCase(Role role, String gymCode);

    @Query("select user from AppUser user where user.role = :role and (user.trainerApproved = true or user.trainerApproved is null)")
    List<AppUser> findApprovedTrainers(@Param("role") Role role);

    @Query("select user from AppUser user where user.role = :role and lower(user.gymCode) = lower(:gymCode) "
            + "and (user.trainerApproved = true or user.trainerApproved is null)")
    List<AppUser> findApprovedTrainersByGymCode(@Param("role") Role role, @Param("gymCode") String gymCode);

    boolean existsByEmail(String email);
}
