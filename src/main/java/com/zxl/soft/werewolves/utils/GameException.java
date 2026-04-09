package com.zxl.soft.werewolves.utils;

public class GameException extends RuntimeException {
    
    private final String errorCode;
    private final String errorMessage;
    private final Object[] params;
    
    public GameException(String errorCode, String errorMessage, Object... params) {
        super(String.format(errorMessage, params));
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.params = params;
    }
    
    public GameException(String errorCode, String errorMessage, Throwable cause, Object... params) {
        super(String.format(errorMessage, params), cause);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.params = params;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public Object[] getParams() {
        return params;
    }
    
    @Override
    public String toString() {
        return "GameException{" +
                "errorCode='" + errorCode + '\'' +
                ", errorMessage='" + errorMessage + '\'' +
                ", message='" + getMessage() + '\'' +
                '}';
    }
}