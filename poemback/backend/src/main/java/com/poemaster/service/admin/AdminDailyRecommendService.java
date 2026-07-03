package com.poemaster.service.admin;

import com.poemaster.dto.admin.AdminDailyRecommendDTO;
import com.poemaster.dto.common.PageResult;

public interface AdminDailyRecommendService {

    PageResult<AdminDailyRecommendDTO> listRecommends(int page, int size, String recommendType);

    AdminDailyRecommendDTO getRecommendDetail(Long id);

    void createRecommend(AdminDailyRecommendDTO dto);

    void updateRecommend(Long id, AdminDailyRecommendDTO dto);

    void deleteRecommend(Long id);
}
