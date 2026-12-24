package ru.job4j.socialmedia.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.job4j.socialmedia.controller.dto.ApiErrorResponse2;
import ru.job4j.socialmedia.exception.FriendshipWrongStatusException;
import ru.job4j.socialmedia.exception.OfferFriendshipNotFoundException;
import ru.job4j.socialmedia.exception.PostNotFoundException;
import ru.job4j.socialmedia.exception.SelfFriendshipException;
import ru.job4j.socialmedia.controller.dto.ApiErrorCode;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestControllerAdvice(assignableTypes = FriendshipController.class)
public class FriendshipExceptionHandler {

    @ExceptionHandler(SelfFriendshipException.class)
    public ProblemDetail handleSelfFriendship(SelfFriendshipException e) {
        var problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);   // 409 (не 400!)
        problem.setTitle("Friendship wrong status");
        problem.setDetail(e.getMessage());
        problem.setInstance(URI.create("/api/offer-friendships/create"));
        problem.setProperty("code", ApiErrorCode.SELF_FRIEND_REQUEST.name());
        return problem;
    }

    @ExceptionHandler(OfferFriendshipNotFoundException.class)
    public ProblemDetail handleOfferNotFound(OfferFriendshipNotFoundException e) {
        var problem = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        problem.setTitle("No Friendship Exist");
        problem.setDetail(e.getMessage());
        problem.setInstance(URI.create("/api/offer-friendships/accept"));
        return problem;
    }

    @ExceptionHandler(FriendshipWrongStatusException.class)
    public ProblemDetail handleWrongStatus(FriendshipWrongStatusException e) {
        var problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);   // 409
        problem.setTitle("Friendship wrong status");
        problem.setDetail(e.getMessage());
        problem.setInstance(URI.create("/api/offer-friendships/create"));
        problem.setProperty("code", ApiErrorCode.FRIEND_REQUEST_REJECTED.name());
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleMalformedJson(HttpMessageNotReadableException e) {
        var problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);   // 400
        problem.setTitle("Bad Request");
        problem.setDetail("Malformed JSON or invalid field format");
        problem.setInstance(URI.create("/api/offer-friendships/create"));
        problem.setProperty("code", ApiErrorCode.MALFORMED_JSON.name());
        return problem;
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException e) {
        var problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);   // 400
        problem.setTitle("Bad Request");
        problem.setDetail("Ошибка валидации");
        problem.setInstance(URI.create("/api/offer-friendships/create"));
        problem.setProperty("code", ApiErrorCode.VALIDATION_ERROR.name());

        List<Map<String, String>> violations = new ArrayList<>();
        for (var fieldError : e.getBindingResult().getFieldErrors()) {
            violations.add(Map.of(
                    "field", fieldError.getField(),
                    "message", "Поле обязательно"
            ));
        }
        problem.setProperty("violations", violations);
        return problem;
    }

    @ExceptionHandler(PostNotFoundException.class)
    public ResponseEntity<ApiErrorResponse2> handle(PostNotFoundException e) {
        var body = new ApiErrorResponse2();
        body.setCode(ApiErrorCode.POST_NOT_FOUND);
        body.setTitle("Not Found");
        body.setStatus(404);
        body.setDetail(e.getMessage());
        return ResponseEntity.status(404).body(body);
    }
}