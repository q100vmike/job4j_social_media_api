package ru.job4j.socialmedia.controller.presenter;

import org.springframework.stereotype.Component;
import ru.job4j.socialmedia.controller.dto.PostResponse1;
import ru.job4j.socialmedia.entity.PostEntity;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
public class PostPresenter {

    public PostResponse1 toResponse1(PostEntity entity) {
        var dto = new PostResponse1();
        dto.setId(entity.getId());
        dto.setAuthorId(entity.getAuthorId());
        dto.setTitle(entity.getTitle());
        dto.setContent(entity.getContent());
        dto.setStatus(PostResponse1.StatusEnum.valueOf(entity.getStatus().name()));
        dto.setCreatedAt(toOffsetDateTime(entity.getCreatedAt()));
        dto.setUpdatedAt(toOffsetDateTime(entity.getUpdatedAt()));
        return dto;
    }

    private OffsetDateTime toOffsetDateTime(java.time.Instant instant) {
        return instant == null ? null : instant.atOffset(ZoneOffset.UTC);
    }
}