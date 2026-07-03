package com.poemaster.service.user.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.poemaster.dto.user.IdentityVerifyRequest;
import com.poemaster.dto.user.IdentityVerifyResponse;
import com.poemaster.entity.user.IdentityVerify;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.user.IdentityVerifyMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

/**
 * IdentityVerifyServiceImpl 单元测试。
 *
 * @author PoemasterTeam
 */
@ExtendWith(MockitoExtension.class)
class IdentityVerifyServiceImplTest {

    @Mock
    private IdentityVerifyMapper identityVerifyMapper;

    @InjectMocks
    private IdentityVerifyServiceImpl identityVerifyService;

    @Test
    void submitVerify_shouldInsert_whenNotExists() {
        given(identityVerifyMapper.selectOne(any(LambdaQueryWrapper.class))).willReturn(null);
        given(identityVerifyMapper.insert(any(IdentityVerify.class))).willReturn(1);

        IdentityVerifyRequest request = new IdentityVerifyRequest();
        request.setRealName("张三");
        request.setIdCard("110101199001011234");
        request.setPhone("13800138000");

        identityVerifyService.submitVerify(1L, request);

        verify(identityVerifyMapper).insert(argThat(v ->
                v.getUserId().equals(1L)
                        && v.getRealName().equals("张三")
                        && v.getStatus().equals("pending")
                        && v.getIdCard().equals("110************1234")
        ));
    }

    @Test
    void submitVerify_shouldUpdate_whenExistsAndPending() {
        IdentityVerify existing = new IdentityVerify();
        existing.setId(10L);
        existing.setUserId(1L);
        existing.setStatus("pending");
        given(identityVerifyMapper.selectOne(any(LambdaQueryWrapper.class))).willReturn(existing);
        given(identityVerifyMapper.updateById(any(IdentityVerify.class))).willReturn(1);

        IdentityVerifyRequest request = new IdentityVerifyRequest();
        request.setRealName("李四");
        request.setIdCard("310101198505152222");
        request.setPhone("13900139000");

        identityVerifyService.submitVerify(1L, request);

        verify(identityVerifyMapper).updateById(argThat(v -> v.getId().equals(10L)));
    }

    @Test
    void submitVerify_shouldThrow_whenAlreadyVerified() {
        IdentityVerify existing = new IdentityVerify();
        existing.setId(10L);
        existing.setUserId(1L);
        existing.setStatus("success");
        given(identityVerifyMapper.selectOne(any(LambdaQueryWrapper.class))).willReturn(existing);

        IdentityVerifyRequest request = new IdentityVerifyRequest();
        request.setRealName("张三");
        request.setIdCard("110101199001011234");
        request.setPhone("13800138000");

        assertThatThrownBy(() -> identityVerifyService.submitVerify(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("已通过");
    }

    @Test
    void getVerifyStatus_shouldReturnNull_whenNotExists() {
        given(identityVerifyMapper.selectOne(any(LambdaQueryWrapper.class))).willReturn(null);

        IdentityVerifyResponse result = identityVerifyService.getVerifyStatus(1L);

        assertThat(result).isNull();
    }

    @Test
    void getVerifyStatus_shouldReturnResponse_whenExists() {
        IdentityVerify existing = new IdentityVerify();
        existing.setId(10L);
        existing.setUserId(1L);
        existing.setRealName("张三");
        existing.setStatus("pending");
        given(identityVerifyMapper.selectOne(any(LambdaQueryWrapper.class))).willReturn(existing);

        IdentityVerifyResponse result = identityVerifyService.getVerifyStatus(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getStatus()).isEqualTo("pending");
    }
}
