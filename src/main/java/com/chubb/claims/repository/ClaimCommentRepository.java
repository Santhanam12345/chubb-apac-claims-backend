package com.chubb.claims.repository;

import com.chubb.claims.domain.ClaimComment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClaimCommentRepository extends JpaRepository<ClaimComment, Long>
{
    List<ClaimComment> findByClaimIdOrderByCreatedAtAsc(Long claimId);
}
