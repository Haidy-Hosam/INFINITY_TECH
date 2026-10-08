package com.INFINITY_TECH.INFINITY_TECH.repository;

import com.INFINITY_TECH.INFINITY_TECH.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TagRepo extends JpaRepository<Tag, UUID> {
}
