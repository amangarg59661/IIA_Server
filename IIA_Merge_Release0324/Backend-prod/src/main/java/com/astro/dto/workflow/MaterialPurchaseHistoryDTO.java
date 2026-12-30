// package com.astro.dto.workflow;

// import lombok.AllArgsConstructor;
// import lombok.Data;
// import lombok.Getter;
// import lombok.NoArgsConstructor;
// import lombok.Setter;

// import java.math.BigDecimal;
// import java.time.LocalDateTime;
// import java.time.LocalDate;

// @Data
// @Getter
// @Setter
// @NoArgsConstructor
// @AllArgsConstructor
// public class MaterialPurchaseHistoryDTO {

//     private String poId;

//     private String indentId;

//     private String vendorName;

//     private String vendorId;

//     private BigDecimal quantity;

//     private BigDecimal rate;

//     private String currency;

//     private BigDecimal exchangeRate;

//     private LocalDateTime createdDate;

//     private String materialCode;

//     private String materialDescription;

//     private BigDecimal gst;

//     private BigDecimal totalPoMaterialPriceInInr;
//        private String indentorName;

//     private LocalDate deliveryDate;

//     private String warranty;
    


package com.astro.dto.workflow;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MaterialPurchaseHistoryDTO {

    private String poId;
    private String indentId;
    private String vendorName;
    private String vendorId;
    private BigDecimal quantity;
    private BigDecimal rate;
    private String currency;
    private BigDecimal exchangeRate;
    private LocalDateTime createdDate;
    private String materialCode;
    private String materialDescription;
    private BigDecimal gst;
    private BigDecimal totalPoMaterialPriceInInr;
    private String indentorName;
    private LocalDate deliveryDate;
    private String warranty;
    private String indentCreatorName;
private String indentStage;

    // Constructor required by Hibernate JPQL query (13 arguments)
    public MaterialPurchaseHistoryDTO(
            String poId,
            String indentId,
            String vendorName,
            String vendorId,
            BigDecimal quantity,
            BigDecimal rate,
            String currency,
            BigDecimal exchangeRate,
            LocalDateTime createdDate,
            String materialCode,
            String materialDescription,
            BigDecimal gst,
            BigDecimal totalPoMaterialPriceInInr) {

        this.poId = poId;
        this.indentId = indentId;
        this.vendorName = vendorName;
        this.vendorId = vendorId;
        this.quantity = quantity;
        this.rate = rate;
        this.currency = currency;
        this.exchangeRate = exchangeRate;
        this.createdDate = createdDate;
        this.materialCode = materialCode;
        this.materialDescription = materialDescription;
        this.gst = gst;
        this.totalPoMaterialPriceInInr = totalPoMaterialPriceInInr;
    }
}
