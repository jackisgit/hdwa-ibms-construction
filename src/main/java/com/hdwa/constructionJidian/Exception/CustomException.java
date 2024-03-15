package com.hdwa.constructionJidian.Exception;

/**
 * 自定义异常
 *
 * @author 孙率众
 */
public class CustomException extends RuntimeException {

    public CustomException(String message) {
        super(message);
    }

    public CustomException(String message, Exception e) {
        super(message, e);
    }
}
