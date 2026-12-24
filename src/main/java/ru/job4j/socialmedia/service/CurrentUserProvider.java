package ru.job4j.socialmedia.service;

import java.util.UUID;

public interface CurrentUserProvider {
    UUID currentUserId();
}