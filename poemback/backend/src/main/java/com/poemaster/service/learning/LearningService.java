package com.poemaster.service.learning;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poemaster.dto.learning.LearningPlanResponse;
import com.poemaster.dto.learning.LearningRecordResponse;
import com.poemaster.dto.learning.LearningStatsResponse;

import java.util.List;

public interface LearningService {

    List<LearningPlanResponse> listPlans(Long userId);

    LearningPlanResponse createPlan(Long userId, String title, String freq);

    void updatePlan(Long userId, Long planId, String title, String freq, Boolean enabled);

    void deletePlan(Long userId, Long planId);

    IPage<LearningRecordResponse> listRecords(Long userId, long page, long size);

    LearningStatsResponse getStats(Long userId);
}
