package com.poemaster.service.admin;

import com.poemaster.dto.admin.AdminPostDTO;
import com.poemaster.dto.common.PageResult;

/**
 * 管理后台 — 内容审核服务。
 */
public interface AdminPostService {

    PageResult<AdminPostDTO> listPosts(int page, int size, String status);

    void reviewPost(Long postId, String action, String remark, Long reviewerId);
}
