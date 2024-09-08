package com.tribe.onecolive.service;

import com.tribe.onecolive.exception.InvalidPostDataException;
import com.tribe.onecolive.exception.PostNotFoundException;
import com.tribe.onecolive.model.Post;
import com.tribe.onecolive.model.PostPropertyRequest;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.repository.PostRepository;
import com.tribe.onecolive.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    public Post savePost(PostPropertyRequest postPropertyRequest) {
        // Get the currently authenticated user
        User user = getCurrentAuthenticatedUser();

        // Validate property request
        validatePostPropertyRequest(postPropertyRequest);
        if(user != null){
            if(user.getLoggedInRole().equalsIgnoreCase("TENANT")){
                throw new InvalidPostDataException("User is tenant");
            }
        }

        Post post = new Post();
        post.setPropertyName(postPropertyRequest.getPropertyName());
        post.setPropertyDescription(postPropertyRequest.getPropertyDescription());
        post.setPropertyPrice(postPropertyRequest.getPropertyPrice());
        post.setPropertyAddress(postPropertyRequest.getPropertyAddress());
        post.setUser(user);
        return postRepository.save(post);
    }

    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }

    public Optional<Post> getPostById(Long id) {
        return Optional.ofNullable(postRepository.findById(id)
        .orElseThrow(() -> new PostNotFoundException("Post not found with ID: " + id)));
    }

    public void deletePost(Long id) {
        if (!postRepository.existsById(id)) {
            throw new PostNotFoundException("Post not found with ID: " + id);
        }
        postRepository.deleteById(id);
    }

    public Post updatePost(Long id, Post post) {
        User user = getCurrentAuthenticatedUser();

        if (!postRepository.existsById(id)) {
            throw new PostNotFoundException("Post not found with ID: " + id);
        }

        post.setUser(user);
        post.setId(id);
        return postRepository.save(post);
    }

    public List<Post> getPostsByCurrentUser() {
        // Get the currently authenticated user
        User user = getCurrentAuthenticatedUser();
        
        // Return posts created by the current user
        return postRepository.findByUserId(user.getId());
    }
    

    private User getCurrentAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName(); // Assuming username is used for identifying the user
        
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private void validatePostPropertyRequest(PostPropertyRequest request) {
        if (request.getPropertyName() == null || request.getPropertyName().isEmpty()) {
            throw new InvalidPostDataException("Property name is required");
        }
        if (request.getPropertyDescription() == null || request.getPropertyDescription().isEmpty()) {
            throw new InvalidPostDataException("Property description is required");
        }
        if (request.getPropertyAddress() == null || request.getPropertyAddress().isEmpty()) {
            throw new InvalidPostDataException("Property address is required");
        }
        if (request.getPropertyPrice() <= 0) {
            throw new InvalidPostDataException("Property price must be greater than 0");
        }
    }
}
