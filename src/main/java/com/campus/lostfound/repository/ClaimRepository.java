package com.campus.lostfound.repository;

import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.entity.ClaimStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 认领申请数据访问层。
 */
public interface ClaimRepository extends JpaRepository<Claim, Long> {

    List<Claim> findByItemIdOrderByCreatedAtDesc(Long itemId);

    Page<Claim> findByApplicantIdOrderByCreatedAtDesc(Long applicantId, Pageable pageable);

    /** 我发布的信息收到的认领申请 */
    Page<Claim> findByItemPublisherIdOrderByCreatedAtDesc(Long publisherId, Pageable pageable);

    long countByItemPublisherIdAndStatus(Long publisherId, ClaimStatus status);

    boolean existsByItemIdAndApplicantId(Long itemId, Long applicantId);

    long countByStatus(ClaimStatus status);

    long countByItemIdAndStatus(Long itemId, ClaimStatus status);

    void deleteByItemId(Long itemId);
}
