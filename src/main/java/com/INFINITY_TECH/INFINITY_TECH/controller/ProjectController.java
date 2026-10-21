package com.INFINITY_TECH.INFINITY_TECH.controller;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.PaginatedResponse;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectResponse;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import com.INFINITY_TECH.INFINITY_TECH.service.ProjectService;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.GlobalResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;

import java.time.Duration;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;


@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
@Validated
public class ProjectController {
    private final ProjectService projectService;

    @GetMapping
    public GlobalResponse<PaginatedResponse<Project>> getAllProjects(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            HttpServletRequest request) {
        int zeroBasedPage = page - 1;
        Page<Project> projects = projectService.allProjects(zeroBasedPage, size);
        String baseUrl = request.getRequestURI().toString();
        String nextUrl = projects.hasNext() ? String.format("%s?page=%d&size=%d", baseUrl, page + 1, size) : null;
        String previousUrl = projects.hasPrevious() ? String.format("%s?page=%d&size=%d", baseUrl, page - 1, size) : null;

        PaginatedResponse<Project> paginatedResponse = new PaginatedResponse<>(
                projects.getContent(),
                projects.getNumber(),
                projects.getTotalPages(),
                projects.getTotalElements(),
                projects.hasNext(),
                projects.hasPrevious(),
                nextUrl,
                previousUrl
        );
        return new GlobalResponse<>(paginatedResponse);
    }

    @GetMapping("/{projectId}")
    public GlobalResponse<ProjectResponse> getOneProject(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal User currentUser,
            @CookieValue(value = "visitorId", required = false)
            String visitorId,
            HttpServletResponse response
    ) {
        UUID userId = null;
        UUID visitorUuid = null;

        if (currentUser != null) {
            userId = currentUser.getId();
        } else {
            if (visitorId == null || !isValidUuid(visitorId)) {
                visitorId = UUID.randomUUID().toString();
                ResponseCookie cookie = ResponseCookie.from(
                                "visitorId", visitorId)
                        .httpOnly(true)
                        .secure(false)
                        .sameSite("Lax")
                        .path("/")
                        .maxAge(Duration.ofDays(365))
                        .build();

                response.addHeader(
                        HttpHeaders.SET_COOKIE,
                        cookie.toString()
                );
            }
            visitorUuid = UUID.fromString(visitorId);
        }
        ProjectResponse project = projectService.getOneProjects(projectId, userId, visitorUuid);
        return new GlobalResponse<>(project);
    }

    private boolean isValidUuid(String value) {
        if (value == null) {
            return false;
        }
        try {
            UUID.fromString(value);
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    @GetMapping("/my-projects")
    public GlobalResponse<PaginatedResponse<ProjectResponse>> getMyProjects(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
        int zeroBasedPage = page - 1;
        Page<ProjectResponse> projects = projectService.getMyProjects(currentUser.getId(), zeroBasedPage, size);
        return new GlobalResponse<>(PaginatedResponse.from(projects));
    }

    @GetMapping("/my-projects/{projectId}")
    public GlobalResponse<ProjectResponse> getOneFromMyProjects(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID projectId) {
        ProjectResponse project = projectService.getOneFromMyProjects(currentUser.getId(), projectId);
        return new GlobalResponse<>(project);
    }

    @PostMapping
    public void addProject() {
    }

    @PutMapping
    public void editProject() {
    }

    @DeleteMapping
    public void deleteProject() {
    }
}
