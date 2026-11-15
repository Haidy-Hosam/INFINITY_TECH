package com.INFINITY_TECH.INFINITY_TECH.shared.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class GlobalResponse<T>{
    public final static String Success = "success";
    public final static String Error = "error";
    public final static String PartialSuccess = "partial_success";

    private final String status;
    private final T data;
    private final List<ErrorItem> errors;

    public GlobalResponse(List<ErrorItem> errors) {
        this.status = Error;
        this.data = null;
        this.errors = errors;
    }
    public GlobalResponse(T data) {
        this.status = Success;
        this.data = data;
        this.errors = null;
    }
    public GlobalResponse(T data, List<ErrorItem> errors) {
        this.status = PartialSuccess;
        this.data = data;
        this.errors = errors;
    }
    public record ErrorItem (String message){}
}
