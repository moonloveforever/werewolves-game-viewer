package com.zxl.soft.werewolves.utils;

import com.zxl.soft.werewolves.utils.GameConfig;
import com.zxl.soft.werewolves.utils.GameLogger.LogLevel;

import java.util.function.Supplier;

public class ErrorHandler {
    
    private static final GameConfig config = GameConfig.getInstance();
    
    public static void handleException(Exception e, String operation) {
        handleException(e, operation, false);
    }
    
    public static void handleException(Throwable e, String operation, boolean rethrow) {
        String errorMessage = "操作失败: " + operation;
        
        if (e instanceof GameException) {
            GameException ge = (GameException) e;
            GameLogger.logError(errorMessage + ", 错误代码: " + ge.getErrorCode(), e);
        } else {
            GameLogger.logError(errorMessage, e);
        }
        
        if (rethrow) {
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            } else {
                throw new RuntimeException(errorMessage, e);
            }
        }
    }
    
    public static void handleException(Exception e, String operation, boolean rethrow) {
        handleException((Throwable) e, operation, rethrow);
    }
    
    public static <T> T withRetry(Supplier<T> supplier, String operation) {
        return withRetry(supplier, operation, config.getMaxRetryCount(), config.getRetryDelayMs());
    }
    
    public static <T> T withRetry(Supplier<T> supplier, String operation, int maxRetries, long delayMs) {
        int retryCount = 0;
        
        while (true) {
            try {
                return supplier.get();
            } catch (Exception e) {
                retryCount++;
                if (retryCount > maxRetries) {
                    GameLogger.logError("重试失败: " + operation + ", 已尝试 " + maxRetries + " 次", e);
                    throw new RuntimeException("重试失败: " + operation, e);
                }
                
                GameLogger.log(LogLevel.WARN, "操作失败，正在重试: " + operation + " (" + retryCount + "/" + maxRetries + ")");
                
                try {
                    // 使用Thread.sleep进行延迟，适用于同步代码
                    Thread.sleep(delayMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("重试被中断", ie);
                }
            }
        }
    }
    
    public static <T> java.util.concurrent.CompletableFuture<T> withRetryAsync(Supplier<T> supplier, String operation, int maxRetries, long delayMs) {
        return java.util.concurrent.CompletableFuture.supplyAsync(() -> {
            int retryCount = 0;
            
            while (true) {
                try {
                    return supplier.get();
                } catch (Exception e) {
                    retryCount++;
                    if (retryCount > maxRetries) {
                        GameLogger.logError("重试失败: " + operation + ", 已尝试 " + maxRetries + " 次", e);
                        throw new RuntimeException("重试失败: " + operation, e);
                    }
                    
                    GameLogger.log(LogLevel.WARN, "操作失败，正在重试: " + operation + " (" + retryCount + "/" + maxRetries + ")");
                    
                    try {
                        Thread.sleep(delayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("重试被中断", ie);
                    }
                }
            }
        });
    }
    
    public static void withRetry(Runnable runnable, String operation) {
        withRetry(() -> {
            runnable.run();
            return null;
        }, operation);
    }
    
    public static <T> T withErrorHandling(Supplier<T> supplier, String operation, T defaultValue) {
        try {
            return supplier.get();
        } catch (Exception e) {
            handleException(e, operation);
            return defaultValue;
        }
    }
    
    public static void withErrorHandling(Runnable runnable, String operation) {
        try {
            runnable.run();
        } catch (Exception e) {
            handleException(e, operation);
        }
    }
    
    public static boolean isRetryableException(Exception e) {
        // 定义可重试的异常类型
        return e instanceof java.io.IOException ||
               e instanceof java.net.SocketException ||
               e instanceof java.net.ConnectException;
    }
}