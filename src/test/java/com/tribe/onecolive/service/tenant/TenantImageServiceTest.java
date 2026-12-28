package com.tribe.onecolive.service.tenant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.model.tenant.response.TenantImage;
import com.tribe.onecolive.model.tenant.response.TenantImageResponse;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.repository.tenant.TenantImageRepository;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
class TenantImageServiceTest {

  @Mock private TenantRepository tenantDetailsRepository;

  @Mock private TenantImageRepository tenantImageRepository;

  @InjectMocks private TenantService tenantService;

  private TenantDetails testTenant;

  @BeforeEach
  void setUp() {
    testTenant = new TenantDetails();
    testTenant.setId(1L);
    testTenant.setTenantName("John Doe");
    testTenant.setEmail("john@example.com");
    testTenant.setUserId(1L);
  }

  @Test
  void uploadTenantImage_WhenValidFile_ReturnsImageResponseWithUrl() throws IOException {
    MultipartFile file =
        new MockMultipartFile("file", "photo.jpg", "image/jpeg", new byte[] {1, 2, 3});
    when(tenantDetailsRepository.findById(1L)).thenReturn(Optional.of(testTenant));
    TenantImage savedImage = new TenantImage();
    savedImage.setId(10L);
    when(tenantImageRepository.save(any(TenantImage.class))).thenReturn(savedImage);

    TenantImageResponse response = tenantService.uploadTenantImage(file, 1L);

    assertNotNull(response);
    assertEquals(10L, response.getId());
    assertEquals("/api/files/tenants/image/10", response.getUrl());
    assertEquals("image/jpeg", response.getContentType());
  }

  @Test
  void uploadTenantImage_WhenEmptyFile_ThrowsIllegalArgumentException() {
    MultipartFile emptyFile = new MockMultipartFile("file", "", "image/jpeg", new byte[] {});

    assertThrows(
        IllegalArgumentException.class, () -> tenantService.uploadTenantImage(emptyFile, 1L));
  }

  @Test
  void uploadTenantImage_WhenTenantNotFound_ThrowsIllegalArgumentException() {
    MultipartFile file =
        new MockMultipartFile("file", "photo.jpg", "image/jpeg", new byte[] {1, 2, 3});
    when(tenantDetailsRepository.findById(99L)).thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class, () -> tenantService.uploadTenantImage(file, 99L));
  }

  @Test
  void getTenantImages_WhenImagesExist_ReturnsListOfResponses() {
    TenantImage image1 = new TenantImage();
    image1.setId(1L);
    image1.setContentType("image/jpeg");
    TenantImage image2 = new TenantImage();
    image2.setId(2L);
    image2.setContentType("image/png");
    when(tenantImageRepository.findByTenantId(1L)).thenReturn(Arrays.asList(image1, image2));

    List<TenantImageResponse> responses = tenantService.getTenantImages(1L);

    assertEquals(2, responses.size());
    assertEquals("/api/files/tenants/image/1", responses.get(0).getUrl());
    assertEquals("/api/files/tenants/image/2", responses.get(1).getUrl());
  }

  @Test
  void getTenantImages_WhenNoImages_ReturnsEmptyList() {
    when(tenantImageRepository.findByTenantId(1L)).thenReturn(List.of());

    List<TenantImageResponse> responses = tenantService.getTenantImages(1L);

    assertTrue(responses.isEmpty());
  }

  @Test
  void getTenantImageData_WhenImageExists_ReturnsByteArray() {
    TenantImage image = new TenantImage();
    image.setImageData(new byte[] {10, 20, 30});
    when(tenantImageRepository.findById(1L)).thenReturn(Optional.of(image));

    byte[] data = tenantService.getTenantImageData(1L);

    assertArrayEquals(new byte[] {10, 20, 30}, data);
  }
}