package com.chubb.claims.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "claim_comments")
public class ClaimComment
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long claimId;
    @Column(nullable = false)
    private Long authorId;
    @Column(nullable = false, length = 2000)
    private String message;
    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected ClaimComment() {}
    public ClaimComment(Long claimId, Long authorId, String message)
    {
        this.claimId = claimId; this.authorId = authorId; this.message = message;
        this.createdAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public Long getClaimId() { return claimId; }
    public Long getAuthorId() { return authorId; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
