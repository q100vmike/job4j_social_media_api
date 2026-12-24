package ru.job4j.socialmedia.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import ru.job4j.socialmedia.service.CurrentUserProvider;

import java.util.UUID;

@Component
@Profile("local")
public class LocalCurrentUserProvider implements CurrentUserProvider {

    private final UUID userId;

    public LocalCurrentUserProvider(@Value("${app.current-user-id}") UUID userId) {
        this.userId = userId;
    }

    @Override
    public UUID currentUserId() {
        return userId;
    }
}