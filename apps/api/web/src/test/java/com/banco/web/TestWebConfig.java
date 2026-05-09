package com.banco.web;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.websocket.servlet.WebSocketServletAutoConfiguration;

@SpringBootConfiguration
@EnableAutoConfiguration(exclude = WebSocketServletAutoConfiguration.class)
public class TestWebConfig {
}
