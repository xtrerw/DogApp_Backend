package com.tunkbook.dogapp.websocket;

import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

public class LocationWebSocketHandler extends TextWebSocketHandler {
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        //客户端连接成功后会自动执行{"type":"connected"}
        session.sendMessage(new TextMessage("{\"type\":\"connected\"}"));
    }
    //客户端发信息后执行
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        //message.getPayload()就是客户端发来的原始内容。
        System.out.println("收到消息: " + message.getPayload());
        //服务端给当前这个客户端回消息。
        session.sendMessage(new TextMessage(
                "{\"type\":\"echo\",\"payload\":" + message.getPayload() + "}"
        ));
    }
}
