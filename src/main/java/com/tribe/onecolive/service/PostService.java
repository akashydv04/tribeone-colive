package com.tribe.onecolive.service;

import com.tribe.onecolive.model.Post;
import com.tribe.onecolive.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    public Post savePost(Post post) {
        return postRepository.save(post);
    }

    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }

    public Optional<Post> getPostById(Long id) {
        return postRepository.findById(id);
    }

    public void deletePost(Long id) {
        postRepository.deleteById(id);
    }

    public Post updatePost(Long id, Post post) {
        if (!postRepository.existsById(id)) {
            throw new IllegalArgumentException("Post not found with id " + id);
        }
        post.setId(id);
        return postRepository.save(post);
    }
}
