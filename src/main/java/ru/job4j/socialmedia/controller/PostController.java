package ru.job4j.socialmedia.controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.job4j.socialmedia.controller.dto.CreatePostRequest;
import ru.job4j.socialmedia.controller.dto.PostResponse;
import ru.job4j.socialmedia.controller.presenter.PostPresenter;
import ru.job4j.socialmedia.service.PostService;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final PostPresenter postPresenter;

    public PostController(PostService postService, PostPresenter postPresenter) {
        this.postService = postService;
        this.postPresenter = postPresenter;
    }

    @PostMapping
    public ResponseEntity<PostResponse> createPost(
            @RequestHeader("X-User-Id") UUID xUserId,
            @Valid @RequestBody CreatePostRequest request) {
        var created = postService.createPost(
                request.getTitle(),
                request.getContent().orElse(null),
                xUserId
        );
        var response = postPresenter.toResponse(created);
        var location = URI.create("/api/posts/" + created.id());
        return ResponseEntity
                .created(location)
                .body(response);
    }
}