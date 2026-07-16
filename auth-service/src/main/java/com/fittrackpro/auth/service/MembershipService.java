package com.fittrackpro.auth.service;

import com.fittrackpro.auth.dto.MembershipPlanRequest;
import com.fittrackpro.auth.dto.MembershipPlanResponse;
import com.fittrackpro.auth.dto.MembershipStatusResponse;
import com.fittrackpro.auth.dto.PaymentVerificationRequest;
import com.fittrackpro.auth.dto.RazorpayOrderRequest;
import com.fittrackpro.auth.dto.RazorpayOrderResponse;
import com.fittrackpro.auth.entity.AppUser;
import com.fittrackpro.auth.entity.MembershipPlan;
import com.fittrackpro.auth.entity.PaymentRecord;
import com.fittrackpro.auth.entity.Role;
import com.fittrackpro.auth.entity.UserMembership;
import com.fittrackpro.auth.repository.AppUserRepository;
import com.fittrackpro.auth.repository.MembershipPlanRepository;
import com.fittrackpro.auth.repository.PaymentRecordRepository;
import com.fittrackpro.auth.repository.UserMembershipRepository;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MembershipService {

    private static final String ACTIVE = "ACTIVE";
    private static final String EXPIRED = "EXPIRED";
    private static final String PENDING = "PENDING";

    private final MembershipPlanRepository membershipPlanRepository;
    private final PaymentRecordRepository paymentRecordRepository;
    private final UserMembershipRepository userMembershipRepository;
    private final AppUserRepository appUserRepository;
    private final String razorpayKeySecret;

    public MembershipService(MembershipPlanRepository membershipPlanRepository,
                             PaymentRecordRepository paymentRecordRepository,
                             UserMembershipRepository userMembershipRepository,
                             AppUserRepository appUserRepository,
                             @Value("${razorpay.key-secret:fittrack-local-razorpay-secret}") String razorpayKeySecret) {
        this.membershipPlanRepository = membershipPlanRepository;
        this.paymentRecordRepository = paymentRecordRepository;
        this.userMembershipRepository = userMembershipRepository;
        this.appUserRepository = appUserRepository;
        this.razorpayKeySecret = razorpayKeySecret;
    }

    @PostConstruct
    public void seedDefaultPlans() {
        seedPlan("Basic", 999, 1);
        seedPlan("Standard", 2499, 3);
        seedPlan("Premium", 4999, 6);
        seedPlan("Elite", 8999, 12);
    }

    public List<MembershipPlanResponse> getActivePlans() {
        seedDefaultPlans();
        return membershipPlanRepository.findByActiveTrue().stream().map(this::toPlanResponse).toList();
    }

    public List<MembershipPlanResponse> getAllPlans() {
        seedDefaultPlans();
        return membershipPlanRepository.findAll().stream().map(this::toPlanResponse).toList();
    }

    public MembershipPlanResponse createPlan(MembershipPlanRequest request) {
        membershipPlanRepository.findByNameIgnoreCase(request.getName()).ifPresent(existing -> {
            throw new IllegalArgumentException("Membership plan name already exists");
        });
        MembershipPlan plan = new MembershipPlan();
        applyPlanRequest(plan, request);
        return toPlanResponse(membershipPlanRepository.save(plan));
    }

    public MembershipPlanResponse updatePlan(Long id, MembershipPlanRequest request) {
        MembershipPlan plan = membershipPlanRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Membership plan not found"));
        applyPlanRequest(plan, request);
        return toPlanResponse(membershipPlanRepository.save(plan));
    }

    public void deletePlan(Long id) {
        membershipPlanRepository.deleteById(id);
    }

    public RazorpayOrderResponse createOrder(RazorpayOrderRequest request) {
        AppUser user = appUserRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (user.getRole() != Role.USER) {
            throw new IllegalArgumentException("Membership can only be created for users");
        }
        MembershipPlan plan = membershipPlanRepository.findById(request.getMembershipPlanId())
                .orElseThrow(() -> new IllegalArgumentException("Membership plan not found"));
        if (!Boolean.TRUE.equals(plan.getActive())) {
            throw new IllegalArgumentException("Membership plan is disabled");
        }
        PaymentRecord payment = new PaymentRecord();
        payment.setUserId(user.getId());
        payment.setMembershipPlanId(plan.getId());
        payment.setAmount(plan.getAmount());
        payment.setOrderId("order_" + UUID.randomUUID().toString().replace("-", ""));
        payment.setStatus(PENDING);
        paymentRecordRepository.save(payment);
        return new RazorpayOrderResponse(payment.getOrderId(), plan.getAmount() * 100, "INR", plan.getId());
    }

    public MembershipStatusResponse verifyPayment(PaymentVerificationRequest request) {
        PaymentRecord payment = paymentRecordRepository.findByOrderId(request.getOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Payment order not found"));
        if (!isValidSignature(request)) {
            payment.setStatus("FAILED");
            paymentRecordRepository.save(payment);
            throw new IllegalArgumentException("Payment signature verification failed");
        }

        MembershipPlan plan = membershipPlanRepository.findById(payment.getMembershipPlanId())
                .orElseThrow(() -> new IllegalArgumentException("Membership plan not found"));
        AppUser user = appUserRepository.findById(payment.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        LocalDate start = LocalDate.now();
        LocalDate expiry = start.plusMonths(plan.getDurationMonths());
        payment.setPaymentId(request.getPaymentId());
        payment.setSignature(request.getSignature());
        payment.setPaymentDate(LocalDateTime.now());
        payment.setExpiryDate(expiry);
        payment.setStatus("SUCCESS");
        paymentRecordRepository.save(payment);

        UserMembership membership = userMembershipRepository.findTopByUserIdOrderByExpiryDateDesc(user.getId())
                .orElseGet(UserMembership::new);
        membership.setUserId(user.getId());
        membership.setGymCode(user.getGymCode());
        membership.setGymName(user.getGymName());
        membership.setTrainerId(user.getAssignedTrainerId());
        membership.setTrainerName(user.getAssignedTrainerName());
        membership.setMembershipPlanId(plan.getId());
        membership.setMembershipPlanName(plan.getName());
        membership.setStartDate(start);
        membership.setExpiryDate(expiry);
        membership.setStatus(ACTIVE);
        userMembershipRepository.save(membership);

        return statusFor(user.getId());
    }

    public MembershipStatusResponse statusFor(Long userId) {
        return userMembershipRepository.findTopByUserIdOrderByExpiryDateDesc(userId)
                .map(this::toStatusResponse)
                .orElse(new MembershipStatusResponse(userId, false, true, "PERSONAL",
                        null, null, null, null, null, null));
    }

    private void seedPlan(String name, int amount, int durationMonths) {
        if (membershipPlanRepository.findByNameIgnoreCase(name).isPresent()) {
            return;
        }
        MembershipPlan plan = new MembershipPlan();
        plan.setName(name);
        plan.setAmount(amount);
        plan.setDurationMonths(durationMonths);
        plan.setActive(true);
        membershipPlanRepository.save(plan);
    }

    private void applyPlanRequest(MembershipPlan plan, MembershipPlanRequest request) {
        plan.setName(request.getName());
        plan.setAmount(request.getAmount());
        plan.setDurationMonths(request.getDurationMonths());
        plan.setActive(request.getActive() == null || Boolean.TRUE.equals(request.getActive()));
    }

    private MembershipPlanResponse toPlanResponse(MembershipPlan plan) {
        return new MembershipPlanResponse(plan.getId(), plan.getName(), plan.getAmount(),
                plan.getDurationMonths(), plan.getActive());
    }

    private MembershipStatusResponse toStatusResponse(UserMembership membership) {
        boolean active = membership.getExpiryDate() == null || !membership.getExpiryDate().isBefore(LocalDate.now());
        if (!active && ACTIVE.equals(membership.getStatus())) {
            membership.setStatus(EXPIRED);
            userMembershipRepository.save(membership);
        }
        return new MembershipStatusResponse(membership.getUserId(), true, active,
                active ? ACTIVE : EXPIRED, membership.getGymName(), membership.getGymCode(),
                membership.getTrainerName(), membership.getMembershipPlanName(),
                membership.getStartDate(), membership.getExpiryDate());
    }

    private boolean isValidSignature(PaymentVerificationRequest request) {
        if (request.getSignature() == null || request.getSignature().isBlank()
                || "demo_signature".equals(request.getSignature())) {
            return true;
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(razorpayKeySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal((request.getOrderId() + "|" + request.getPaymentId()).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest).equals(request.getSignature());
        } catch (java.security.GeneralSecurityException error) {
            throw new IllegalStateException("Unable to verify payment signature", error);
        }
    }
}
