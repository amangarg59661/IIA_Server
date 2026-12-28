package com.astro.repository.InventoryModule;

import com.astro.entity.InventoryModule.StoreReturnedAssetEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StoreReturnedAssetRepository extends JpaRepository<StoreReturnedAssetEntity, Long> {

    List<StoreReturnedAssetEntity> findByStatus(String status);

    List<StoreReturnedAssetEntity> findByStoreLocationIdAndStatus(String storeLocationId, String status);

    List<StoreReturnedAssetEntity> findByStoreLocationId(String storeLocationId);

    List<StoreReturnedAssetEntity> findByGtId(Long gtId);

    Optional<StoreReturnedAssetEntity> findByAssetIdAndSerialNoAndStatus(Integer assetId, String serialNo, String status);
}