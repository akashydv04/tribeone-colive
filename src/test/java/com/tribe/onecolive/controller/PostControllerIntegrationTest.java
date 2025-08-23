package com.tribe.onecolive.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.model.Post;
import com.tribe.onecolive.model.PostPropertyRequest;
import com.tribe.onecolive.model.Role;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.service.PostService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class PostControllerIntegrationTest extends BaseTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private PostService postService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private Post testPost;
    private PostPropertyRequest postRequest;
    private User testUser;

    @BeforeEach
    void setUpMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        objectMapper = new ObjectMapper();
        
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("owner@example.com");
        testUser.setName("Property Owner");
        testUser.setMobileNumber("1234567890");
        testUser.setRoles(Set.of(Role.PROPERTY_OWNER));
        testUser.setLoggedInRole("PROPERTY_OWNER");
        
        testPost = new Post();
        testPost.setId(1L);
        testPost.setPropertyName("Test Property");
        testPost.setPropertyDescription("A beautiful test property");
        testPost.setPropertyAddress("123 Test Street");
        testPost.setPropertyPrice(50000.0);
        testPost.setUser(testUser);
        
        postRequest = new PostPropertyRequest();
        postRequest.setPropertyName("Test Property");
        postRequest.setPropertyDescription("A beautiful test property");
        postRequest.setPropertyAddress("123 Test Street");
        postRequest.setPropertyPrice(50000.0);
    }

    @Test
    void testCreatePost_Success() throws Exception {
        when(postService.savePost(any(PostPropertyRequest.class))).thenReturn(testPost);

        mockMvc.perform(post("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(postRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.propertyName").value("Test Property"))
                .andExpect(jsonPath("$.propertyDescription").value("A beautiful test property"))
                .andExpect(jsonPath("$.propertyAddress").value("123 Test Street"))
                .andExpect(jsonPath("$.propertyPrice").value(50000.0));
    }

    @Test
    void testCreatePost_InvalidData() throws Exception {
        PostPropertyRequest invalidRequest = new PostPropertyRequest();
        // Missing required fields
        
        when(postService.savePost(any(PostPropertyRequest.class)))
                .thenThrow(new RuntimeException("Invalid post data"));

        mockMvc.perform(post("/api/posts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().is5xxServerError());
    }

    @Test
    void testGetAllPosts_Success() throws Exception {
        Post post2 = new Post();
        post2.setId(2L);
        post2.setPropertyName("Another Property");
        post2.setPropertyDescription("Another test property");
        post2.setPropertyAddress("456 Another Street");
        post2.setPropertyPrice(75000.0);
        post2.setUser(testUser);
        
        List<Post> posts = Arrays.asList(testPost, post2);
        when(postService.getAllPosts()).thenReturn(posts);

        mockMvc.perform(get("/api/posts")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].propertyName").value("Test Property"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].propertyName").value("Another Property"));
    }

    @Test
    void testGetAllPosts_EmptyList() throws Exception {
        when(postService.getAllPosts()).thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/posts")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void testGetPostById_Success() throws Exception {
        when(postService.getPostById(1L)).thenReturn(Optional.of(testPost));

        mockMvc.perform(get("/api/posts/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.propertyName").value("Test Property"))
                .andExpect(jsonPath("$.propertyDescription").value("A beautiful test property"))
                .andExpect(jsonPath("$.propertyAddress").value("123 Test Street"))
                .andExpect(jsonPath("$.propertyPrice").value(50000.0));
    }

    @Test
    void testGetPostById_NotFound() throws Exception {
        when(postService.getPostById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/posts/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testUpdatePost_Success() throws Exception {
        Post updatedPost = new Post();
        updatedPost.setId(1L);
        updatedPost.setPropertyName("Updated Property");
        updatedPost.setPropertyDescription("Updated description");
        updatedPost.setPropertyAddress("Updated Address");
        updatedPost.setPropertyPrice(60000.0);
        updatedPost.setUser(testUser);
        
        when(postService.updatePost(anyLong(), any(Post.class))).thenReturn(updatedPost);

        mockMvc.perform(put("/api/posts/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedPost)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.propertyName").value("Updated Property"))
                .andExpect(jsonPath("$.propertyDescription").value("Updated description"))
                .andExpect(jsonPath("$.propertyAddress").value("Updated Address"))
                .andExpect(jsonPath("$.propertyPrice").value(60000.0));
    }

    @Test
    void testUpdatePost_NotFound() throws Exception {
        when(postService.updatePost(anyLong(), any(Post.class)))
                .thenThrow(new RuntimeException("Post not found"));

        mockMvc.perform(put("/api/posts/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testPost)))
                .andExpect(status().is5xxServerError());
    }

    @Test
    void testDeletePost_Success() throws Exception {
        doNothing().when(postService).deletePost(1L);

        mockMvc.perform(delete("/api/posts/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    void testDeletePost_NotFound() throws Exception {
        doNothing().when(postService).deletePost(999L);

        mockMvc.perform(delete("/api/posts/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    void testGetPostsByCurrentUser_Success() throws Exception {
        List<Post> userPosts = Arrays.asList(testPost);
        when(postService.getPostsByCurrentUser()).thenReturn(userPosts);

        mockMvc.perform(get("/api/posts/my-posts")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].propertyName").value("Test Property"));
    }

    @Test
    void testGetPostsByCurrentUser_EmptyList() throws Exception {
        when(postService.getPostsByCurrentUser()).thenReturn(Arrays.asList());

        mockMvc.perform(get("/api/posts/my-posts")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void testGetPostsByCurrentUser_ServiceException() throws Exception {
        when(postService.getPostsByCurrentUser())
                .thenThrow(new RuntimeException("Service error"));

        mockMvc.perform(get("/api/posts/my-posts")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is5xxServerError());
    }
}