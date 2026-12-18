package com.INFINITY_TECH.INFINITY_TECH.controller;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.CreateProjectRequest;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Request.UpdateProjectRequestDTO;
import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.*;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectStatus;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import com.INFINITY_TECH.INFINITY_TECH.service.ProjectServices.*;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.GlobalResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
@Validated
public class ProjectController {
    private final ProjectService projectService;
    private final ProjectFileService projectfileService;
    private final ProjectBatchUploadService projectBatchUploadService;
    private final ProjectDownloadService projectDownloadService;
    private final ProjectLikeService projectLikeService;

    @GetMapping
    public GlobalResponse<PaginatedResponse<ProjectResponse>> getAllProjects(
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "30") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) @Size(max = 100) String search) {
        int zeroBasedPage = page - 1;
        Page<ProjectResponse> projects = projectService.allProjects(zeroBasedPage, size, sort, categoryId, search);
        return new GlobalResponse<>(PaginatedResponse.from(projects));
    }

    @GetMapping("/{projectId}")
    public GlobalResponse<ProjectDetailResponse> getOneProject(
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
            if (!isValidUuid(visitorId)) {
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
        ProjectDetailResponse project = projectService.getOneProject(projectId, userId, visitorUuid);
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
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) @Size(max = 100) String search,
            @RequestParam(required = false) ProjectStatus status) {
        int zeroBasedPage = page - 1;
        Page<ProjectResponse> projects = projectService.getMyProjects(
                currentUser.getId(), zeroBasedPage, size, sort, categoryId, search, status);
        return new GlobalResponse<>(PaginatedResponse.from(projects));
    }

    @GetMapping("/my-projects/{projectId}")
    public GlobalResponse<ProjectDetailResponse> getOneFromMyProjects(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID projectId) {
        ProjectDetailResponse project = projectService.getOneFromMyProjects(currentUser.getId(), projectId);
        return new GlobalResponse<>(project);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GlobalResponse<ProjectResponse> addProject(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody CreateProjectRequest request) {
        return new GlobalResponse<>(projectService.addMainDataProject(currentUser.getId(), request));
    }

    @PostMapping(value = "/{projectId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<GlobalResponse<List<ProjectFileResponse>>> uploadFiles(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID projectId,
            @RequestParam("files") List<MultipartFile> files) {

        GlobalResponse<List<ProjectFileResponse>> body =
                projectBatchUploadService.uploadFiles(currentUser.getId(), projectId, files);

        HttpStatus status = body.getData() == null ? HttpStatus.BAD_REQUEST
                : body.getErrors() == null ? HttpStatus.CREATED
                : HttpStatus.OK;
        return ResponseEntity.status(status).body(body);
    }

    @PatchMapping("/{projectId}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeProjectStatus(@AuthenticationPrincipal User user, @PathVariable UUID projectId, @RequestParam ProjectStatus status) {
        projectService.changeProjectStatus(user.getId(), projectId, status);
    }

    @GetMapping("/files/{id}")
    public ResponseEntity<Resource> getFile(
            @AuthenticationPrincipal User user,
            @PathVariable UUID id
    ) {
        return projectfileService.getFile(id, user == null ? null : user.getId());
    }


    @PatchMapping("/{projectId}/edit")
    public GlobalResponse<ProjectDetailResponse> editProject(@AuthenticationPrincipal User user,
                                                             @PathVariable UUID projectId,
                                                             @Valid @RequestBody UpdateProjectRequestDTO updateRequest) {
        return new GlobalResponse<>(
                projectService.editProject(user.getId(), projectId, updateRequest));
    }

    @DeleteMapping("/{projectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProject(@AuthenticationPrincipal User user,
                              @PathVariable UUID projectId) {
        projectService.deleteProject(user.getId(), projectId);
    }

    @DeleteMapping("/{projectId}/files/{fileId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProjectFile(@AuthenticationPrincipal User user,
                                  @PathVariable UUID projectId,
                                  @PathVariable UUID fileId) {
        projectfileService.deleteProjectFile(user.getId(), projectId, fileId);
    }

    @GetMapping("/deletedProjects")
    public GlobalResponse<PaginatedResponse<ProjectResponse>> getDeletedProjects(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "1") @Min(1) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
        int zeroBasedPage = page - 1;
        Page<ProjectResponse> projects =
                projectService.getDeletedProjects(
                        user.getId(),
                        zeroBasedPage,
                        size
                );
        return new GlobalResponse<>(PaginatedResponse.from(projects));
    }

    @PatchMapping("/{projectId}/restore")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restoreProject(
            @AuthenticationPrincipal User user,
            @PathVariable UUID projectId
    ) {
        projectService.restoreProject(
                user.getId(),
                projectId
        );
    }

    @GetMapping("/{projectId}/download")
    public void downloadProject(@PathVariable UUID projectId, HttpServletResponse response) throws IOException {
        var download = projectDownloadService.prepareDownload(projectId);

        response.setContentType("application/zip");
        response.setHeader(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment()
                        .filename(
                                download.zipName(),
                                StandardCharsets.UTF_8
                        )
                        .build()
                        .toString()
        );

        projectDownloadService.writeZip(
                download,
                response.getOutputStream()
        );
    }

//
//    @GetMapping("/{projectId}/files/{fileId}/download")
//    @ResponseStatus(HttpStatus.NO_CONTENT)
//    public void downloadFileFromProject(
//            @PathVariable UUID projectId
//    ) {
//        projectService.downloadFileFromProject(
//                projectId
//        );
//    }


    @PostMapping("/{projectId}/like")
    public GlobalResponse<ProjectLikeResponseDTO> likeProject(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal User currentUser)
    {
        return new GlobalResponse<>(projectLikeService.likeProject(projectId, currentUser));
    }

    @DeleteMapping("/{projectId}/like")
    public GlobalResponse<ProjectLikeResponseDTO> unlikeProject(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal User currentUser)
    {
        return new GlobalResponse<>(projectLikeService.dislikeProject(projectId, currentUser));
    }
}
