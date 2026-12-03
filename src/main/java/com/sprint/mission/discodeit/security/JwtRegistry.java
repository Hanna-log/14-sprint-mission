package com.sprint.mission.discodeit.security;

public interface JwtRegistry {

    void registerJwtInformation(JwtInformation jwtInformation);

    boolean hasActiveJwtInformationByAccessToken(String accessToken);

    boolean hasActiveJwtInformationByRefreshToken(String refreshToken);

    void rotateJwtInformation(String refreshToken, JwtInformation newJwtInformation);
}
