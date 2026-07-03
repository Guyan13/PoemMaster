package com.poemaster.service.shop.impl;

import com.poemaster.entity.shop.UserPrivilege;
import com.poemaster.mapper.shop.UserPrivilegeMapper;
import com.poemaster.service.shop.UserPrivilegeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserPrivilegeServiceImpl implements UserPrivilegeService {

    private final UserPrivilegeMapper userPrivilegeMapper;

    @Override
    public void grantPrivilege(Long userId, Long itemId, String privilegeType, Integer validDays) {
        UserPrivilege privilege = new UserPrivilege();
        privilege.setUserId(userId);
        privilege.setItemId(itemId);
        privilege.setPrivilegeType(privilegeType);
        if (validDays != null && validDays > 0) {
            privilege.setExpireAt(LocalDateTime.now().plusDays(validDays));
        }
        userPrivilegeMapper.insert(privilege);
    }

    @Override
    public List<UserPrivilege> getValidPrivileges(Long userId) {
        return userPrivilegeMapper.selectValidByUserId(userId, LocalDateTime.now());
    }

    @Override
    public boolean hasValidPrivilege(Long userId, Long itemId) {
        List<UserPrivilege> list = userPrivilegeMapper.selectValidByUserIdAndItemId(userId, itemId, LocalDateTime.now());
        return !list.isEmpty();
    }
}
