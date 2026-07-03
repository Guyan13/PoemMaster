package com.poemaster.service.admin;

import com.poemaster.dto.admin.AdminBannerDTO;
import com.poemaster.dto.common.PageResult;

public interface AdminBannerService {

    PageResult<AdminBannerDTO> listBanners(int page, int size, String position);

    AdminBannerDTO getBannerDetail(Long id);

    void createBanner(AdminBannerDTO dto);

    void updateBanner(Long id, AdminBannerDTO dto);

    void deleteBanner(Long id);
}
