package com.poemaster.service.admin;

import com.poemaster.dto.admin.AdminQuestionDTO;
import com.poemaster.dto.common.PageResult;

/**
 * 管理后台 — 题库管理服务。
 */
public interface AdminQuestionService {

    PageResult<AdminQuestionDTO> listQuestions(int page, int size, Integer level, String levelType, String questionType);

    void createQuestion(AdminQuestionDTO dto);

    void updateQuestion(Long id, AdminQuestionDTO dto);

    void deleteQuestion(Long id);

    AdminQuestionDTO getQuestionDetail(Long id);
}
