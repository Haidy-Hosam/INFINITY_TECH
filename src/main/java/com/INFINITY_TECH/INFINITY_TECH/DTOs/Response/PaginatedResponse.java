package com.INFINITY_TECH.INFINITY_TECH.DTOs.Response;

import java.util.List;

public record PaginatedResponse<T>(
        List<T> content,
        int currentPage,
        int totalPages,
        long totalItems,
        boolean hasNext,
        boolean hasPrevious,
        String nextUrl,
        String previousUrl
){
}