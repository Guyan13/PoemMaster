package com.poemaster.service.shop.impl;

import com.poemaster.entity.shop.UserPrivilege;
import com.poemaster.mapper.shop.UserPrivilegeMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserPrivilegeServiceImplTest {

    @Mock
    private UserPrivilegeMapper userPrivilegeMapper;

    @InjectMocks
    private UserPrivilegeServiceImpl userPrivilegeService;

    @Test
    void grantPrivilege_withDays_setsExpireAt() {
        when(userPrivilegeMapper.insert(any(UserPrivilege.class))).thenReturn(1);

        userPrivilegeService.grantPrivilege(1L, 1L, "permission", 7);

        verify(userPrivilegeMapper).insert(argThat(p ->
            p.getUserId().equals(1L)
            && p.getItemId().equals(1L)
            && "permission".equals(p.getPrivilegeType())
            && p.getExpireAt() != null
        ));
    }

    @Test
    void grantPrivilege_withoutDays_noExpireAt() {
        when(userPrivilegeMapper.insert(any(UserPrivilege.class))).thenReturn(1);

        userPrivilegeService.grantPrivilege(1L, 2L, "resource", null);

        verify(userPrivilegeMapper).insert(argThat(p -> p.getExpireAt() == null));
    }

    @Test
    void getValidPrivileges_returnsList() {
        UserPrivilege p = new UserPrivilege();
        p.setUserId(1L);
        when(userPrivilegeMapper.selectValidByUserId(eq(1L), any(LocalDateTime.class)))
                .thenReturn(List.of(p));

        var result = userPrivilegeService.getValidPrivileges(1L);
        assertEquals(1, result.size());
    }

    @Test
    void hasValidPrivilege_true() {
        UserPrivilege p = new UserPrivilege();
        when(userPrivilegeMapper.selectValidByUserIdAndItemId(eq(1L), eq(1L), any(LocalDateTime.class)))
                .thenReturn(List.of(p));

        assertTrue(userPrivilegeService.hasValidPrivilege(1L, 1L));
    }

    @Test
    void hasValidPrivilege_false() {
        when(userPrivilegeMapper.selectValidByUserIdAndItemId(eq(1L), eq(1L), any(LocalDateTime.class)))
                .thenReturn(List.of());

        assertFalse(userPrivilegeService.hasValidPrivilege(1L, 1L));
    }
}
