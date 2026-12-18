package com.INFINITY_TECH.INFINITY_TECH.mapper;

import com.INFINITY_TECH.INFINITY_TECH.DTOs.Response.ProjectFileResponse;
import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.entity.ProjectFile;
import com.INFINITY_TECH.INFINITY_TECH.service.ProjectServices.FileStorageService;
import com.INFINITY_TECH.INFINITY_TECH.shared.FileUrlBuilder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses =  FileUrlBuilder.class
)
public interface ProjectFileMapper {
    @Mapping(target = "url", source = "id", qualifiedByName = "buildFileUrl")
    ProjectFileResponse toResponse(ProjectFile file);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "fileHash", ignore = true)

    @Mapping(target = "project", source = "project")
    @Mapping(target = "fileName", source = "stored.storedName")
    @Mapping(target = "filePath", source = "stored.relativePath")
    @Mapping(target = "originalName", source = "stored.originalName")
    @Mapping(target = "fileType", source = "stored.type")
    @Mapping(target = "mimeType", source = "stored.mimeType")
    @Mapping(target = "size", source = "stored.size")
    ProjectFile toEntity(Project project, FileStorageService.StoredFile stored);
}