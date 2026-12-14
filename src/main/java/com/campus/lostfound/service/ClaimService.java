package com.campus.lostfound.service;

import com.campus.lostfound.dto.ClaimForm;
import com.campus.lostfound.entity.Claim;
import com.campus.lostfound.entity.User;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 认领申请服务接口。
 */
public interface ClaimService {

    /** 提交认领申请 */
    Claim apply(Long itemId, ClaimForm form, User applicant);

    /** 某条信息下的全部申请（详情页给发布者看） */
    List<Claim> listByItem(Long itemId);

    /** 我提交过的申请 */
    Page<Claim> listByApplicant(Long applicantId, int page, int size);

    /** 我发布的信息收到的申请 */
    Page<Claim> listReceived(Long publisherId, int page, int size);

    /** 是否已经提交过申请 */
    boolean hasApplied(Long itemId, Long applicantId);

    /** 发布者处理申请：通过 / 拒绝 */
    void handle(Long claimId, boolean approve, User operator);
}
