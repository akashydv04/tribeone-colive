package com.keshavnest.keshavnest.repository;

import com.keshavnest.keshavnest.model.Post;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostRepository extends JpaRepository<Post, Long> {
  List<Post> findByUserId(Long long1);
}
