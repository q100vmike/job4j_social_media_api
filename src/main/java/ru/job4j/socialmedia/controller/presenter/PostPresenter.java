package ru.job4j.socialmedia.controller.presenter;

import org.springframework.stereotype.Component;
import ru.job4j.socialmedia.controller.dto.PostResponse;
import ru.job4j.socialmedia.entity.PostEntity;
import ru.job4j.socialmedia.repository.PostRepository.CreatePostResponse;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
public class PostPresenter {

    public PostResponse toResponse(CreatePostResponse created) {
        return new PostResponse(
                created.id(),
                created.authorId(),
                created.title(),
                created.content(),
                toStatusEnum(created.status()),
                toOffsetDateTime(created.createdAt()),
                toOffsetDateTime(created.updatedAt())
        );
    }

    private PostResponse.StatusEnum toStatusEnum(PostEntity.Status status) {
        return status == null ? null : PostResponse.StatusEnum.valueOf(status.name());
    }

    private OffsetDateTime toOffsetDateTime(Instant instant) {
        return instant == null ? null : instant.atOffset(ZoneOffset.UTC);
    }
}