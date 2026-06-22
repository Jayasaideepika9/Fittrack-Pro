package com.fittrackpro.notification.repository;

import com.fittrackpro.notification.entity.SupportQuery;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportQueryRepository extends JpaRepository<SupportQuery, Long> {

    List<SupportQuery> findAllByOrderByCreatedAtDesc();
}
