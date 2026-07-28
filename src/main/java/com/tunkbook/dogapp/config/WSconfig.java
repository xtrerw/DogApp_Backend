package com.tunkbook.dogapp.config;

import com.tunkbook.dogapp.websocket.LocationWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WSconfig implements WebSocketConfigurer {
    //注册握手方法
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        //注册握手
        registry.addHandler(new LocationWebSocketHandler(), "/ws/location")
                //允许所有来源连接 WebSocket。开发阶段方便，生产环境建议改成你的前端域名。
                .setAllowedOrigins("*");
    }
}
