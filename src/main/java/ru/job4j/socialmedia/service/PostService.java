package ru.job4j.socialmedia.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.job4j.socialmedia.entity.PostEntity;
import ru.job4j.socialmedia.repository.PostRepository;
import ru.job4j.socialmedia.repository.PostRepository.CreatePostRequest;
import ru.job4j.socialmedia.repository.PostRepository.CreatePostResponse;
import ru.job4j.socialmedia.repository.PostRepository.UpdatePostRequest;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class PostService {

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Transactional
    public CreatePostResponse createPost(String title, String content, UUID authorId) {
        var now = Instant.now();
        var request = new CreatePostRequest(
                UUID.randomUUID(),
                authorId,
                title,
                content,
                PostEntity.Status.PUBLISHED,
                now,
                now
        );
        return postRepository.createPost(request);
    }

    @Transactional
    public Optional<CreatePostResponse> updatePost(UUID id, String title, String content) {
        var request = new UpdatePostRequest(id, title, content, Instant.now());
        return postRepository.updatePost(request);
    }

    @Transactional
    public boolean deletePost(UUID id) {
        return postRepository.markAsDeleted(id, Instant.now());
    }
}