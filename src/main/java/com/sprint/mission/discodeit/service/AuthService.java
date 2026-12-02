package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.auth.JwtDto;
import com.sprint.mission.discodeit.dto.auth.UserRoleUpdateRequest;
import com.sprint.mission.discodeit.dto.user.UserDto;

public interface AuthService {
    UserDto updateRole(UserRoleUpdateRequest request);

    JwtDto refresh(String refreshToken);
}
