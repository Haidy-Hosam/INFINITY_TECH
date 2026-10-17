package com.INFINITY_TECH.INFINITY_TECH.DTOs.Response;

import org.springframework.data.domain.Page;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

public record PaginatedResponse<T>(
        List<T> content,
        int currentPage,
        int totalPages,
        long totalElements,
        boolean hasNext,
        boolean hasPrevious,
        String nextUrl,
        String previousUrl
) {

    public static <T> PaginatedResponse<T> from(Page<T> p) {
        int current = p.getNumber() + 1;   // 1-based
        return new PaginatedResponse<>(
                p.getContent(), current, p.getTotalPages(), p.getTotalElements(),
                p.hasNext(), p.hasPrevious(),
                p.hasNext() ? pageUrl(current + 1, p.getSize()) : null,
                p.hasPrevious() ? pageUrl(current - 1, p.getSize()) : null);
    }

    private static String pageUrl(int page, int size) {
        return ServletUriComponentsBuilder.fromCurrentRequest()
                .replaceQueryParam("page", page)
                .replaceQueryParam("size", size)
                .toUriString();
    }
}