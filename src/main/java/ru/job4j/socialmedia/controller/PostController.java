package ru.job4j.socialmedia.controller;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import ru.job4j.socialmedia.controller.api.PostsApi;
import ru.job4j.socialmedia.controller.dto.CreatePostRequest1;
import ru.job4j.socialmedia.controller.dto.PostResponse1;
import ru.job4j.socialmedia.controller.presenter.PostPresenter;
import ru.job4j.socialmedia.service.PostService;

import java.net.URI;
import java.util.UUID;

@RestController
@Profile("local")
public class PostController implements PostsApi {

    private final PostService postService;
    private final PostPresenter postPresenter;

    public PostController(PostService postService, PostPresenter postPresenter) {
        this.postService = postService;
        this.postPresenter = postPresenter;
    }

    @Override
    public ResponseEntity<PostResponse1> createPost(CreatePostRequest1 request) {
        var created = postService.createPost(
                request.getTitle(),
                request.getContent()
        );
        var response = postPresenter.toResponse1(created);
        var location = URI.create("/api/posts/" + created.getId());
        return ResponseEntity.created(location).body(response);
    }

    @Override
    public ResponseEntity<PostResponse1> getPost(UUID postId) {
        var post = postService.findPublishedById(postId);
        return ResponseEntity.ok(postPresenter.toResponse1(post));
    }
}