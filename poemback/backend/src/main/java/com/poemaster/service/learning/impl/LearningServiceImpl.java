package com.poemaster.service.learning.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.learning.LearningPlanResponse;
import com.poemaster.dto.learning.LearningRecordResponse;
import com.poemaster.dto.learning.LearningStatsResponse;
import com.poemaster.entity.learning.LearningPlan;
import com.poemaster.entity.learning.LearningRecord;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.learning.LearningPlanMapper;
import com.poemaster.mapper.learning.LearningRecordMapper;
import com.poemaster.service.learning.LearningService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LearningServiceImpl implements LearningService {

    private final LearningPlanMapper learningPlanMapper;
    private final LearningRecordMapper learningRecordMapper;

    @Override
    public List<LearningPlanResponse> listPlans(Long userId) {
        List<LearningPlan> list = learningPlanMapper.selectList(
                new LambdaQueryWrapper<LearningPlan>()
                        .eq(LearningPlan::getUserId, userId)
                        .orderByDesc(LearningPlan::getCreatedAt));
        return list.stream().map(this::convertPlan).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LearningPlanResponse createPlan(Long userId, String title, String freq) {
        if (title == null || title.isBlank()) {
            throw new BusinessException("标题不能为空");
        }
        LearningPlan plan = new LearningPlan();
        plan.setUserId(userId);
        plan.setTitle(title.trim());
        plan.setFreq(freq != null ? freq : "daily");
        plan.setDone(0);
        plan.setTotal(1);
        plan.setEnabled(true);
        learningPlanMapper.insert(plan);
        return convertPlan(plan);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePlan(Long userId, Long planId, String title, String freq, Boolean enabled) {
        LearningPlan plan = learningPlanMapper.selectById(planId);
        if (plan == null || !plan.getUserId().equals(userId)) {
            throw new BusinessException(404, "学习计划不存在");
        }
        if (title != null && !title.isBlank()) {
            plan.setTitle(title.trim());
        }
        if (freq != null) {
            plan.setFreq(freq);
        }
        if (enabled != null) {
            plan.setEnabled(enabled);
        }
        learningPlanMapper.updateById(plan);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePlan(Long userId, Long planId) {
        LearningPlan plan = learningPlanMapper.selectById(planId);
        if (plan == null || !plan.getUserId().equals(userId)) {
            throw new BusinessException(404, "学习计划不存在");
        }
        learningPlanMapper.deleteById(planId);
    }

    @Override
    public IPage<LearningRecordResponse> listRecords(Long userId, long page, long size) {
        Page<LearningRecord> pageParam = new Page<>(page, size);
        return learningRecordMapper.selectPage(pageParam,
                        new LambdaQueryWrapper<LearningRecord>()
                                .eq(LearningRecord::getUserId, userId)
                                .orderByDesc(LearningRecord::getCreatedAt))
                .convert(this::convertRecord);
    }

    private LearningPlanResponse convertPlan(LearningPlan plan) {
        LearningPlanResponse r = new LearningPlanResponse();
        r.setId(plan.getId());
        r.setTitle(plan.getTitle());
        r.setFreq(plan.getFreq());
        r.setRemindTime(plan.getRemindTime());
        r.setDone(plan.getDone());
        r.setTotal(plan.getTotal());
        r.setEnabled(plan.getEnabled());
        r.setCreatedAt(plan.getCreatedAt());
        return r;
    }

    @Override
    public LearningStatsResponse getStats(Long userId) {
        List<LearningRecord> records = learningRecordMapper.selectList(
                new LambdaQueryWrapper<LearningRecord>()
                        .eq(LearningRecord::getUserId, userId)
                        .orderByDesc(LearningRecord::getCreatedAt));

        LearningStatsResponse stats = new LearningStatsResponse();
        stats.setTotalRecords(records.size());

        long totalDays = records.stream()
                .map(r -> r.getCreatedAt().toLocalDate())
                .distinct()
                .count();
        stats.setTotalDays((int) totalDays);

        stats.setModuleCounts(records.stream()
                .collect(Collectors.groupingBy(LearningRecord::getModule, Collectors.summingInt(r -> 1))));

        stats.setCurrentStreak(calculateCurrentStreak(records));
        return stats;
    }

    private int calculateCurrentStreak(List<LearningRecord> records) {
        if (records.isEmpty()) {
            return 0;
        }
        java.time.LocalDate today = java.time.LocalDate.now();
        java.util.Set<java.time.LocalDate> dateSet = records.stream()
                .map(r -> r.getCreatedAt().toLocalDate())
                .collect(java.util.stream.Collectors.toSet());

        int streak = 0;
        java.time.LocalDate checkDate = today;
        while (dateSet.contains(checkDate)) {
            streak++;
            checkDate = checkDate.minusDays(1);
        }
        return streak;
    }

    private LearningRecordResponse convertRecord(LearningRecord record) {
        LearningRecordResponse r = new LearningRecordResponse();
        r.setId(record.getId());
        r.setModule(record.getModule());
        r.setTitle(record.getTitle());
        r.setDescription(record.getDescription());
        r.setIcon(record.getIcon());
        r.setCreatedAt(record.getCreatedAt());
        return r;
    }
}
