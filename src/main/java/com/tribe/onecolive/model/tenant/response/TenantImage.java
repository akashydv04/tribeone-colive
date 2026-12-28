package com.tribe.onecolive.model.tenant.response;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
@Table(name = "tenant_images")
public class TenantImage {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Lob
  @Column(length = 16777215)
  @JsonIgnore
  private byte[] imageData;

  @Column(nullable = false)
  private String contentType;

  @Column(name = "user_id", nullable = false)
  @JsonIgnore
  private Long userId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "tenant_id", nullable = false)
  @JsonBackReference
  private TenantDetails tenant;

  public TenantImage() {}

  public TenantImage(byte[] imageData, String contentType, Long userId, TenantDetails tenant) {
    this.imageData = imageData;
    this.contentType = contentType;
    this.userId = userId;
    this.tenant = tenant;
  }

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

  public TenantDetails getTenant() {
    return tenant;
  }

  public void setTenant(TenantDetails tenant) {
    this.tenant = tenant;
  }

  @JsonProperty("url")
  public String getUrl() {
    if (id == null) {
      return null;
    }
    return "/api/files/tenants/image/" + id;
  }
}