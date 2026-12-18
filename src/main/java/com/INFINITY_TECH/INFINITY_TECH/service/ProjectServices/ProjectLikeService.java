package com.INFINITY_TECH.INFINITY_TECH.service.ProjectServices;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectLikeResponseDTO;
import com.INFINITY_TECH.INFINITY_TECH.entity.Enum.ProjectStatus;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectLike;
import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectLikeId;
import com.INFINITY_TECH.INFINITY_TECH.entity.User;
import com.INFINITY_TECH.INFINITY_TECH.repository.ProjectLikeRepo;
import com.INFINITY_TECH.INFINITY_TECH.repository.ProjectRepo;
import com.INFINITY_TECH.INFINITY_TECH.shared.exception.CustomResponseException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@RequiredArgsConstructor
@Service
public class ProjectLikeService {
    private final ProjectRepo projectRepo;
    private final ProjectLikeRepo projectLikeRepo;

    @Transactional
    public ProjectLikeResponseDTO likeProject(UUID projectId, User user) {
        Project project = projectRepo.findByIdAndStatusAndDeletedAtIsNull(projectId, ProjectStatus.PUBLISHED)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("Project not found"));

        boolean alreadyLiked =
                projectLikeRepo.existsByUser_IdAndProject_Id(user.getId(), projectId);
        if (!alreadyLiked) {
            ProjectLikeId likeId = new ProjectLikeId();
            likeId.setUserId(user.getId());
            likeId.setProjectId(projectId);

            ProjectLike projectLike = new ProjectLike();
            projectLike.setId(likeId);
            projectLike.setUser(user);
            projectLike.setProject(project);

            projectLikeRepo.save(projectLike);
        }
        long likesCount = projectLikeRepo.countByProject_Id(projectId);

        return new ProjectLikeResponseDTO(true, likesCount);
    }

    @Transactional
    public ProjectLikeResponseDTO dislikeProject(UUID projectId, User user) {
        projectRepo.findByIdAndStatusAndDeletedAtIsNull(projectId, ProjectStatus.PUBLISHED)
                .orElseThrow(() -> CustomResponseException.resourceNotFound("Project not found"));

        projectLikeRepo.deleteByUser_IdAndProject_Id(user.getId(), projectId);

        long likesCount = projectLikeRepo.countByProject_Id(projectId);

        return new ProjectLikeResponseDTO(false, likesCount);
    }
}
