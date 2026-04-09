package com.zxl.soft.werewolves.utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class GameConfig {
    
    private static final GameConfig instance = new GameConfig();
    private final Properties properties;
    
    private GameConfig() {
        properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("game.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            GameLogger.logError("加载配置文件失败", e);
        }
    }
    
    public static GameConfig getInstance() {
        return instance;
    }
    
    // 服务器配置
    public int getServerPort() {
        return Integer.parseInt(properties.getProperty("server.port", "8080"));
    }
    
    // 游戏配置
    public int getMaxGameRound() {
        return Integer.parseInt(properties.getProperty("game.max_round", "30"));
    }
    
    public int getMaxDiscussionRound() {
        return Integer.parseInt(properties.getProperty("game.max_discussion_round", "3"));
    }
    
    // 网络配置
    public int getMessageBatchSize() {
        return Integer.parseInt(properties.getProperty("network.message_batch_size", "10"));
    }
    
    public long getMessageFlushInterval() {
        return Long.parseLong(properties.getProperty("network.message_flush_interval", "100"));
    }
    
    // 错误处理配置
    public int getMaxRetryCount() {
        return Integer.parseInt(properties.getProperty("error.max_retry_count", "3"));
    }
    
    public long getRetryDelayMs() {
        return Long.parseLong(properties.getProperty("error.retry_delay_ms", "1000"));
    }
    
    // 日志配置
    public int getMaxLogSize() {
        return Integer.parseInt(properties.getProperty("log.max_size", "10485760")); // 10MB
    }
    
    public int getMaxLogFiles() {
        return Integer.parseInt(properties.getProperty("log.max_files", "5"));
    }
    
    // 监控配置
    public long getMonitorInterval() {
        return Long.parseLong(properties.getProperty("monitor.interval", "60000")); // 60秒
    }
}