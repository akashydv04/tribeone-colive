package com.tribe.onecolive.model.property;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "property_images")
public class PropertyImage {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Lob
  @Column(name = "image_data", length = 16777215)
  @JsonIgnore
  private byte[] imageData;

  @Column(name = "content_type")
  private String contentType;

  @Column(name = "user_id")
  @JsonIgnore
  private Long userId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "property_id")
  @JsonBackReference("property-images")
  private PropertyDetailsDTO property;

  public PropertyImage() {}

  public PropertyImage(byte[] imageData, String contentType, PropertyDetailsDTO property) {
    this.imageData = imageData;
    this.contentType = contentType;
    this.property = property;
  }

  public PropertyImage(
      byte[] imageData, String contentType, PropertyDetailsDTO property, Long userId) {
    this.imageData = imageData;
    this.contentType = contentType;
    this.property = property;
    this.userId = userId;
  }

  @JsonProperty("url")
  public String getUrl() {
    return id != null ? "/api/files/properties/image/" + id : null;
  }

  // Getters and Setters
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public byte[] getImageData() {
    return imageData;
  }

  public void setImageData(byte[] imageData) {
    this.imageData = imageData;
  }

  public String getContentType() {
    return contentType;
  }

  public void setContentType(String contentType) {
    this.contentType = contentType;
  }

  public Long getUserId() {
    return userId;
  }

  public void setUserId(Long userId) {
    this.userId = userId;
  }

  public PropertyDetailsDTO getProperty() {
    return property;
  }

  public void setProperty(PropertyDetailsDTO property) {
    this.property = property;
  }
}
