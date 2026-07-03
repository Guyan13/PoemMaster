package com.poemaster.service.contest;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.contest.*;

public interface ContestPracticeService {

    PracticeStartResponse startPractice(Long userId, Long contestId);

    Boolean submitAnswer(Long userId, PracticeSubmitRequest request);

    PracticeResultResponse finishPractice(Long userId, Long practiceId);

    PracticeResultResponse getResult(Long userId, Long practiceId);

    PageResult<PracticeResultResponse> getHistory(Long userId, int page, int size);
}
