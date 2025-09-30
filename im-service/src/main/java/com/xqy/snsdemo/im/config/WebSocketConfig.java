package com.xqy.snsdemo.im.config;

import com.xqy.snsdemo.im.handler.IMWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    private final IMWebSocketHandler handler;

    public WebSocketConfig(IMWebSocketHandler h){ handler=h; }
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry){
        registry.addHandler(handler, "/ws").setAllowedOrigins("*");
    }
}
