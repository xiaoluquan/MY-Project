package com.fanghs.association.util;

public class MybatisException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public MybatisException(String message) {
        super(message);
    }

    public MybatisException(Throwable throwable) {
        super(throwable);
    }

    public MybatisException(String message, Throwable throwable) {
        super(message, throwable);
    }
}
