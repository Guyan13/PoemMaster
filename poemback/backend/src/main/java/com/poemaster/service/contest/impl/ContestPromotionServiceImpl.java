package com.poemaster.service.contest.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.entity.contest.ContestDuel;
import com.poemaster.entity.contest.ContestRegistration;
import com.poemaster.mapper.contest.ContestDuelMapper;
import com.poemaster.mapper.contest.ContestRegistrationMapper;
import com.poemaster.service.contest.ContestPromotionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 赛事晋级名单计算服务实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContestPromotionServiceImpl implements ContestPromotionService {

    private final ContestRegistrationMapper registrationMapper;
    private final ContestDuelMapper duelMapper;

    private static final int DEFAULT_PRELIMINARY_TOP_N = 32;
    private static final int DEFAULT_SEMIFINAL_TOP_N = 8;

    @Override
    public List<Long> promoteFromPreliminary(Long contestId, int topN) {
        if (topN <= 0) {
            topN = DEFAULT_PRELIMINARY_TOP_N;
        }

        List<ContestRegistration> list = registrationMapper.selectList(
                new LambdaQueryWrapper<ContestRegistration>()
                        .eq(ContestRegistration::getContestId, contestId)
                        .eq(ContestRegistration::getDeleted, 0)
                        .orderByDesc(ContestRegistration::getScore)
                        .last("LIMIT " + topN));

        List<Long> userIds = list.stream()
                .map(ContestRegistration::getUserId)
                .toList();

        log.info("海选晋级名单: contestId={}, topN={}, promoted={}",
                contestId, topN, userIds.size());
        return userIds;
    }

    @Override
    public List<Long> promoteFromSemifinal(Long contestId, int topN) {
        if (topN <= 0) {
            topN = DEFAULT_SEMIFINAL_TOP_N;
        }

        List<ContestDuel> duels = duelMapper.selectList(
                new LambdaQueryWrapper<ContestDuel>()
                        .eq(ContestDuel::getContestId, contestId)
                        .eq(ContestDuel::getDeleted, 0)
                        .isNotNull(ContestDuel::getWinnerId));

        Map<Long, Long> winCounts = duels.stream()
                .collect(Collectors.groupingBy(
                        ContestDuel::getWinnerId,
                        Collectors.counting()));

        List<Long> userIds = winCounts.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(topN)
                .map(Map.Entry::getKey)
                .toList();

        log.info("半决赛晋级名单: contestId={}, topN={}, promoted={}",
                contestId, topN, userIds.size());
        return userIds;
    }
}
