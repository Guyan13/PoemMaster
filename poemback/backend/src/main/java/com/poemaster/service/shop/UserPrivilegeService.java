package com.poemaster.service.shop;

import com.poemaster.entity.shop.UserPrivilege;
import java.util.List;

public interface UserPrivilegeService {

    void grantPrivilege(Long userId, Long itemId, String privilegeType, Integer validDays);

    List<UserPrivilege> getValidPrivileges(Long userId);

    boolean hasValidPrivilege(Long userId, Long itemId);
}
