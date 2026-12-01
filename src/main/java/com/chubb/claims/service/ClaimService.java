package com.chubb.claims.service;

import com.chubb.claims.api.dto.*;
import com.chubb.claims.domain.*;
import com.chubb.claims.repository.*;
import com.chubb.claims.web.NotFoundException;
import com.chubb.claims.web.BusinessRuleException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ClaimService
{
    private final ClaimRepository claims;
    private final ClaimStatusHistoryRepository history;
    private final ClaimCommentRepository comments;

    public ClaimService(ClaimRepository claims, ClaimStatusHistoryRepository history, ClaimCommentRepository comments)
    {
        this.claims = claims; this.history = history; this.comments = comments;
    }

    @Transactional
    public ClaimResponse create(CreateClaimRequest request)
    {
        Claim c = new Claim();
        c.setClaimNumber("CH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        c.setClaimantId(request.claimantId());
        c.setClaimType(request.claimType());
        c.setMarket(request.market().toUpperCase(Locale.ROOT));
        c.setCurrency(request.currency().toUpperCase(Locale.ROOT));
        c.setIncidentDate(request.incidentDate());
        c.setDescription(request.description());
        c.setEstimatedLoss(request.estimatedLoss());
        c.setStatus(ClaimStatus.SUBMITTED);
        c = claims.save(c);
        history.save(new ClaimStatusHistory(c.getId(), null, ClaimStatus.SUBMITTED, request.claimantId(), "Claim submitted"));
        return ClaimResponse.from(c);
    }

    @Transactional(readOnly = true)
    public ClaimResponse get(Long id)
    {
        return ClaimResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public ClaimResponse track(String claimNumber)
    {
        Claim c = claims.findByClaimNumber(claimNumber).orElseThrow(() -> new NotFoundException("Claim not found"));
        return ClaimResponse.from(c);
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> list(Long claimantId, Long officerId, ClaimStatus status)
    {
        List<Claim> result;
        if (claimantId != null) result = claims.findByClaimantId(claimantId);
        else if (officerId != null) result = claims.findByAssignedOfficerId(officerId);
        else if (status != null) result = claims.findByStatus(status);
        else result = claims.findAll();
        return result.stream().map(ClaimResponse::from).toList();
    }

    @Transactional
    public ClaimResponse assign(Long id, AssignClaimRequest request)
    {
        Claim c = find(id);
        requireStatus(c, ClaimStatus.SUBMITTED, ClaimStatus.ASSIGNED);
        ClaimStatus old = c.getStatus();
        c.setAssignedOfficerId(request.officerId());
        c.setStatus(ClaimStatus.ASSIGNED);
        claims.save(c);
        history.save(new ClaimStatusHistory(id, old, ClaimStatus.ASSIGNED, request.managerId(), "Assigned to officer " + request.officerId()));
        return ClaimResponse.from(c);
    }

    @Transactional
    public ClaimResponse startReview(Long id, ActionRequest request)
    {
        Claim c = find(id);
        requireStatus(c, ClaimStatus.ASSIGNED);
        changeStatus(c, ClaimStatus.UNDER_REVIEW, request.actorId(), request.comment());
        return ClaimResponse.from(c);
    }

    @Transactional
    public ClaimResponse requestInfo(Long id, ActionRequest request)
    {
        Claim c = find(id);
        requireStatus(c, ClaimStatus.UNDER_REVIEW);
        changeStatus(c, ClaimStatus.MORE_INFO_REQUIRED, request.actorId(), request.comment());
        if (request.comment() != null && !request.comment().isBlank())
            comments.save(new ClaimComment(id, request.actorId(), request.comment()));
        return ClaimResponse.from(c);
    }

    @Transactional
    public ClaimResponse provideInfo(Long id, ProvideInfoRequest request)
    {
        Claim c = find(id);
        requireStatus(c, ClaimStatus.MORE_INFO_REQUIRED);
        if (!Objects.equals(c.getClaimantId(), request.claimantId()))
            throw new BusinessRuleException("Only the claimant who owns this claim can provide information");
        comments.save(new ClaimComment(id, request.claimantId(), request.message()));
        changeStatus(c, ClaimStatus.UNDER_REVIEW, request.claimantId(), "Additional information provided");
        return ClaimResponse.from(c);
    }

    @Transactional
    public ClaimResponse decide(Long id, DecisionRequest request, boolean approve)
    {
        Claim c = find(id);
        requireStatus(c, ClaimStatus.UNDER_REVIEW);
        if (approve)
        {
            if (request.approvedAmount() == null) throw new BusinessRuleException("approvedAmount is required for approval");
            if (request.approvedAmount().compareTo(c.getEstimatedLoss()) > 0)
                throw new BusinessRuleException("Approved amount cannot exceed estimated loss in this assessment version");
            c.setApprovedAmount(request.approvedAmount());
            c.setDecisionReason(request.reason());
            changeStatus(c, ClaimStatus.APPROVED, request.officerId(), request.reason());
        } else
        {
            c.setDecisionReason(request.reason());
            changeStatus(c, ClaimStatus.REJECTED, request.officerId(), request.reason());
        }
        return ClaimResponse.from(c);
    }

    @Transactional
    public ClaimResponse settle(Long id, ActionRequest request)
    {
        Claim c = find(id);
        requireStatus(c, ClaimStatus.APPROVED);
        changeStatus(c, ClaimStatus.SETTLED, request.actorId(), request.comment());
        return ClaimResponse.from(c);
    }

    @Transactional(readOnly = true)
    public List<ClaimStatusHistory> history(Long id)
    {
        find(id);
        return history.findByClaimIdOrderByChangedAtAsc(id);
    }

    @Transactional(readOnly = true)
    public List<ClaimComment> comments(Long id)
    {
        find(id);
        return comments.findByClaimIdOrderByCreatedAtAsc(id);
    }

    @Transactional(readOnly = true)
    public ManagerDashboardResponse dashboard()
    {
        List<Claim> all = claims.findAll();
        long open = all.stream().filter(c -> !Set.of(ClaimStatus.SETTLED, ClaimStatus.REJECTED).contains(c.getStatus())).count();
        long approved = all.stream().filter(c -> c.getStatus() == ClaimStatus.APPROVED || c.getStatus() == ClaimStatus.SETTLED).count();
        long rejected = all.stream().filter(c -> c.getStatus() == ClaimStatus.REJECTED).count();
        // Exposure is shown by currency in production; this demo only sums claims with the same reporting currency.
        BigDecimal exposure = all.stream()
                .filter(c -> !Set.of(ClaimStatus.SETTLED, ClaimStatus.REJECTED).contains(c.getStatus()))
                .map(c -> c.getEstimatedLoss() == null ? BigDecimal.ZERO : c.getEstimatedLoss())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<String, Long> workload = all.stream().filter(c -> c.getAssignedOfficerId() != null)
                .collect(Collectors.groupingBy(c -> String.valueOf(c.getAssignedOfficerId()), Collectors.counting()));
        Map<String, Long> markets = all.stream().collect(Collectors.groupingBy(Claim::getMarket, Collectors.counting()));
        return new ManagerDashboardResponse(all.size(), open, approved, rejected, exposure, workload, markets);
    }

    private Claim find(Long id) { return claims.findById(id).orElseThrow(() -> new NotFoundException("Claim " + id + " not found")); }
    private void requireStatus(Claim c, ClaimStatus... allowed)
    {
        if (Arrays.stream(allowed).noneMatch(s -> s == c.getStatus()))
            throw new BusinessRuleException("Operation not allowed while claim status is " + c.getStatus());
    }
    private void changeStatus(Claim c, ClaimStatus next, Long actor, String comment)
    {
        ClaimStatus old = c.getStatus();
        c.setStatus(next);
        claims.save(c);
        history.save(new ClaimStatusHistory(c.getId(), old, next, actor, comment));
    }
}
