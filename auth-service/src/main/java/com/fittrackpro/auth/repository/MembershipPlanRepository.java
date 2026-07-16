package com.fittrackpro.auth.repository;

import com.fittrackpro.auth.entity.MembershipPlan;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {

    Optional<MembershipPlan> findByNameIgnoreCase(String name);

    List<MembershipPlan> findByActiveTrue();
}
