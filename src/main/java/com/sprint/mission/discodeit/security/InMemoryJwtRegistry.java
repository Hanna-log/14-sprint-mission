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

    private static final int MAX_ACTIVE_JWT_COUNT = 1;

    private final Map<UUID, Queue<JwtInformation>> origin = new ConcurrentHashMap<>();

    @Override
    public void registerJwtInformation(JwtInformation jwtInformation) {
        origin.compute(jwtInformation.userDto().id(), (userId, queue) -> {
            Queue<JwtInformation> activeQueue =
                queue == null ? new ConcurrentLinkedQueue<>() : queue;
            while (activeQueue.size() >= MAX_ACTIVE_JWT_COUNT) {
                activeQueue.poll();
            }
            activeQueue.add(jwtInformation);
            return activeQueue;
        });
    }

    @Override
    public void invalidateJwtInformationByUserId(UUID userId) {
        origin.remove(userId);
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
