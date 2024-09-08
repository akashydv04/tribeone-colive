package com.tribe.onecolive.repository;

import com.tribe.onecolive.model.Post;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByUserId(Long long1);
}
