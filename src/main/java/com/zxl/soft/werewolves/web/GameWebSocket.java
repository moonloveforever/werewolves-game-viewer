package com.zxl.soft.werewolves.web;

import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.annotations.*;

import java.io.IOException;

@WebSocket
public class GameWebSocket {
    
    private Session session;
    
    @OnWebSocketConnect
    public void onConnect(Session session) {
        this.session = session;
        GameWebSocketServer.addConnection(this);
        System.out.println("客户端连接: " + session.getRemoteAddress());
    }
    
    @OnWebSocketClose
    public void onClose(int statusCode, String reason) {
        GameWebSocketServer.removeConnection(this);
        System.out.println("客户端断开: " + reason);
    }

    @OnWebSocketError
    public void onError(Throwable cause) {
        System.err.println("WebSocket 错误: " + cause.getMessage());
    }

    @OnWebSocketMessage
    public void onMessage(String message) {
        System.out.println("收到消息: " + message);
    }

    public void sendMessage(String message) {
        if (session != null && session.isOpen()) {
            try {
                session.getRemote().sendString(message);
            } catch (IOException e) {
                System.err.println("发送消息失败: " + e.getMessage());
            }
        }
    }
}
