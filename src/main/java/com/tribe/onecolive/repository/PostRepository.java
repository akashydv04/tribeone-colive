package com.tribe.onecolive.repository;

import com.tribe.onecolive.model.Post;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
}
