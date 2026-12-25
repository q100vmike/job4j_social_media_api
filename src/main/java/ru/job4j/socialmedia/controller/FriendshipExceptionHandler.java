package ru.job4j.socialmedia.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.job4j.socialmedia.controller.dto.ApiErrorResponse;
import ru.job4j.socialmedia.controller.dto.ApiErrorResponse2;
import ru.job4j.socialmedia.controller.dto.Violation;
import ru.job4j.socialmedia.exception.FriendshipWrongStatusException;
import ru.job4j.socialmedia.exception.OfferFriendshipNotFoundException;
import ru.job4j.socialmedia.exception.PostNotFoundException;
import ru.job4j.socialmedia.exception.SelfFriendshipException;
import ru.job4j.socialmedia.controller.dto.ApiErrorCode;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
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
    public ResponseEntity<ApiErrorResponse> handleMalformedJson(HttpMessageNotReadableException e,
                                                                HttpServletRequest request) {
        var body = new ApiErrorResponse();
        body.setCode(ApiErrorCode.MALFORMED_JSON);
        body.setTitle("Bad Request");
        body.setStatus(400);
        body.setDetail("Malformed JSON or invalid field format");
        body.setInstance(request.getRequestURI());
        return ResponseEntity.status(400)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException e,
                                                             HttpServletRequest request) {
        var violations = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> {
                    var v = new Violation();
                    v.setField(fe.getField());
                    v.setMessage("Поле обязательно");
                    return v;
                })
                .toList();

        var body = new ApiErrorResponse();
        body.setCode(ApiErrorCode.VALIDATION_ERROR);
        body.setTitle("Bad Request");
        body.setStatus(400);
        body.setDetail("Ошибка валидации");
        body.setInstance(request.getRequestURI());
        body.setViolations(violations);
        return ResponseEntity.status(400)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(body);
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