package com.zxl.soft.werewolves.web;

import com.google.gson.Gson;
import com.zxl.soft.werewolves.utils.GameConfig;
import com.zxl.soft.werewolves.utils.GameMonitor;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.DefaultServlet;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.websocket.server.config.JettyWebSocketServletContainerInitializer;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GameWebSocketServer {
    
    private static final GameConfig config = GameConfig.getInstance();
    private static Server server;
    private static final CopyOnWriteArraySet<GameWebSocket> connections = new CopyOnWriteArraySet<>();
    private static final Gson gson = new Gson();
    private static final GameMonitor monitor = GameMonitor.getInstance();
    private static final List<Map<String, Object>> messageQueue = new ArrayList<>();
    private static final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    
    public static void start() throws Exception {
        int port = config.getServerPort();
        server = new Server(port);
        
        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
        context.setContextPath("/");
        server.setHandler(context);
        
        JettyWebSocketServletContainerInitializer.configure(context, (servletContext, wsContainer) -> {
            wsContainer.addMapping("/ws", GameWebSocket.class);
        });
        
        // 添加静态文件Servlet
        context.addServlet(new ServletHolder(new StaticFileServlet()), "/*");
        
        // 添加健康检查Servlet
        context.addServlet("com.zxl.soft.werewolves.web.HealthCheckServlet", "/health");
        
        // 启动消息批处理定时任务
        long flushInterval = config.getMessageFlushInterval();
        scheduler.scheduleAtFixedRate(() -> {
            try {
                flushMessages();
            } catch (Exception e) {
                System.err.println("消息批处理失败: " + e.getMessage());
                monitor.recordError();
            }
        }, flushInterval, flushInterval, TimeUnit.MILLISECONDS);
        
        server.start();
        System.out.println("Web 服务器启动成功！访问 http://localhost:" + port);
        System.out.println("健康检查端点: http://localhost:" + port + "/health");
    }
    
    public static void stop() throws Exception {
        if (server != null && server.isRunning()) {
            server.stop();
        }
        // 关闭消息批处理线程池
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
        }
    }
    
    public static void broadcastMessage(String type, Object data) {
        if (connections.isEmpty()) {
            return;
        }
        
        Map<String, Object> message = new HashMap<>(3);
        message.put("type", type);
        message.put("data", data);
        message.put("timestamp", System.currentTimeMillis());
        
        synchronized (messageQueue) {
            messageQueue.add(message);
            // 如果消息队列超过批处理大小，立即处理
            if (messageQueue.size() >= config.getMessageBatchSize()) {
                flushMessages();
            }
        }
    }
    
    private static void flushMessages() {
        List<Map<String, Object>> messagesToSend;
        synchronized (messageQueue) {
            if (messageQueue.isEmpty()) {
                return;
            }
            messagesToSend = new ArrayList<>(messageQueue);
            messageQueue.clear();
        }
        
        if (messagesToSend.isEmpty() || connections.isEmpty()) {
            return;
        }
        
        // 批量发送消息
        for (Map<String, Object> message : messagesToSend) {
            String json = gson.toJson(message);
            connections.forEach(ws -> {
                try {
                    ws.sendMessage(json);
                    monitor.messageSent();
                } catch (Exception e) {
                    System.err.println("发送消息失败: " + e.getMessage());
                    monitor.recordError();
                }
            });
        }
    }
    
    public static void addConnection(GameWebSocket ws) {
        connections.add(ws);
        monitor.webSocketConnected();
        System.out.println("新客户端连接，当前连接数: " + connections.size());
    }
    
    public static void removeConnection(GameWebSocket ws) {
        connections.remove(ws);
        monitor.webSocketDisconnected();
        System.out.println("客户端断开，当前连接数: " + connections.size());
    }
    
    public static int getConnectionCount() {
        return connections.size();
    }
}
