package com.INFINITY_TECH.INFINITY_TECH.entity.Enum;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ProjectFileType {
    IMAGE("images", 5L * 1024 * 1024, 10),
    PDF("pdf", 20L * 1024 * 1024, 10),
    STL("stl", 50L * 1024 * 1024, 10);

    private final String folder;
    private final long maxSize;
    private final int maxPerProject;
}