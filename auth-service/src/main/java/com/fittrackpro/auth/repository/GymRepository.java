package com.fittrackpro.auth.repository;

import com.fittrackpro.auth.entity.Gym;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GymRepository extends JpaRepository<Gym, String> {
}
