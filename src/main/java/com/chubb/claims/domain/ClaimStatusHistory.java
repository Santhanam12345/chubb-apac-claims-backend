package com.chubb.claims.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "claim_status_history", indexes = @Index(name = "idx_history_claim", columnList = "claimId"))
public class ClaimStatusHistory
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long claimId;
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private ClaimStatus fromStatus;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ClaimStatus toStatus;
    @Column(nullable = false)
    private Long actorId;
    @Column(length = 1000)
    private String comment;
    @Column(nullable = false)
    private LocalDateTime changedAt;

    protected ClaimStatusHistory() {}
    public ClaimStatusHistory(Long claimId, ClaimStatus fromStatus, ClaimStatus toStatus, Long actorId, String comment)
    {
        this.claimId = claimId;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.actorId = actorId;
        this.comment = comment;
        this.changedAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public Long getClaimId() { return claimId; }
    public ClaimStatus getFromStatus() { return fromStatus; }
    public ClaimStatus getToStatus() { return toStatus; }
    public Long getActorId() { return actorId; }
    public String getComment() { return comment; }
    public LocalDateTime getChangedAt() { return changedAt; }
}
