package com.zxl.soft.werewolves.utils;

import com.zxl.soft.werewolves.utils.GameLogger.LogLevel;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicInteger;

public class GameMonitor {
    
    private static final GameMonitor instance = new GameMonitor();
    
    // 游戏状态指标
    private final AtomicInteger activeGames = new AtomicInteger(0);
    private final AtomicInteger totalGames = new AtomicInteger(0);
    private final AtomicInteger wolfWins = new AtomicInteger(0);
    private final AtomicInteger villageWins = new AtomicInteger(0);
    
    // 性能指标
    private final AtomicLong totalExecutionTime = new AtomicLong(0);
    private final AtomicLong maxExecutionTime = new AtomicLong(0);
    private final AtomicInteger executionCount = new AtomicInteger(0);
    
    // 错误指标
    private final AtomicInteger errorCount = new AtomicInteger(0);
    private final AtomicInteger retryCount = new AtomicInteger(0);
    
    // 网络指标
    private final AtomicInteger webSocketConnections = new AtomicInteger(0);
    private final AtomicLong messageCount = new AtomicLong(0);
    
    // 内存使用
    private final Runtime runtime = Runtime.getRuntime();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    
    private GameMonitor() {
        // 启动定期监控任务
        startMonitoringTask();
    }
    
    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
        }
    }
    
    public static GameMonitor getInstance() {
        return instance;
    }
    
    private void startMonitoringTask() {
        // 使用ScheduledExecutorService替代手动线程
        long interval = GameConfig.getInstance().getMonitorInterval();
        scheduler.scheduleAtFixedRate(() -> {
            try {
                logSystemStatus();
            } catch (Exception e) {
                GameLogger.logError("监控任务执行失败", e);
            }
        }, interval / 1000, interval / 1000, TimeUnit.SECONDS); // 从配置读取执行间隔
    }
    
    private void logSystemStatus() {
        Map<String, Object> status = getSystemStatus();
        StringBuilder sb = new StringBuilder("系统状态: ");
        
        status.forEach((key, value) -> {
            sb.append(key).append("=")
              .append(value).append(" ");
        });
        
        GameLogger.log(LogLevel.INFO, sb.toString());
    }
    
    public void gameStarted() {
        activeGames.incrementAndGet();
        totalGames.incrementAndGet();
        GameLogger.logStructured(LogLevel.INFO, "game_started", 
            "active_games", String.valueOf(activeGames.get()),
            "total_games", String.valueOf(totalGames.get()));
    }
    
    public void gameEnded(String winner) {
        activeGames.decrementAndGet();
        if ("werewolf".equals(winner)) {
            wolfWins.incrementAndGet();
        } else if ("village".equals(winner)) {
            villageWins.incrementAndGet();
        }
        GameLogger.logStructured(LogLevel.INFO, "game_ended", 
            "winner", winner,
            "active_games", String.valueOf(activeGames.get()),
            "wolf_wins", String.valueOf(wolfWins.get()),
            "village_wins", String.valueOf(villageWins.get()));
    }
    
    public void recordExecutionTime(long timeMs) {
        totalExecutionTime.addAndGet(timeMs);
        executionCount.incrementAndGet();
        maxExecutionTime.updateAndGet(currentMax -> Math.max(currentMax, timeMs));
    }
    
    public void recordError() {
        errorCount.incrementAndGet();
        GameLogger.logStructured(LogLevel.ERROR, "error_recorded", 
            "error_count", String.valueOf(errorCount.get()));
    }
    
    public void recordRetry() {
        retryCount.incrementAndGet();
    }
    
    public void webSocketConnected() {
        webSocketConnections.incrementAndGet();
    }
    
    public void webSocketDisconnected() {
        webSocketConnections.decrementAndGet();
    }
    
    public void messageSent() {
        messageCount.incrementAndGet();
    }
    
    public Map<String, Object> getSystemStatus() {
        Map<String, Object> status = new HashMap<>();
        
        // 游戏状态
        status.put("active_games", activeGames.get());
        status.put("total_games", totalGames.get());
        status.put("wolf_wins", wolfWins.get());
        status.put("village_wins", villageWins.get());
        
        // 性能指标
        status.put("execution_count", executionCount.get());
        status.put("total_execution_time_ms", totalExecutionTime.get());
        status.put("max_execution_time_ms", maxExecutionTime.get());
        if (executionCount.get() > 0) {
            status.put("avg_execution_time_ms", totalExecutionTime.get() / executionCount.get());
        } else {
            status.put("avg_execution_time_ms", 0);
        }
        
        // 错误指标
        status.put("error_count", errorCount.get());
        status.put("retry_count", retryCount.get());
        
        // 网络指标
        status.put("websocket_connections", webSocketConnections.get());
        status.put("message_count", messageCount.get());
        
        // 内存使用
        status.put("used_memory_mb", (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024));
        status.put("total_memory_mb", runtime.totalMemory() / (1024 * 1024));
        status.put("max_memory_mb", runtime.maxMemory() / (1024 * 1024));
        status.put("free_memory_mb", runtime.freeMemory() / (1024 * 1024));
        
        // 系统信息
        status.put("available_processors", runtime.availableProcessors());
        status.put("java_version", System.getProperty("java.version"));
        
        return status;
    }
    
    public String getHealthCheck() {
        Map<String, Object> status = getSystemStatus();
        StringBuilder sb = new StringBuilder("{" + "\n");
        
        status.forEach((key, value) -> {
            sb.append("  \"").append(key).append("\": ")
              .append(value).append(",").append("\n");
        });
        
        // 移除最后一个逗号
        if (sb.length() > 2) {
            sb.setLength(sb.length() - 2);
            sb.append("\n");
        }
        
        sb.append("}");
        return sb.toString();
    }
    
    public boolean isHealthy() {
        // 简单的健康检查逻辑
        long usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
        long maxMemory = runtime.maxMemory() / (1024 * 1024);
        double memoryUsage = (double) usedMemory / maxMemory;
        
        return memoryUsage < 0.9 && errorCount.get() < 10;
    }
}