package com.poemaster.service.learning.impl;


import com.poemaster.entity.learning.LearningPlan;
import com.poemaster.entity.learning.LearningRecord;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.learning.LearningPlanMapper;
import com.poemaster.mapper.learning.LearningRecordMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LearningServiceImplTest {

    @Mock
    private LearningPlanMapper learningPlanMapper;

    @Mock
    private LearningRecordMapper learningRecordMapper;

    @InjectMocks
    private LearningServiceImpl learningService;

    @Test
    void createPlan_success() {
        when(learningPlanMapper.insert(any(LearningPlan.class))).thenAnswer(inv -> {
            LearningPlan p = inv.getArgument(0);
            p.setId(1L);
            return 1;
        });

        var result = learningService.createPlan(1L, "每日背诗", "daily");

        assertNotNull(result);
        assertEquals("每日背诗", result.getTitle());
        assertEquals("daily", result.getFreq());
    }

    @Test
    void createPlan_emptyTitle_throws() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> learningService.createPlan(1L, "", "daily"));
        assertEquals("标题不能为空", ex.getMessage());
    }

    @Test
    void deletePlan_success() {
        LearningPlan plan = new LearningPlan();
        plan.setId(1L);
        plan.setUserId(1L);

        when(learningPlanMapper.selectById(1L)).thenReturn(plan);

        learningService.deletePlan(1L, 1L);

        verify(learningPlanMapper).deleteById(1L);
    }

    @Test
    void deletePlan_notOwner_throws() {
        LearningPlan plan = new LearningPlan();
        plan.setId(1L);
        plan.setUserId(2L);

        when(learningPlanMapper.selectById(1L)).thenReturn(plan);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> learningService.deletePlan(1L, 1L));
        assertEquals(404, ex.getCode());
    }

    @Test
    void listPlans_success() {
        LearningPlan plan1 = new LearningPlan();
        plan1.setId(1L);
        plan1.setUserId(1L);
        plan1.setTitle("每日背诗");
        plan1.setFreq("daily");
        plan1.setDone(2);
        plan1.setTotal(5);
        plan1.setEnabled(true);

        when(learningPlanMapper.selectList(any())).thenReturn(java.util.List.of(plan1));

        var result = learningService.listPlans(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("每日背诗", result.get(0).getTitle());
    }

    @Test
    void updatePlan_success() {
        LearningPlan plan = new LearningPlan();
        plan.setId(1L);
        plan.setUserId(1L);
        plan.setTitle("旧标题");
        plan.setFreq("daily");
        plan.setEnabled(true);

        when(learningPlanMapper.selectById(1L)).thenReturn(plan);

        learningService.updatePlan(1L, 1L, "新标题", "weekly", false);

        verify(learningPlanMapper).updateById(argThat(p ->
                p.getTitle().equals("新标题")
                        && p.getFreq().equals("weekly")
                        && Boolean.FALSE.equals(p.getEnabled())));
    }

    @Test
    void updatePlan_notFound_throws() {
        when(learningPlanMapper.selectById(1L)).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> learningService.updatePlan(1L, 1L, "新标题", null, null));
        assertEquals(404, ex.getCode());
    }

    @Test
    void listRecords_success() {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<LearningRecord> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(1, 10);
        page.setTotal(1);
        LearningRecord record = new LearningRecord();
        record.setId(1L);
        record.setModule("flower_command");
        record.setTitle("飞花令对战");
        page.setRecords(java.util.List.of(record));

        when(learningRecordMapper.selectPage(any(), any())).thenReturn(page);

        var result = learningService.listRecords(1L, 1, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotal());
    }

    @Test
    void getStats_success() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        LearningRecord r1 = new LearningRecord();
        r1.setId(1L);
        r1.setModule("flower_command");
        r1.setCreatedAt(now);

        LearningRecord r2 = new LearningRecord();
        r2.setId(2L);
        r2.setModule("guess_poem");
        r2.setCreatedAt(now.minusDays(1));

        when(learningRecordMapper.selectList(any())).thenReturn(java.util.List.of(r1, r2));

        var stats = learningService.getStats(1L);

        assertNotNull(stats);
        assertEquals(2, stats.getTotalRecords());
        assertEquals(2, stats.getTotalDays());
        assertEquals(2, stats.getCurrentStreak());
        assertEquals(2, stats.getModuleCounts().size());
    }

    @Test
    void getStats_empty_returnsZero() {
        when(learningRecordMapper.selectList(any())).thenReturn(java.util.List.of());

        var stats = learningService.getStats(1L);

        assertEquals(0, stats.getTotalRecords());
        assertEquals(0, stats.getTotalDays());
        assertEquals(0, stats.getCurrentStreak());
        assertTrue(stats.getModuleCounts().isEmpty());
    }
}
