package com.sprint.mission.discodeit.security;

import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

@Component
public class InMemoryJwtRegistry implements JwtRegistry {

    private final Map<UUID, Queue<JwtInformation>> origin = new ConcurrentHashMap<>();

    @Override
    public void registerJwtInformation(JwtInformation jwtInformation) {
        origin.computeIfAbsent(jwtInformation.userDto().id(), id -> new ConcurrentLinkedQueue<>())
            .add(jwtInformation);
    }

    @Override
    public boolean hasActiveJwtInformationByAccessToken(String accessToken) {
        return findAll().anyMatch(info -> info.accessToken().equals(accessToken));
    }

    @Override
    public boolean hasActiveJwtInformationByRefreshToken(String refreshToken) {
        return findAll().anyMatch(info -> info.refreshToken().equals(refreshToken));
    }

    @Override
    public void rotateJwtInformation(String refreshToken, JwtInformation newJwtInformation) {
        Queue<JwtInformation> queue = origin.get(newJwtInformation.userDto().id());
        if (queue != null && queue.removeIf(info -> info.refreshToken().equals(refreshToken))) {
            queue.add(newJwtInformation);
        }
    }

    private Stream<JwtInformation> findAll() {
        return origin.values().stream().flatMap(Queue::stream);
    }
}
