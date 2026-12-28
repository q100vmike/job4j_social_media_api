package ru.job4j.socialmedia;

import org.springframework.boot.SpringApplication;

public class TestSocialMediaApplication {

    public static void main(String[] args) {
        SpringApplication.from(SocialMediaApiApplication::main)
                .with(TestcontainersConfig.class)
                .run(args);
    }
}