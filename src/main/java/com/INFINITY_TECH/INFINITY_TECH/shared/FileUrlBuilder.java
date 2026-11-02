package com.INFINITY_TECH.INFINITY_TECH.shared;

import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class FileUrlBuilder {

    @Value("${backend_origin}")
    private String backendOrigin;

    @Named("buildFileUrl")
    public String buildFileUrl(UUID fileId) {
        return backendOrigin + "/projects/files/" + fileId;
    }
}