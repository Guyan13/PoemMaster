package com.poemaster.service.user;

import com.poemaster.dto.user.IdentityVerifyRequest;
import com.poemaster.dto.user.IdentityVerifyResponse;

/**
 * 实名认证服务接口。
 *
 * @author PoemasterTeam
 */
public interface IdentityVerifyService {

    /**
     * 提交实名认证申请。
     *
     * @param userId  用户ID
     * @param request 认证请求
     */
    void submitVerify(Long userId, IdentityVerifyRequest request);

    /**
     * 查询当前用户的实名认证状态。
     *
     * @param userId 用户ID
     * @return 认证状态响应，未认证返回 null
     */
    IdentityVerifyResponse getVerifyStatus(Long userId);
}
