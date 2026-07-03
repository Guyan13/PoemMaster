package com.poemaster.service.level;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.level.*;
import com.poemaster.entity.level.LevelExam;

import java.util.List;
import java.util.Map;

public interface LevelService {

    ExamStartResponse startExam(Long userId, Integer level, String levelType);

    ExamResultResponse submitExam(Long userId, Long examId, ExamSubmitRequest request);

    LevelProfileResponse getProfile(Long userId);

    PageResult<LevelExam> getExamList(Long userId, int page, int size);

    List<ExamQuestionResponse> getExamQuestions(Long userId, Long examId);

    ExamResultResponse getExamResult(Long userId, Long examId);

    void cancelExam(Long userId, Long examId);

    List<Map<String, Object>> getModules();

    List<LevelTextbookResponse> getTextbooks(Long userId);

    Map<String, Object> getProgress(Long userId);
}
