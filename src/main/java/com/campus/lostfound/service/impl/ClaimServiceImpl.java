package com.campus.lostfound.service.impl;

import com.campus.lostfound.dto.ClaimForm;
import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.entity.ClaimStatus;
import com.campus.lostfound.entity.Item;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.exception.BizException;
import com.campus.lostfound.repository.ClaimRepository;
import com.campus.lostfound.repository.ItemRepository;
import com.campus.lostfound.service.ClaimService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 认领申请服务实现。
 */
@Service
public class ClaimServiceImpl implements ClaimService {

    private final ClaimRepository claimRepository;
    private final ItemRepository itemRepository;

    public ClaimServiceImpl(ClaimRepository claimRepository, ItemRepository itemRepository) {
        this.claimRepository = claimRepository;
        this.itemRepository = itemRepository;
    }

    @Override
    @Transactional
    public Claim apply(Long itemId, ClaimForm form, User applicant) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new BizException("该失物招领信息不存在或已被删除"));
        if (item.isOwnedBy(applicant.getId())) {
            throw new BizException("不能认领自己发布的信息");
        }
        if (item.getStatus() != ItemStatus.PUBLISHED) {
            throw new BizException("该信息当前状态为「" + item.getStatus().getLabel() + "」，暂不接受新的申请");
        }
        if (claimRepository.existsByItemIdAndApplicantId(itemId, applicant.getId())) {
            throw new BizException("你已经提交过认领申请，请等待发布者处理");
        }
        Claim claim = new Claim();
        claim.setItem(item);
        claim.setApplicant(applicant);
        claim.setMessage(form.getMessage().strip());
        claim.setStatus(ClaimStatus.PENDING);
        return claimRepository.save(claim);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Claim> listByItem(Long itemId) {
        return claimRepository.findByItemIdOrderByCreatedAtDesc(itemId);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Claim> listByApplicant(Long applicantId, int page, int size) {
        return claimRepository.findByApplicantIdOrderByCreatedAtDesc(applicantId,
                PageRequest.of(Math.max(page, 1) - 1, size));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Claim> listReceived(Long publisherId, int page, int size) {
        return claimRepository.findByItemPublisherIdOrderByCreatedAtDesc(publisherId,
                PageRequest.of(Math.max(page, 1) - 1, size));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasApplied(Long itemId, Long applicantId) {
        return applicantId != null && claimRepository.existsByItemIdAndApplicantId(itemId, applicantId);
    }

    @Override
    @Transactional
    public void handle(Long claimId, boolean approve, User operator) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new BizException("认领申请不存在"));
        Item item = claim.getItem();
        if (!item.isOwnedBy(operator.getId()) && !operator.isAdmin()) {
            throw new BizException("只有信息发布者才能处理认领申请");
        }
        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new BizException("该申请已处理过，无需重复操作");
        }
        claim.setStatus(approve ? ClaimStatus.APPROVED : ClaimStatus.REJECTED);
        claim.setHandledAt(LocalDateTime.now());
        claimRepository.save(claim);
        if (approve) {
            // 通过认领后，信息状态自动变为"已认领"
            item.setStatus(ItemStatus.CLAIMED);
            itemRepository.save(item);
        }
    }
}
