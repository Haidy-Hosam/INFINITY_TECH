package com.INFINITY_TECH.INFINITY_TECH.controller;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.PaginatedResponse;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.service.ProjectService;
import com.INFINITY_TECH.INFINITY_TECH.shared.GlobalResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectService projectService;

    @GetMapping
    public GlobalResponse<PaginatedResponse<Project>> allProjects(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            HttpServletRequest request)
    {
        int zeroBasedPage = page - 1 ;
        Page<Project> projects = projectService.allProjects(zeroBasedPage , size);
        String baseUrl = request.getRequestURI().toString();
        String nextUrl = projects.hasNext()?String.format("%s?page=%d&size=%d",baseUrl , page + 1 , size) : null ;
        String previousUrl = projects.hasPrevious()?String.format("%s?page=%d&size=%d",baseUrl , page - 1 , size) : null ;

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
