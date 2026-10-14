package com.INFINITY_TECH.INFINITY_TECH.service;

import com.INFINITY_TECH.INFINITY_TECH.entity.Project;
import com.INFINITY_TECH.INFINITY_TECH.repository.ProjectRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@RequiredArgsConstructor
@Service
public class ProjectService {
    private final ProjectRepo projectRepo;

    public Page<Project> allProjects(int page , int size){
        Pageable pageable = PageRequest.of(page , size);
        return projectRepo.findAll(pageable);
    }
}
