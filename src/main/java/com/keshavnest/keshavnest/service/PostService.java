package com.keshavnest.keshavnest.service;

import com.keshavnest.keshavnest.exception.InvalidPostDataException;
import com.keshavnest.keshavnest.exception.PostNotFoundException;
import com.keshavnest.keshavnest.model.Post;
import com.keshavnest.keshavnest.model.PostPropertyRequest;
import com.keshavnest.keshavnest.model.User;
import com.keshavnest.keshavnest.repository.PostRepository;
import com.keshavnest.keshavnest.repository.UserRepository;
import com.keshavnest.keshavnest.util.Utils;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PostService {

  @Autowired private PostRepository postRepository;

  @Autowired private UserRepository userRepository;

  public Post savePost(PostPropertyRequest postPropertyRequest) {
    // Get the currently authenticated user
    User user = Utils.getCurrentAuthenticatedUser(userRepository);

    // Validate property request
    validatePostPropertyRequest(postPropertyRequest);
    if (user != null) {
      if (user.getLoggedInRole().equalsIgnoreCase("TENANT")) {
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
    return Optional.ofNullable(
        postRepository
            .findById(id)
            .orElseThrow(() -> new PostNotFoundException("Post not found with ID: " + id)));
  }

  public void deletePost(Long id) {
    if (!postRepository.existsById(id)) {
      throw new PostNotFoundException("Post not found with ID: " + id);
    }
    postRepository.deleteById(id);
  }

  public Post updatePost(Long id, Post post) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);

    if (!postRepository.existsById(id)) {
      throw new PostNotFoundException("Post not found with ID: " + id);
    }

    post.setUser(user);
    post.setId(id);
    return postRepository.save(post);
  }

  public List<Post> getPostsByCurrentUser() {
    // Get the currently authenticated user
    User user = Utils.getCurrentAuthenticatedUser(userRepository);

    // Return posts created by the current user
    return postRepository.findByUserId(user.getId());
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
