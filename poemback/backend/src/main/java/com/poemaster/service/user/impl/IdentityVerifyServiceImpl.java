package com.poemaster.service.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.user.IdentityVerifyRequest;
import com.poemaster.dto.user.IdentityVerifyResponse;
import com.poemaster.entity.user.IdentityVerify;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.user.IdentityVerifyMapper;
import com.poemaster.service.user.IdentityVerifyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 实名认证服务实现。
 *
 * @author PoemasterTeam
 */
@Service
@RequiredArgsConstructor
public class IdentityVerifyServiceImpl implements IdentityVerifyService {

    private final IdentityVerifyMapper identityVerifyMapper;

    @Override
    @Transactional(rollbackFor = BusinessException.class)
    public void submitVerify(Long userId, IdentityVerifyRequest request) {
        IdentityVerify existing = identityVerifyMapper.selectOne(
                new LambdaQueryWrapper<IdentityVerify>()
                        .eq(IdentityVerify::getUserId, userId));

        if (existing != null && "success".equals(existing.getStatus())) {
            throw new BusinessException("实名认证已通过，无需重复提交");
        }

        IdentityVerify verify = new IdentityVerify();
        verify.setUserId(userId);
        verify.setRealName(request.getRealName().trim());
        verify.setIdCard(maskIdCard(request.getIdCard().trim()));
        verify.setPhone(request.getPhone().trim());
        verify.setStatus("pending");

        if (existing != null) {
            verify.setId(existing.getId());
            identityVerifyMapper.updateById(verify);
        } else {
            identityVerifyMapper.insert(verify);
        }
    }

    @Override
    public IdentityVerifyResponse getVerifyStatus(Long userId) {
        IdentityVerify verify = identityVerifyMapper.selectOne(
                new LambdaQueryWrapper<IdentityVerify>()
                        .eq(IdentityVerify::getUserId, userId));
        if (verify == null) {
            return null;
        }
        return convert(verify);
    }

    private IdentityVerifyResponse convert(IdentityVerify v) {
        IdentityVerifyResponse r = new IdentityVerifyResponse();
        r.setId(v.getId());
        r.setUserId(v.getUserId());
        r.setRealName(v.getRealName());
        r.setIdCard(v.getIdCard());
        r.setPhone(v.getPhone());
        r.setStatus(v.getStatus());
        r.setVerifiedAt(v.getVerifiedAt());
        r.setCreatedAt(v.getCreatedAt());
        r.setUpdatedAt(v.getUpdatedAt());
        return r;
    }

    /**
     * 对身份证号进行脱敏处理，保留前3位和后4位。
     *
     * @param idCard 原始身份证号
     * @return 脱敏后的身份证号
     */
    private String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() < 8) {
            return idCard;
        }
        return idCard.substring(0, 3) + "************" + idCard.substring(idCard.length() - 4);
    }
}
