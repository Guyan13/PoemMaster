package com.poemaster.service.point;

import com.poemaster.dto.point.PointTaskResponse;

import java.util.List;

public interface PointTaskService {

    List<PointTaskResponse> listTasks(Long userId);

    void claimTask(Long userId, Long taskId);
}
