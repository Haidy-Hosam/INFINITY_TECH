package com.INFINITY_TECH.INFINITY_TECH.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@ConfigurationProperties(prefix = "app")
public class AdminProperties {

    private List<AdminAccount> admins = new ArrayList<>();

    @Getter
    @Setter
    public static class AdminAccount {

        private String username;
        private String email;
        private String password;
    }
}