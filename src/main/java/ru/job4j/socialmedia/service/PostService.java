package ru.job4j.socialmedia.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.job4j.socialmedia.entity.PostEntity;
import ru.job4j.socialmedia.exception.PostNotFoundException;
import ru.job4j.socialmedia.repository.PostRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@Profile("local")
public class PostService {

    private final PostRepository postRepository;
    private final CurrentUserProvider currentUserProvider;

    public PostService(PostRepository postRepository,
                       CurrentUserProvider currentUserProvider) {
        this.postRepository = postRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional
    public PostEntity createPost(String title, String content) {
        var authorId = currentUserProvider.currentUserId();
        var now = Instant.now();
        var entity = new PostEntity(
                UUID.randomUUID(),
                authorId,
                title,
                content,
                PostEntity.Status.PUBLISHED,
                now,
                now
        );
        return postRepository.save(entity);
    }

    @Transactional
    public Optional<PostEntity> updatePost(UUID id, String title, String content) {
        return postRepository.findById(id)
                .filter(p -> p.getStatus() == PostEntity.Status.PUBLISHED)
                .map(p -> {
                    p.setTitle(title);
                    p.setContent(content);
                    p.setUpdatedAt(Instant.now());
                    return p;
                });
    }

    @Transactional
    public boolean deletePost(UUID id) {
        return postRepository.markAsDeleted(id, Instant.now()) > 0;
    }

    @Transactional(readOnly = true)
    public PostEntity findPublishedById(UUID postId) {
        return postRepository.findByIdAndStatus(postId, PostEntity.Status.PUBLISHED)
                .orElseThrow(() -> new PostNotFoundException("Публикация не найдена"));
    }
}