package com.poemaster.service.point.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.point.PointTaskResponse;
import com.poemaster.entity.point.PointTask;
import com.poemaster.entity.point.PointTaskClaim;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.point.PointTaskClaimMapper;
import com.poemaster.mapper.point.PointTaskMapper;
import com.poemaster.service.point.PointService;
import com.poemaster.service.point.PointTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PointTaskServiceImpl implements PointTaskService {

    private final PointTaskMapper pointTaskMapper;
    private final PointTaskClaimMapper pointTaskClaimMapper;
    private final PointService pointService;

    @Override
    public List<PointTaskResponse> listTasks(Long userId) {
        List<PointTask> tasks = pointTaskMapper.selectList(
                new LambdaQueryWrapper<PointTask>()
                        .eq(PointTask::getDeleted, 0)
                        .orderByAsc(PointTask::getSortOrder));

        Set<Long> claimedTaskIds = pointTaskClaimMapper.selectList(
                        new LambdaQueryWrapper<PointTaskClaim>()
                                .eq(PointTaskClaim::getUserId, userId)
                                .eq(PointTaskClaim::getDeleted, 0))
                .stream()
                .map(PointTaskClaim::getTaskId)
                .collect(Collectors.toSet());

        return tasks.stream().map(t -> {
            PointTaskResponse r = new PointTaskResponse();
            r.setId(t.getId());
            r.setName(t.getName());
            r.setDescription(t.getDescription());
            r.setTaskType(t.getTaskType());
            r.setPoints(t.getPoints());
            r.setRequiredCount(t.getRequiredCount());
            r.setIcon(t.getIcon());
            r.setClaimed(claimedTaskIds.contains(t.getId()));
            return r;
        }).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void claimTask(Long userId, Long taskId) {
        PointTask task = pointTaskMapper.selectById(taskId);
        if (task == null || task.getDeleted() == 1) {
            throw new BusinessException("任务不存在");
        }

        Long existing = pointTaskClaimMapper.selectCount(
                new LambdaQueryWrapper<PointTaskClaim>()
                        .eq(PointTaskClaim::getUserId, userId)
                        .eq(PointTaskClaim::getTaskId, taskId)
                        .eq(PointTaskClaim::getDeleted, 0));
        if (existing > 0) {
            throw new BusinessException("任务已领取");
        }

        PointTaskClaim claim = new PointTaskClaim();
        claim.setUserId(userId);
        claim.setTaskId(taskId);
        claim.setStatus("claimed");
        claim.setClaimedAt(LocalDateTime.now());
        pointTaskClaimMapper.insert(claim);

        pointService.addPoints(userId, task.getPoints(), "task", taskId, "完成任务：" + task.getName());
    }
}
