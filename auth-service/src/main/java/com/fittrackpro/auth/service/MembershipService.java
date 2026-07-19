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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class MembershipService {

    private static final String ACTIVE = "ACTIVE";
    private static final String EXPIRED = "EXPIRED";
    private static final String PENDING = "PENDING";
    private static final int DEMO_MEMBERSHIP_AMOUNT = 1;
    private static final String DEMO_UPI_ID = "e.jayasaideepika@oksbi";
    private static final String DEMO_PAYEE_NAME = "Jayasai Deepika";

    private final MembershipPlanRepository membershipPlanRepository;
    private final PaymentRecordRepository paymentRecordRepository;
    private final UserMembershipRepository userMembershipRepository;
    private final AppUserRepository appUserRepository;

    public MembershipService(MembershipPlanRepository membershipPlanRepository,
                             PaymentRecordRepository paymentRecordRepository,
                             UserMembershipRepository userMembershipRepository,
                             AppUserRepository appUserRepository) {
        this.membershipPlanRepository = membershipPlanRepository;
        this.paymentRecordRepository = paymentRecordRepository;
        this.userMembershipRepository = userMembershipRepository;
        this.appUserRepository = appUserRepository;
    }

    @PostConstruct
    public void seedDefaultPlans() {
        seedPlan("Basic", 1);
        seedPlan("Standard", 3);
        seedPlan("Premium", 6);
        seedPlan("Elite", 12);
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
        String orderId = "upi_demo_" + UUID.randomUUID().toString().replace("-", "");
        String upiUri = buildUpiPaymentUri(orderId, plan);
        PaymentRecord payment = new PaymentRecord();
        payment.setUserId(user.getId());
        payment.setMembershipPlanId(plan.getId());
        payment.setAmount(DEMO_MEMBERSHIP_AMOUNT);
        payment.setOrderId(orderId);
        payment.setStatus(PENDING);
        paymentRecordRepository.save(payment);
        return new RazorpayOrderResponse(payment.getOrderId(), DEMO_MEMBERSHIP_AMOUNT, "INR", plan.getId(),
                DEMO_UPI_ID, DEMO_PAYEE_NAME, upiUri, "/assets/admin-upi-qr.jpeg");
    }

    public MembershipStatusResponse verifyPayment(PaymentVerificationRequest request) {
        PaymentRecord payment = paymentRecordRepository.findByOrderId(request.getOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Payment order not found"));
        if (!isValidUpiReference(request)) {
            payment.setStatus("FAILED");
            paymentRecordRepository.save(payment);
            throw new IllegalArgumentException("Enter the UPI transaction/reference id after paying Rs.1.");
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

    private void seedPlan(String name, int durationMonths) {
        var existing = membershipPlanRepository.findByNameIgnoreCase(name);
        if (existing.isPresent()) {
            MembershipPlan plan = existing.get();
            if (!isDemoMembershipAmount(plan.getAmount())) {
                plan.setAmount(DEMO_MEMBERSHIP_AMOUNT);
                membershipPlanRepository.save(plan);
            }
            return;
        }
        MembershipPlan plan = new MembershipPlan();
        plan.setName(name);
        plan.setAmount(DEMO_MEMBERSHIP_AMOUNT);
        plan.setDurationMonths(durationMonths);
        plan.setActive(true);
        membershipPlanRepository.save(plan);
    }

    private void applyPlanRequest(MembershipPlan plan, MembershipPlanRequest request) {
        plan.setName(request.getName());
        plan.setAmount(DEMO_MEMBERSHIP_AMOUNT);
        plan.setDurationMonths(request.getDurationMonths());
        plan.setActive(request.getActive() == null || Boolean.TRUE.equals(request.getActive()));
    }

    private MembershipPlanResponse toPlanResponse(MembershipPlan plan) {
        return new MembershipPlanResponse(plan.getId(), plan.getName(), DEMO_MEMBERSHIP_AMOUNT,
                plan.getDurationMonths(), plan.getActive(), benefitsFor(plan.getName()));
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

    private boolean isValidUpiReference(PaymentVerificationRequest request) {
        return request.getPaymentId() != null && !request.getPaymentId().isBlank()
                && request.getPaymentId().trim().length() >= 6;
    }

    private boolean isDemoMembershipAmount(Integer amount) {
        return amount != null && amount == DEMO_MEMBERSHIP_AMOUNT;
    }

    private String buildUpiPaymentUri(String orderId, MembershipPlan plan) {
        return "upi://pay?pa=" + DEMO_UPI_ID
                + "&pn=Jayasai%20Deepika"
                + "&am=" + DEMO_MEMBERSHIP_AMOUNT
                + "&cu=INR"
                + "&tn=FitTrack%20Pro%20" + plan.getName().replace(" ", "%20")
                + "%20Membership%20" + orderId;
    }

    private String benefitsFor(String planName) {
        String normalized = planName == null ? "" : planName.trim().toLowerCase();
        return switch (normalized) {
            case "standard" -> "Everything in Basic, 3-month trainer continuity, extended progress history, workout and diet plan reviews.";
            case "premium" -> "Everything in Standard, 6-month membership, priority trainer follow-up, richer progress comparison, diet adherence tracking.";
            case "elite" -> "Everything in Premium, 12-month membership, long-term transformation tracking, highest priority support, full trainer-led planning.";
            default -> "Gym access under selected trainer, member profile, BMI dashboard, workout log, diet log, notifications, and progress analytics.";
        };
    }
}
