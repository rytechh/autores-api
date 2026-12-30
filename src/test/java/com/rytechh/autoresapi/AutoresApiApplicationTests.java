package com.rytechh.autoresapi;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;


class AutoresApiApplicationTests {

    @Test
    void contextLoads() {
        try (var context = SpringApplication.run(AutoresApiApplication.class, "--server.port=0")) {
            org.junit.jupiter.api.Assertions.assertTrue(context.isActive());
        }
    }

}
