package com.zxl.soft.werewolves.utils;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public class GameLogger {
    
    private static final String LOG_DIR = "checkpoints";
    private static final String LOG_FILE_PREFIX = "werewolf_game_";
    private static final String LOG_FILE_SUFFIX = ".log";
    private static final GameConfig config = GameConfig.getInstance();
    
    private static PrintWriter logWriter;
    private static String currentLogFile;
    private static AtomicInteger logFileCounter = new AtomicInteger(0);
    private static long currentLogSize = 0;
    
    // 日志级别
    public enum LogLevel {
        DEBUG, INFO, WARN, ERROR
    }
    
    private static LogLevel currentLevel = LogLevel.INFO;
    
    static {
        try {
            Files.createDirectories(Paths.get(LOG_DIR));
            cleanupOldLogs();
        } catch (IOException e) {
            System.err.println("创建日志目录失败: " + e.getMessage());
        }
    }
    
    public static void setLogLevel(LogLevel level) {
        currentLevel = level;
    }
    
    public static void initLog() {
        createNewLogFile();
        
        try {
            logWriter = new PrintWriter(new BufferedWriter(new FileWriter(currentLogFile, true)), true);
            log(LogLevel.INFO, "=".repeat(80));
            log(LogLevel.INFO, "狼人杀游戏日志");
            log(LogLevel.INFO, "开始时间: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            log(LogLevel.INFO, "日志级别: " + currentLevel);
            log(LogLevel.INFO, "=".repeat(80));
        } catch (IOException e) {
            System.err.println("初始化日志文件失败: " + e.getMessage());
        }
    }
    
    private static void createNewLogFile() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        int counter = logFileCounter.incrementAndGet();
        currentLogFile = LOG_DIR + File.separator + LOG_FILE_PREFIX + timestamp + "_" + counter + LOG_FILE_SUFFIX;
        currentLogSize = 0;
    }
    
    private static void cleanupOldLogs() throws IOException {
        File logDir = new File(LOG_DIR);
        File[] logFiles = logDir.listFiles((dir, name) -> name.startsWith(LOG_FILE_PREFIX) && name.endsWith(LOG_FILE_SUFFIX));
        
        if (logFiles != null && logFiles.length > config.getMaxLogFiles()) {
            // 按修改时间排序，删除最旧的文件
            java.util.Arrays.sort(logFiles, (f1, f2) -> Long.compare(f1.lastModified(), f2.lastModified()));
            for (int i = 0; i < logFiles.length - config.getMaxLogFiles(); i++) {
                logFiles[i].delete();
            }
        }
    }
    
    private static void checkLogSize(String message) {
        if (logWriter != null) {
            currentLogSize += message.getBytes().length;
            if (currentLogSize > config.getMaxLogSize()) {
                rotateLog();
            }
        }
    }
    
    private static void rotateLog() {
        closeLog();
        createNewLogFile();
        try {
            logWriter = new PrintWriter(new BufferedWriter(new FileWriter(currentLogFile, true)), true);
            log(LogLevel.INFO, "日志文件轮换");
        } catch (IOException e) {
            System.err.println("日志文件轮换失败: " + e.getMessage());
        }
    }
    
    public static void log(LogLevel level, String message) {
        if (level.ordinal() >= currentLevel.ordinal()) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS"));
            String logMessage = String.format("[%s] [%s] %s", timestamp, level.name(), message);
            
            System.out.println(logMessage);
            
            if (logWriter != null) {
                logWriter.println(logMessage);
                logWriter.flush();
                checkLogSize(logMessage);
            }
        }
    }
    
    public static void log(String message) {
        log(LogLevel.INFO, message);
    }
    
    public static void logModerator(String message) {
        log(LogLevel.INFO, "[Moderator] " + message);
    }
    
    public static void logPlayer(String playerName, String message) {
        log(LogLevel.INFO, "[" + playerName + "] " + message);
    }
    
    public static void logPhase(String phaseName) {
        log(LogLevel.INFO, "\n" + "=".repeat(60));
        log(LogLevel.INFO, "阶段: " + phaseName);
        log(LogLevel.INFO, "=".repeat(60));
    }
    
    public static void logRound(int round) {
        log(LogLevel.INFO, "\n" + "*".repeat(60));
        log(LogLevel.INFO, "第 " + round + " 轮");
        log(LogLevel.INFO, "*".repeat(60));
    }
    
    public static void logError(String errorMessage) {
        log(LogLevel.ERROR, errorMessage);
    }
    
    public static void logError(String errorMessage, Throwable throwable) {
        log(LogLevel.ERROR, errorMessage);
        if (throwable != null && logWriter != null) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            throwable.printStackTrace(pw);
            log(LogLevel.ERROR, sw.toString());
            logWriter.flush();
        }
    }
    
    public static void logDebug(String message) {
        log(LogLevel.DEBUG, message);
    }
    
    public static void logGameEnd(String result) {
        log(LogLevel.INFO, "\n" + "#".repeat(60));
        log(LogLevel.INFO, "游戏结束");
        log(LogLevel.INFO, "结果: " + result);
        log(LogLevel.INFO, "结束时间: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        log(LogLevel.INFO, "#".repeat(60));
        
        closeLog();
    }
    
    public static void closeLog() {
        if (logWriter != null) {
            logWriter.close();
            logWriter = null;
            System.out.println("\n日志已保存到: " + currentLogFile);
        }
    }
    
    public static String getCurrentLogFile() {
        return currentLogFile;
    }
    
    // 结构化日志方法
    public static void logStructured(LogLevel level, String event, String... keyValuePairs) {
        if (level.ordinal() >= currentLevel.ordinal()) {
            StringBuilder sb = new StringBuilder();
            sb.append("event=").append(event);
            
            for (int i = 0; i < keyValuePairs.length; i += 2) {
                if (i + 1 < keyValuePairs.length) {
                    sb.append(" ").append(keyValuePairs[i]).append("=").append(keyValuePairs[i + 1]);
                }
            }
            
            log(level, sb.toString());
        }
    }
}
