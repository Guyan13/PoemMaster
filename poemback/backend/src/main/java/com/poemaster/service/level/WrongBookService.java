package com.poemaster.service.level;

import com.poemaster.dto.common.PageResult;
import com.poemaster.dto.level.WrongBookResponse;

public interface WrongBookService {

    PageResult<WrongBookResponse> listWrongBooks(Long userId, int page, int size);

    /**
     * 将答错的题目加入错题本。
     */
    void addWrongBook(Long userId, Long questionId, String questionContent,
                      String correctAnswer, String userAnswer);

    void removeWrongBook(Long userId, Long wrongBookId);
}
