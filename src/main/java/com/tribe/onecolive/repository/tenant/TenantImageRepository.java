package com.tribe.onecolive.repository.tenant;

import com.tribe.onecolive.model.tenant.response.TenantImage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TenantImageRepository extends JpaRepository<TenantImage, Long> {

  List<TenantImage> findByTenantId(Long tenantId);

  List<TenantImage> findByUserId(Long userId);
}