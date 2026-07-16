package com.fittrackpro.auth.repository;

import com.fittrackpro.auth.entity.PaymentRecord;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {

    Optional<PaymentRecord> findByOrderId(String orderId);

    List<PaymentRecord> findByPaymentDateAfter(LocalDateTime paymentDate);
}
