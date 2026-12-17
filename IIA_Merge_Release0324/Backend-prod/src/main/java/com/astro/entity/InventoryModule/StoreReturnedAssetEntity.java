package com.astro.entity.InventoryModule;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.EntityListeners;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "store_returned_asset")
@EntityListeners(AuditingEntityListener.class)
public class StoreReturnedAssetEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "gt_id", nullable = false)
    private Long gtId;

    @Column(name = "gt_dtl_id")
    private Long gtDtlId;

    @Column(name = "asset_id", nullable = false)
    private Integer assetId;

    @Column(name = "asset_code", length = 200)
    private String assetCode;

    @Column(name = "asset_desc", length = 500)
    private String assetDesc;

    @Column(name = "serial_no", length = 100)
    private String serialNo;

    @Column(name = "sender_custodian_id", nullable = false)
    private Integer senderCustodianId;

    @Column(name = "store_location_id", nullable = false)
    private String storeLocationId;

    @Column(name = "store_locator_id")
    private Integer storeLocatorId;

    @Column(name = "quantity", nullable = false)
    private BigDecimal quantity;

    @Column(name = "unit_price")
    private BigDecimal unitPrice;

    @Column(name = "book_value")
    private BigDecimal bookValue;

    @Column(name = "depriciation_rate")
    private BigDecimal depriciationRate;

    @Column(name = "status", nullable = false, length = 50)
    private String status;

    @Column(name = "return_reason", length = 255)
    private String returnReason;

    @Column(name = "created_date", nullable = false, updatable = false)
    @CreatedDate
    private LocalDateTime createdDate;

    @Column(name = "created_by", length = 50)
    @CreatedBy
    private String createdBy;

    @Column(name = "updated_date")
    @LastModifiedDate
    private LocalDateTime updatedDate;

    @Column(name = "updated_by", length = 50)
    @LastModifiedBy
    private String updatedBy;
}