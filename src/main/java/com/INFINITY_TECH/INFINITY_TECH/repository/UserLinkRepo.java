package com.INFINITY_TECH.INFINITY_TECH.repository;

import com.INFINITY_TECH.INFINITY_TECH.entity.UserLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UserLinkRepo extends JpaRepository<UserLink, UUID> {
}
