package com.INFINITY_TECH.INFINITY_TECH.shared;

import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class FileUrlBuilder {

    @Named("buildFileUrl")
    public String buildFileUrl(UUID fileId) {
        if (fileId == null) {
            return null;
        }
        return "/projects/files/" + fileId;
    }
}