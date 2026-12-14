package com.campus.lostfound.service.impl;

import com.campus.lostfound.dto.NameCount;
import com.campus.lostfound.dto.StatsVO;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.ItemType;
import com.campus.lostfound.repository.ClaimRepository;
import com.campus.lostfound.repository.ItemRepository;
import com.campus.lostfound.repository.UserRepository;
import com.campus.lostfound.service.StatsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据统计服务实现。
 */
@Service
public class StatsServiceImpl implements StatsService {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final ClaimRepository claimRepository;

    public StatsServiceImpl(ItemRepository itemRepository,
                            UserRepository userRepository,
                            ClaimRepository claimRepository) {
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.claimRepository = claimRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public StatsVO overview() {
        StatsVO vo = new StatsVO();
        vo.setTotalItems(itemRepository.count());
        vo.setPublishedCount(itemRepository.countByStatus(ItemStatus.PUBLISHED));
        vo.setClaimedCount(itemRepository.countByStatus(ItemStatus.CLAIMED));
        vo.setClosedCount(itemRepository.countByStatus(ItemStatus.CLOSED));
        vo.setLostCount(itemRepository.countByItemType(ItemType.LOST));
        vo.setFoundCount(itemRepository.countByItemType(ItemType.FOUND));
        vo.setTodayCount(itemRepository.countByCreatedAtAfter(LocalDate.now().atStartOfDay()));
        vo.setUserCount(userRepository.count());
        vo.setPendingClaimCount(claimRepository.countByStatus(
                com.campus.lostfound.entity.ClaimStatus.PENDING));

        vo.setCategoryStats(toStats(itemRepository.countGroupByCategory(), "cat"));
        List<Object[]> typeRows = itemRepository.countGroupByType();
        List<NameCount> typeStats = new ArrayList<>();
        long typeMax = maxOf(typeRows);
        for (Object[] row : typeRows) {
            ItemType type = (ItemType) row[0];
            typeStats.add(NameCount.of(type.getLabel(), ((Number) row[1]).longValue(), typeMax, type.getCode()));
        }
        vo.setTypeStats(typeStats);

        List<Object[]> statusRows = itemRepository.countGroupByStatus();
        List<NameCount> statusStats = new ArrayList<>();
        long statusMax = maxOf(statusRows);
        for (Object[] row : statusRows) {
            ItemStatus status = (ItemStatus) row[0];
            statusStats.add(NameCount.of(status.getLabel(), ((Number) row[1]).longValue(), statusMax, status.getCode()));
        }
        vo.setStatusStats(statusStats);
        return vo;
    }

    private List<NameCount> toStats(List<Object[]> rows, String cssPrefix) {
        List<NameCount> list = new ArrayList<>();
        long max = maxOf(rows);
        for (Object[] row : rows) {
            String label = row[0] == null ? "未分类" : String.valueOf(row[0]);
            list.add(NameCount.of(label, ((Number) row[1]).longValue(), max, cssPrefix));
        }
        return list;
    }

    private long maxOf(List<Object[]> rows) {
        long max = 0;
        for (Object[] row : rows) {
            max = Math.max(max, ((Number) row[1]).longValue());
        }
        return max;
    }
}
