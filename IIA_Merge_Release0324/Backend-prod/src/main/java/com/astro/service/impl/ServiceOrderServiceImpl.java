package com.astro.service.impl;

import com.astro.constant.AppConstant;
import com.astro.dto.workflow.ProcurementDtos.IndentDto.IndentCreationResponseDTO;
import com.astro.dto.workflow.ProcurementDtos.SreviceOrderDto.*;
import com.astro.service.WorkflowService;
import org.springframework.transaction.annotation.Transactional;
import com.astro.dto.workflow.ProcurementDtos.TenderWithIndentResponseDTO;
import com.astro.dto.workflow.ProcurementDtos.purchaseOrder.ApprovedPoListReportDto;
import com.astro.dto.workflow.ProcurementDtos.purchaseOrder.PurchaseOrderAttributesResponseDTO;
import com.astro.dto.workflow.ProcurementDtos.purchaseOrder.pendingPoReportDto;
import com.astro.entity.ProcurementModule.*;
import com.astro.entity.ProjectMaster;
import java.time.LocalDateTime;
import com.astro.exception.BusinessException;
import com.astro.exception.ErrorDetails;
import com.astro.repository.ProcurementModule.IndentIdRepository;
import com.astro.repository.ProcurementModule.ServiceOrderRepository.ServiceOrderMaterialRepository;
import com.astro.repository.ProcurementModule.ServiceOrderRepository.ServiceOrderRepository;
import com.astro.repository.ProcurementModule.TenderRequestRepository;
import com.astro.repository.ProjectMasterRepository;
import com.astro.service.IndentCreationService;
import com.astro.service.ServiceOrderService;
import com.astro.service.TenderRequestService;
import com.astro.util.CommonUtils;
import com.astro.exception.InvalidInputException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.astro.repository.WorkflowTransitionRepository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Collections;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Lazy; // added by abhinav

@Service
public class ServiceOrderServiceImpl implements ServiceOrderService {

    @Autowired
    private com.astro.service.BudgetService budgetService;

    private final String basePath;

    public ServiceOrderServiceImpl(@Value("${filePath}") String bp) {
        this.basePath = bp + "/Tender";
    }

    @Autowired
    private ServiceOrderRepository serviceOrderRepository;
    @Autowired
    private WorkflowTransitionRepository workflowTransitionRepository;
    @Autowired
    private ServiceOrderMaterialRepository serviceOrderMaterialRepository;
    @Autowired
    private IndentCreationService indentCreationService;
    @Autowired
    @Lazy // added by abhinav
    private TenderRequestService tenderRequestService;
    @Autowired
    private IndentIdRepository indentIdRepository;
    @Autowired
private WorkflowService workflowService;
    @Autowired
    private TenderRequestRepository tenderRequestRepository;
    @Autowired
    private ProjectMasterRepository projectMasterRepository;
    @Transactional(rollbackFor = Exception.class)
    public ServiceOrderResponseDTO createServiceOrder(ServiceOrderRequestDTO serviceOrderRequestDTO) {
        // Check if the indentorId already exists
      /*  if (serviceOrderRepository.existsById(serviceOrderRequestDTO.getSoId())) {
            ErrorDetails errorDetails = new ErrorDetails(400, 1, "Duplicate Service Order ID", "SO ID " + serviceOrderRequestDTO.getSoId() + " already exists.");
            throw new InvalidInputException(errorDetails);
        }

       */
/*
        // Iterate over materialDetails and check if materialCode already exists
        for (ServiceOrderMaterialRequestDTO materialRequest : serviceOrderRequestDTO.getMaterials()) {
            if (serviceOrderMaterialRepository.existsById(materialRequest.getMaterialCode())) {
                ErrorDetails errorDetails = new ErrorDetails(400, 1, "Duplicate Material Code",
                        "Material Code " + materialRequest.getMaterialCode() + " already exists.");
                throw new InvalidInputException(errorDetails);
            }
        }

 */
        String tenderId = serviceOrderRequestDTO.getTenderId();
        String soId = generatePoId(tenderId);

        //  String soId = "SO" + System.currentTimeMillis();
        ServiceOrder serviceOrder = new ServiceOrder();
        // serviceOrder.setSoId(serviceOrderRequestDTO.getSoId());
        serviceOrder.setSoId(soId);
        serviceOrder.setSoVersion(1);
serviceOrder.setIsActive(true);
serviceOrder.setParentSoId(null);
        serviceOrder.setTenderId(serviceOrderRequestDTO.getTenderId());
        serviceOrder.setConsignesAddress(serviceOrderRequestDTO.getConsignesAddress());
        serviceOrder.setBillingAddress(serviceOrderRequestDTO.getBillingAddress());
        serviceOrder.setJobCompletionPeriod(serviceOrderRequestDTO.getJobCompletionPeriod());
        serviceOrder.setIfLdClauseApplicable(serviceOrderRequestDTO.getIfLdClauseApplicable());
        serviceOrder.setIncoTerms(serviceOrderRequestDTO.getIncoTerms());
        serviceOrder.setPaymentTerms(serviceOrderRequestDTO.getPaymentTerms());
        serviceOrder.setVendorName(serviceOrderRequestDTO.getVendorName());
        serviceOrder.setVendorAddress(serviceOrderRequestDTO.getVendorAddress());
        serviceOrder.setApplicablePBGToBeSubmitted(serviceOrderRequestDTO.getApplicablePBGToBeSubmitted());
        serviceOrder.setVendorsAccountNo(serviceOrderRequestDTO.getVendorsAccountNo());
        serviceOrder.setVendorsZRSCCode(serviceOrderRequestDTO.getVendorsZRSCCode());
        serviceOrder.setVendorSwiftCode(serviceOrderRequestDTO.getVendorSwiftCode());
        serviceOrder.setVendorType(serviceOrderRequestDTO.getVendorType());
        serviceOrder.setVendorsAccountName(serviceOrderRequestDTO.getVendorsAccountName());
        serviceOrder.setVendorId(serviceOrderRequestDTO.getVendorId());
        serviceOrder.setIndentId(serviceOrderRequestDTO.getIndentId());
        serviceOrder.setWarranty(serviceOrderRequestDTO.getWarranty());
        serviceOrder.setDeliveryPeriod(serviceOrderRequestDTO.getDeliveryPeriod());
        serviceOrder.setQuotationNumber(serviceOrderRequestDTO.getQuotationNumber());
        serviceOrder.setAdditionalTermsAndConditions(serviceOrderRequestDTO.getAdditionalTermsAndConditions());
        serviceOrder.setBuyBackAmount(serviceOrderRequestDTO.getBuyBackAmount());
        serviceOrder.setTransporterAndFreightForWarderDetails(serviceOrderRequestDTO.getTransporterAndFreightForWarderDetails());
        serviceOrder.setTypeOfSecurity(serviceOrderRequestDTO.getTypeOfSecurity());
        serviceOrder.setSecurityNumber(serviceOrderRequestDTO.getSecurityNumber());

        String deliveryDate = serviceOrderRequestDTO.getDeliveryDate();
        serviceOrder.setDeliveryDate(deliveryDate != null ? CommonUtils.convertStringToDateObject(deliveryDate) : null);
        String quotationDate = serviceOrderRequestDTO.getQuotationDate();
        serviceOrder.setQuotationDate(quotationDate != null ? CommonUtils.convertStringToDateObject(quotationDate) : null);
        String securityDate = serviceOrderRequestDTO.getSecurityDate();
        serviceOrder.setSecurityDate(securityDate != null ? CommonUtils.convertStringToDateObject(securityDate) : null);
        String expiryDate = serviceOrderRequestDTO.getExpiryDate();
        serviceOrder.setExpiryDate(expiryDate != null ? CommonUtils.convertStringToDateObject(expiryDate) : null);

        if (serviceOrderRequestDTO.getComparativeStatementFileName() != null && !serviceOrderRequestDTO.getComparativeStatementFileName().isEmpty())
            serviceOrder.setComparativeStatementFileName(saveBase64Files(serviceOrderRequestDTO.getComparativeStatementFileName(), basePath));
        if (serviceOrderRequestDTO.getGemContractFileName() != null && !serviceOrderRequestDTO.getGemContractFileName().isEmpty())
            serviceOrder.setGemContractUpload(saveBase64Files(serviceOrderRequestDTO.getGemContractFileName(), basePath));

        String Date = serviceOrderRequestDTO.getStartDateAmc();
        if (Date != null) {
            serviceOrder.setStartDateAmc(CommonUtils.convertStringToDateObject(Date));
        } else {
            serviceOrder.setStartDateAmc(null);
        }
        String endDate = serviceOrderRequestDTO.getEndDateAmc();
        if (endDate != null) {
            serviceOrder.setEndDateAmc(CommonUtils.convertStringToDateObject(endDate));
        } else {
            serviceOrder.setEndDateAmc(null);
        }

        serviceOrder.setProjectName(serviceOrderRequestDTO.getProjectName());
        serviceOrder.setCreatedBy(serviceOrderRequestDTO.getCreatedBy());
        serviceOrder.setUpdatedBy(serviceOrderRequestDTO.getUpdatedBy());
        List<ServiceOrderMaterial> serviceOrderMaterials = serviceOrderRequestDTO.getMaterials().stream()
                .map(dto -> {
                    ServiceOrderMaterial material = new ServiceOrderMaterial();
                    material.setJobCode(dto.getJobCode());
                    // material.setSoId(serviceOrderRequestDTO.getSoId());
                    material.setSoId(soId);
                    material.setJobDescription(dto.getJobDescription());
                    material.setQuantity(dto.getQuantity());
                    material.setRate(dto.getRate());
                    material.setExchangeRate(dto.getExchangeRate());
                    material.setCurrency(dto.getCurrency());
                    material.setGst(dto.getGst());
                    material.setDuties(dto.getDuties());
                    material.setBudgetCode(dto.getBudgetCode());
                    material.setServiceOrder(serviceOrder);
                    return material;
                })
                .collect(Collectors.toList());


        serviceOrder.setMaterials(serviceOrderMaterials);
        // Calculate total value of SO
BigDecimal totalValue = serviceOrderMaterials.stream()
        .map(m -> {
            BigDecimal qty = m.getQuantity() != null ? m.getQuantity() : BigDecimal.ZERO;
            BigDecimal rate = m.getRate() != null ? m.getRate() : BigDecimal.ZERO;
            return qty.multiply(rate);
        })
        .reduce(BigDecimal.ZERO, BigDecimal::add);
serviceOrder.setTotalValueOfSo(totalValue);
        budgetService.checkBudgetForSo(soId, tenderId, serviceOrderMaterials);
        serviceOrderRepository.save(serviceOrder);
        workflowService.initiateWorkflow(serviceOrder.getSoId(), "SO Workflow", serviceOrderRequestDTO.getCreatedBy());
        return mapToResponseDTO(serviceOrder);
    }

    public String generatePoId(String tenderId) {
        String numericPart = tenderId.replaceAll("\\D+", "");
        return "SO" + numericPart;
    }

    public String saveBase64Files(List<String> base64Files, String basePath) {
        try {
            List<String> fileNames = new ArrayList<>();
            for (String base64File : base64Files) {
                String fileName = CommonUtils.saveBase64Image(base64File, basePath);
                fileNames.add(fileName);
            }
            return String.join(",", fileNames);
        } catch (Exception e) {
            throw new InvalidInputException(new ErrorDetails(
                    AppConstant.FILE_UPLOAD_ERROR,
                    AppConstant.USER_INVALID_INPUT,
                    AppConstant.ERROR_TYPE_CORRUPTED,
                    "Error while uploading files."));
        }
    }
@Transactional(rollbackFor = Exception.class)
public ServiceOrderResponseDTO updateServiceOrder(String soId, ServiceOrderRequestDTO dto) {

    // 1. Load existing active SO
    ServiceOrder old = serviceOrderRepository.findById(soId)
            .orElseThrow(() -> new BusinessException(new ErrorDetails(
                    AppConstant.ERROR_CODE_RESOURCE, AppConstant.ERROR_TYPE_CODE_RESOURCE,
                    AppConstant.ERROR_TYPE_VALIDATION, "Service order not found for the provided SO ID.")));

    // 2. Guard: only original creator can edit
    if (!old.getCreatedBy().equals(dto.getCreatedBy())) {
        throw new BusinessException(new ErrorDetails(
                AppConstant.ERROR_TYPE_CODE_VALIDATION, AppConstant.ERROR_TYPE_CODE_VALIDATION,
                AppConstant.ERROR_TYPE_VALIDATION, "Only the original SO Creator can edit this Service Order."));
    }

    // 3. Deactivate old version
    old.setIsActive(false);
    serviceOrderRepository.save(old);

    // 4. Supersede old version's pending workflow transitions
    List<com.astro.entity.WorkflowTransition> pendingTransitions =
            workflowTransitionRepository.findPendingTransitionsByRequestId(old.getSoId());
    for (com.astro.entity.WorkflowTransition wt : pendingTransitions) {
        wt.setStatus("SUPERSEDED");
        wt.setNextAction(null);
        // wt.setRemarks("Superseded by new version: " + extractBaseSoId(old.getSoId())
        //         + "/" + (old.getSoVersion() + 1));
        workflowTransitionRepository.save(wt);
    }

    // 5. Compute new SO ID e.g. SO1001 -> SO1001/2, SO1001/2 -> SO1001/3
    String baseId = extractBaseSoId(old.getSoId());
    int newVersion = old.getSoVersion() + 1;
    String newSoId = baseId + "/" + newVersion;

    // 6. Build new ServiceOrder (copy-new pattern)
    ServiceOrder newSO = new ServiceOrder();
    newSO.setSoId(newSoId);
    newSO.setSoVersion(newVersion);
    newSO.setIsActive(true);
    newSO.setParentSoId(old.getSoId());
    newSO.setCreatedBy(old.getCreatedBy());
    newSO.setUpdatedBy(dto.getUpdatedBy());
    newSO.setCreatedDate(old.getCreatedDate());
    newSO.setUpdatedDate(java.time.LocalDateTime.now());

    // Copy all fields from request
    newSO.setTenderId(dto.getTenderId());
    newSO.setConsignesAddress(dto.getConsignesAddress());
    newSO.setBillingAddress(dto.getBillingAddress());
    newSO.setJobCompletionPeriod(dto.getJobCompletionPeriod());
    newSO.setIfLdClauseApplicable(dto.getIfLdClauseApplicable());
    newSO.setIncoTerms(dto.getIncoTerms());
    newSO.setPaymentTerms(dto.getPaymentTerms());
    newSO.setVendorName(dto.getVendorName());
    newSO.setVendorAddress(dto.getVendorAddress());
    newSO.setApplicablePBGToBeSubmitted(dto.getApplicablePBGToBeSubmitted());
    newSO.setVendorsAccountNo(dto.getVendorsAccountNo());
    newSO.setVendorsZRSCCode(dto.getVendorsZRSCCode());
    newSO.setVendorSwiftCode(dto.getVendorSwiftCode());
    newSO.setVendorType(dto.getVendorType());
    newSO.setVendorsAccountName(dto.getVendorsAccountName());
    newSO.setVendorId(dto.getVendorId());
    newSO.setProjectName(dto.getProjectName());
    newSO.setIndentId(dto.getIndentId());
    newSO.setWarranty(dto.getWarranty());
    newSO.setDeliveryPeriod(dto.getDeliveryPeriod());
    newSO.setQuotationNumber(dto.getQuotationNumber());
    newSO.setAdditionalTermsAndConditions(dto.getAdditionalTermsAndConditions());
    newSO.setBuyBackAmount(dto.getBuyBackAmount());
    newSO.setTransporterAndFreightForWarderDetails(dto.getTransporterAndFreightForWarderDetails());
    newSO.setTypeOfSecurity(dto.getTypeOfSecurity());
    newSO.setSecurityNumber(dto.getSecurityNumber());

    String deliveryDate = dto.getDeliveryDate();
    newSO.setDeliveryDate(deliveryDate != null ? CommonUtils.convertStringToDateObject(deliveryDate) : null);
    String quotationDate = dto.getQuotationDate();
    newSO.setQuotationDate(quotationDate != null ? CommonUtils.convertStringToDateObject(quotationDate) : null);
    String securityDateStr = dto.getSecurityDate();
    newSO.setSecurityDate(securityDateStr != null ? CommonUtils.convertStringToDateObject(securityDateStr) : null);
    String expiryDateStr = dto.getExpiryDate();
    newSO.setExpiryDate(expiryDateStr != null ? CommonUtils.convertStringToDateObject(expiryDateStr) : null);

    if (dto.getComparativeStatementFileName() != null && !dto.getComparativeStatementFileName().isEmpty())
        newSO.setComparativeStatementFileName(saveBase64Files(dto.getComparativeStatementFileName(), basePath));
    if (dto.getGemContractFileName() != null && !dto.getGemContractFileName().isEmpty())
        newSO.setGemContractUpload(saveBase64Files(dto.getGemContractFileName(), basePath));

    String startDate = dto.getStartDateAmc();
    newSO.setStartDateAmc(startDate != null ? CommonUtils.convertStringToDateObject(startDate) : null);

    String endDate = dto.getEndDateAmc();
    newSO.setEndDateAmc(endDate != null ? CommonUtils.convertStringToDateObject(endDate) : null);

    // 7. Build new materials
    List<ServiceOrderMaterial> newMaterials = dto.getMaterials().stream()
            .map(matDto -> {
                ServiceOrderMaterial material = new ServiceOrderMaterial();
                material.setJobCode(matDto.getJobCode());
                material.setSoId(newSoId);
                material.setJobDescription(matDto.getJobDescription());
                material.setQuantity(matDto.getQuantity());
                material.setRate(matDto.getRate());
                material.setExchangeRate(matDto.getExchangeRate());
                material.setCurrency(matDto.getCurrency());
                material.setGst(matDto.getGst());
                material.setDuties(matDto.getDuties());
                material.setBudgetCode(matDto.getBudgetCode());
                material.setServiceOrder(newSO);
                return material;
            }).collect(Collectors.toList());

    newSO.setMaterials(newMaterials);

    // Calculate total value
    BigDecimal totalValue = newMaterials.stream()
            .map(m -> {
                BigDecimal qty = m.getQuantity() != null ? m.getQuantity() : BigDecimal.ZERO;
                BigDecimal rate = m.getRate() != null ? m.getRate() : BigDecimal.ZERO;
                return qty.multiply(rate);
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    newSO.setTotalValueOfSo(totalValue);
 budgetService.checkBudgetForSo(newSoId, newSO.getTenderId(), newMaterials);
    // 8. Save new version
    serviceOrderRepository.save(newSO);
workflowService.initiateWorkflow(newSO.getSoId(), "SO Workflow", dto.getCreatedBy());
    return mapToResponseDTO(newSO);
}

@Override
public List<ServiceOrderResponseDTO> getSoVersionHistory(String soId) {
    String baseId = extractBaseSoId(soId);
    return serviceOrderRepository.findAllVersionsByBaseId(baseId)
            .stream()
            .map(this::mapToResponseDTO)
            .collect(Collectors.toList());
}
    // public ServiceOrderResponseDTO updateServiceOrder(String soId, ServiceOrderRequestDTO serviceOrderRequestDTO) {
    //     ServiceOrder existingServiceOrder = serviceOrderRepository.findById(soId)
    //             .orElseThrow(() -> new BusinessException(
    //                     new ErrorDetails(
    //                             AppConstant.ERROR_CODE_RESOURCE,
    //                             AppConstant.ERROR_TYPE_CODE_RESOURCE,
    //                             AppConstant.ERROR_TYPE_VALIDATION,
    //                             "Service order not found for the provided SO ID.")
    //             ));
    //     existingServiceOrder.setTenderId(serviceOrderRequestDTO.getTenderId());
    //     existingServiceOrder.setConsignesAddress(serviceOrderRequestDTO.getConsignesAddress());
    //     existingServiceOrder.setBillingAddress(serviceOrderRequestDTO.getBillingAddress());
    //     existingServiceOrder.setJobCompletionPeriod(serviceOrderRequestDTO.getJobCompletionPeriod());
    //     existingServiceOrder.setIfLdClauseApplicable(serviceOrderRequestDTO.getIfLdClauseApplicable());
    //     existingServiceOrder.setIncoTerms(serviceOrderRequestDTO.getIncoTerms());
    //     existingServiceOrder.setPaymentTerms(serviceOrderRequestDTO.getPaymentTerms());
    //     existingServiceOrder.setVendorName(serviceOrderRequestDTO.getVendorName());
    //     existingServiceOrder.setVendorAddress(serviceOrderRequestDTO.getVendorAddress());
    //     existingServiceOrder.setApplicablePBGToBeSubmitted(serviceOrderRequestDTO.getApplicablePBGToBeSubmitted());
    //     existingServiceOrder.setVendorsAccountNo(serviceOrderRequestDTO.getVendorsAccountNo());
    //     existingServiceOrder.setVendorsZRSCCode(serviceOrderRequestDTO.getVendorsZRSCCode());
    //     existingServiceOrder.setVendorsAccountName(serviceOrderRequestDTO.getVendorsAccountName());
    //     existingServiceOrder.setProjectName(serviceOrderRequestDTO.getProjectName());
    //     existingServiceOrder.setVendorId(serviceOrderRequestDTO.getVendorId());
    //     //  existingServiceOrder.setTotalValueOfSo(serviceOrderRequestDTO.getTotalValueOfSo());

    //     existingServiceOrder.setUpdatedBy(serviceOrderRequestDTO.getUpdatedBy());
    //     existingServiceOrder.setCreatedBy(serviceOrderRequestDTO.getCreatedBy());
    //     // Update attributes
    //     List<ServiceOrderMaterial> existingAttributes = existingServiceOrder.getMaterials();

    //     // Remove orphaned attributes manually
    //     existingAttributes.clear();
    //     List<ServiceOrderMaterial> updatedMaterials = serviceOrderRequestDTO.getMaterials().stream()
    //             .map(dto -> {
    //                 ServiceOrderMaterial material = new ServiceOrderMaterial();
    //                 material.setMaterialCode(dto.getMaterialCode());
    //                 material.setSoId(existingServiceOrder.getSoId());
    //                 material.setMaterialDescription(dto.getMaterialDescription());
    //                 material.setQuantity(dto.getQuantity());
    //                 material.setRate(dto.getRate());
    //                 material.setExchangeRate(dto.getExchangeRate());
    //                 material.setCurrency(dto.getCurrency());
    //                 material.setGst(dto.getGst());
    //                 material.setDuties(dto.getDuties());
    //                 material.setBudgetCode(dto.getBudgetCode());
    //                 material.setServiceOrder(existingServiceOrder);
    //                 return material;
    //             })
    //             .collect(Collectors.toList());


    //     //  existingServiceOrder.setMaterials(updatedMaterials);
    //     //  serviceOrderRepository.save(existingServiceOrder);
    //     existingAttributes.addAll(updatedMaterials);
    //     serviceOrderRepository.save(existingServiceOrder);

    //     return mapToResponseDTO(existingServiceOrder);
    // }

    // ── MULTI-FACTOR SEARCH (mirrors PO search) ─────────────────────
    public List<ServiceOrderResponseDTO> searchServiceOrders(String type, String value) {
        List<ServiceOrder> results;
        if (type == null || value == null) {
            return Collections.emptyList();
        }
        switch (type.trim().toUpperCase()) {
            case "SO ID":
            case "SO_ID":
                results = serviceOrderRepository.findBySoIdContainingIgnoreCase(value);
                break;
            case "VENDOR NAME":
            case "VENDOR":
                results = serviceOrderRepository.findByVendorNameContainingIgnoreCase(value);
                break;
            case "TENDER ID":
            case "TENDER_ID":
                results = serviceOrderRepository.findByTenderIdContainingIgnoreCase(value);
                break;
            case "DATE":
                try {
                    LocalDate date = LocalDate.parse(value.trim());
                    results = serviceOrderRepository.findByCreatedDateBetween(
                            date.atStartOfDay(), date.plusDays(1).atStartOfDay());
                } catch (Exception e) {
                    throw new BusinessException(
                            new ErrorDetails(
                                    AppConstant.ERROR_CODE_RESOURCE,
                                    AppConstant.ERROR_TYPE_CODE_RESOURCE,
                                    AppConstant.ERROR_TYPE_RESOURCE,
                                    "Invalid date format. Expected yyyy-MM-dd."));
                }
                break;
            default:
                results = Collections.emptyList();
        }
        return results.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

   

    public List<ServiceOrderResponseDTO> getAllServiceOrders() {
        List<ServiceOrder> serviceOrders = serviceOrderRepository.findAll();
        return serviceOrders.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    public soWithTenderAndIndentResponseDTO getServiceOrderById(String soId) {
        ServiceOrder serviceOrder = serviceOrderRepository.findById(soId)
                .orElseThrow(() -> new BusinessException(
                        new ErrorDetails(
                                AppConstant.ERROR_CODE_RESOURCE,
                                AppConstant.ERROR_TYPE_CODE_RESOURCE,
                                AppConstant.ERROR_TYPE_RESOURCE,
                                "service order not found for the provided soId.")
                ));
        // Fetch related Tender & Indent
        TenderWithIndentResponseDTO tenderWithIndent = tenderRequestService.getTenderRequestById(serviceOrder.getTenderId());
        soWithTenderAndIndentResponseDTO response = new soWithTenderAndIndentResponseDTO();

        response.setSoId(serviceOrder.getSoId());
        response.setTenderId(serviceOrder.getTenderId());
        response.setConsignesAddress(serviceOrder.getConsignesAddress());
        response.setBillingAddress(serviceOrder.getBillingAddress());
        response.setJobCompletionPeriod(serviceOrder.getJobCompletionPeriod());
        response.setIfLdClauseApplicable(serviceOrder.getIfLdClauseApplicable());
        response.setIncoTerms(serviceOrder.getIncoTerms());
        response.setPaymentTerms(serviceOrder.getPaymentTerms());
        response.setVendorName(serviceOrder.getVendorName());
        response.setVendorAddress(serviceOrder.getVendorAddress());
        response.setApplicablePBGToBeSubmitted(serviceOrder.getApplicablePBGToBeSubmitted());
        response.setVendorsAccountNo(serviceOrder.getVendorsAccountNo());
        response.setVendorsZRSCCode(serviceOrder.getVendorsZRSCCode());
        response.setVendorSwiftCode(serviceOrder.getVendorSwiftCode());
        response.setVendorType(serviceOrder.getVendorType());
        response.setVendorsAccountName(serviceOrder.getVendorsAccountName());
        // response.setTotalValueOfSo(ServiceOrder.getTotalValueOfSo());
        //response.setProjectName(serviceOrder.getProjectName());
        response.setCreatedBy(serviceOrder.getCreatedBy());
        response.setUpdatedBy(serviceOrder.getUpdatedBy());
        response.setCreatedDate(serviceOrder.getCreatedDate());
        response.setUpdatedDate(serviceOrder.getUpdatedDate());
        response.setTotalValueOfSo(tenderWithIndent.getTotalTenderValue());
        response.setVendorId(serviceOrder.getVendorId());
        response.setIndentId(serviceOrder.getIndentId());
        response.setWarranty(serviceOrder.getWarranty());
        response.setDeliveryPeriod(serviceOrder.getDeliveryPeriod());
        response.setDeliveryDate(CommonUtils.convertDateToString(serviceOrder.getDeliveryDate()));
        response.setQuotationNumber(serviceOrder.getQuotationNumber());
        response.setQuotationDate(CommonUtils.convertDateToString(serviceOrder.getQuotationDate()));
        response.setAdditionalTermsAndConditions(serviceOrder.getAdditionalTermsAndConditions());
        response.setBuyBackAmount(serviceOrder.getBuyBackAmount());
        response.setTransporterAndFreightForWarderDetails(serviceOrder.getTransporterAndFreightForWarderDetails());
        response.setComparativeStatementFileName(serviceOrder.getComparativeStatementFileName());
        response.setGemContractFileName(serviceOrder.getGemContractUpload() != null
                ? Arrays.asList(serviceOrder.getGemContractUpload().split(",")) : null);
        response.setTypeOfSecurity(serviceOrder.getTypeOfSecurity());
        response.setSecurityNumber(serviceOrder.getSecurityNumber());
        response.setSecurityDate(CommonUtils.convertDateToString(serviceOrder.getSecurityDate()));
        response.setExpiryDate(CommonUtils.convertDateToString(serviceOrder.getExpiryDate()));
        response.setStartDateAmc(CommonUtils.convertDateToString(serviceOrder.getStartDateAmc()));
        response.setEndDateAmc(CommonUtils.convertDateToString(serviceOrder.getEndDateAmc()));
        response.setIsActive(serviceOrder.getIsActive());
        response.setSoVersion(serviceOrder.getSoVersion());
        response.setParentSoId(serviceOrder.getParentSoId());
        response.setCurrentStatus(serviceOrder.getCurrentStatus());
        response.setMaterials(serviceOrder.getMaterials().stream()
                .map(dto -> {
                    ServiceOrderMaterialResponseDTO material = new ServiceOrderMaterialResponseDTO();
                    // material.setMaterialCode(dto.getMaterialCode());
                    material.setJobCode(dto.getJobCode());
                    material.setJobDescription(dto.getJobDescription());
                    material.setQuantity(dto.getQuantity());
                    material.setRate(dto.getRate());
                    material.setExchangeRate(dto.getExchangeRate());
                    material.setCurrency(dto.getCurrency());
                    material.setGst(dto.getGst());
                    material.setDuties(dto.getDuties());
                    material.setBudgetCode(dto.getBudgetCode()); // Associate with PurchaseOrder
                    return material;
                })
                .collect(Collectors.toList()));
        response.setTenderDetails(tenderWithIndent);
        String projectName = tenderWithIndent.getIndentResponseDTO()
                .stream()
                .findFirst()
                .map(IndentCreationResponseDTO::getProjectName)
                .orElse(null);
        BigDecimal projectLimit = tenderWithIndent.getIndentResponseDTO()
                .stream()
                .findFirst()
                .map(IndentCreationResponseDTO::getProjectLimit)
                .orElse(null);
        response.setProjectName(projectName);
        response.setProjectLimit(projectLimit);
        return response;
    }

    public void deleteServiceOrder(String soId) {

        ServiceOrder serviceOrder = serviceOrderRepository.findById(soId)
                .orElseThrow(() -> new BusinessException(
                        new ErrorDetails(
                                AppConstant.ERROR_CODE_RESOURCE,
                                AppConstant.ERROR_TYPE_CODE_RESOURCE,
                                AppConstant.ERROR_TYPE_RESOURCE,
                                "service order not found for the provided ID."
                        )
                ));
        try {
            serviceOrderRepository.delete(serviceOrder);
        } catch (Exception ex) {
            throw new BusinessException(
                    new ErrorDetails(
                            AppConstant.INTER_SERVER_ERROR,
                            AppConstant.ERROR_TYPE_CODE_INTERNAL,
                            AppConstant.ERROR_TYPE_ERROR,
                            "An error occurred while deleting the  so."
                    ),
                    ex
            );
        }

    }


    // ── DRAFT LIFECYCLE ──────────────────────────────────────────────

    @Override
    public ServiceOrderResponseDTO saveSoDraft(ServiceOrderRequestDTO dto) {
        ServiceOrder draft = new ServiceOrder();

        String tenderId = dto.getTenderId();
        String soId;
        if (tenderId != null && !tenderId.isBlank()) {
            String base = generatePoId(tenderId);
            soId = serviceOrderRepository.existsById(base) ? base + "D" : base;
        } else {
            soId = "SO" + (System.currentTimeMillis() % 1000000);
        }

        draft.setSoId(soId);
        draft.setSoVersion(1);
        draft.setIsActive(true);
        draft.setParentSoId(null);
        draft.setCurrentStatus("DRAFT");

        draft.setTenderId(tenderId);
        draft.setConsignesAddress(dto.getConsignesAddress());
        draft.setBillingAddress(dto.getBillingAddress());
        draft.setJobCompletionPeriod(dto.getJobCompletionPeriod());
        draft.setIfLdClauseApplicable(dto.getIfLdClauseApplicable());
        draft.setIncoTerms(dto.getIncoTerms());
        draft.setPaymentTerms(dto.getPaymentTerms());
        draft.setVendorName(dto.getVendorName());
        draft.setVendorAddress(dto.getVendorAddress());
        draft.setApplicablePBGToBeSubmitted(dto.getApplicablePBGToBeSubmitted());
        draft.setVendorsAccountNo(dto.getVendorsAccountNo());
        draft.setVendorsZRSCCode(dto.getVendorsZRSCCode());
        draft.setVendorSwiftCode(dto.getVendorSwiftCode());
        draft.setVendorType(dto.getVendorType());
        draft.setVendorsAccountName(dto.getVendorsAccountName());
        draft.setVendorId(dto.getVendorId());
        draft.setProjectName(dto.getProjectName());
        draft.setIndentId(dto.getIndentId());
        draft.setWarranty(dto.getWarranty());
        draft.setDeliveryPeriod(dto.getDeliveryPeriod());
        draft.setQuotationNumber(dto.getQuotationNumber());
        draft.setAdditionalTermsAndConditions(dto.getAdditionalTermsAndConditions());
        draft.setBuyBackAmount(dto.getBuyBackAmount());
        draft.setTransporterAndFreightForWarderDetails(dto.getTransporterAndFreightForWarderDetails());
        draft.setTypeOfSecurity(dto.getTypeOfSecurity());
        draft.setSecurityNumber(dto.getSecurityNumber());
        draft.setCreatedBy(dto.getCreatedBy());
        draft.setUpdatedBy(dto.getUpdatedBy());

        String startDate = dto.getStartDateAmc();
        draft.setStartDateAmc(startDate != null ? CommonUtils.convertStringToDateObject(startDate) : null);
        String endDate = dto.getEndDateAmc();
        draft.setEndDateAmc(endDate != null ? CommonUtils.convertStringToDateObject(endDate) : null);
        String deliveryDate = dto.getDeliveryDate();
        draft.setDeliveryDate(deliveryDate != null ? CommonUtils.convertStringToDateObject(deliveryDate) : null);
        String quotationDate = dto.getQuotationDate();
        draft.setQuotationDate(quotationDate != null ? CommonUtils.convertStringToDateObject(quotationDate) : null);
        String securityDate = dto.getSecurityDate();
        draft.setSecurityDate(securityDate != null ? CommonUtils.convertStringToDateObject(securityDate) : null);
        String expiryDate = dto.getExpiryDate();
        draft.setExpiryDate(expiryDate != null ? CommonUtils.convertStringToDateObject(expiryDate) : null);

        if (dto.getComparativeStatementFileName() != null && !dto.getComparativeStatementFileName().isEmpty())
            draft.setComparativeStatementFileName(saveBase64Files(dto.getComparativeStatementFileName(), basePath));
        if (dto.getGemContractFileName() != null && !dto.getGemContractFileName().isEmpty())
            draft.setGemContractUpload(saveBase64Files(dto.getGemContractFileName(), basePath));

        List<ServiceOrderMaterial> materials = dto.getMaterials() == null
                ? Collections.emptyList()
                : dto.getMaterials().stream().map(m -> {
                    ServiceOrderMaterial mat = new ServiceOrderMaterial();
                    mat.setJobCode(m.getJobCode());
                    mat.setSoId(soId);
                    mat.setJobDescription(m.getJobDescription());
                    mat.setQuantity(m.getQuantity());
                    mat.setRate(m.getRate());
                    mat.setExchangeRate(m.getExchangeRate());
                    mat.setCurrency(m.getCurrency());
                    mat.setGst(m.getGst());
                    mat.setDuties(m.getDuties());
                    mat.setBudgetCode(m.getBudgetCode());
                    mat.setServiceOrder(draft);
                    return mat;
                }).collect(Collectors.toList());

        draft.setMaterials(materials);

        BigDecimal totalValue = materials.stream()
                .map(m -> {
                    BigDecimal qty = m.getQuantity() != null ? m.getQuantity() : BigDecimal.ZERO;
                    BigDecimal rate = m.getRate() != null ? m.getRate() : BigDecimal.ZERO;
                    return qty.multiply(rate);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        draft.setTotalValueOfSo(totalValue);

        serviceOrderRepository.save(draft);
        return mapToResponseDTO(draft);
    }

    @Override
    public ServiceOrderResponseDTO updateSoDraft(String soId, ServiceOrderRequestDTO dto) {
        ServiceOrder existing = serviceOrderRepository.findById(soId)
                .orElseThrow(() -> new BusinessException(new ErrorDetails(
                        AppConstant.ERROR_CODE_RESOURCE, AppConstant.ERROR_TYPE_CODE_RESOURCE,
                        AppConstant.ERROR_TYPE_VALIDATION, "Draft Service Order not found: " + soId)));

        if (!"DRAFT".equals(existing.getCurrentStatus()))
            throw new BusinessException(new ErrorDetails(
                    AppConstant.ERROR_TYPE_CODE_VALIDATION, AppConstant.ERROR_TYPE_CODE_VALIDATION,
                    AppConstant.ERROR_TYPE_VALIDATION,
                    "Only DRAFT SOs can be updated via this endpoint. Current status: " + existing.getCurrentStatus()));

        if (!existing.getCreatedBy().equals(dto.getCreatedBy()))
            throw new BusinessException(new ErrorDetails(
                    AppConstant.ERROR_TYPE_CODE_VALIDATION, AppConstant.ERROR_TYPE_CODE_VALIDATION,
                    AppConstant.ERROR_TYPE_VALIDATION, "Only the original creator can update this draft."));

        existing.setTenderId(dto.getTenderId());
        existing.setConsignesAddress(dto.getConsignesAddress());
        existing.setBillingAddress(dto.getBillingAddress());
        existing.setJobCompletionPeriod(dto.getJobCompletionPeriod());
        existing.setIfLdClauseApplicable(dto.getIfLdClauseApplicable());
        existing.setIncoTerms(dto.getIncoTerms());
        existing.setPaymentTerms(dto.getPaymentTerms());
        existing.setVendorName(dto.getVendorName());
        existing.setVendorAddress(dto.getVendorAddress());
        existing.setApplicablePBGToBeSubmitted(dto.getApplicablePBGToBeSubmitted());
        existing.setVendorsAccountNo(dto.getVendorsAccountNo());
        existing.setVendorsZRSCCode(dto.getVendorsZRSCCode());
        existing.setVendorSwiftCode(dto.getVendorSwiftCode());
        existing.setVendorType(dto.getVendorType());
        existing.setVendorsAccountName(dto.getVendorsAccountName());
        existing.setVendorId(dto.getVendorId());
        existing.setProjectName(dto.getProjectName());
        existing.setIndentId(dto.getIndentId());
        existing.setWarranty(dto.getWarranty());
        existing.setDeliveryPeriod(dto.getDeliveryPeriod());
        existing.setQuotationNumber(dto.getQuotationNumber());
        existing.setAdditionalTermsAndConditions(dto.getAdditionalTermsAndConditions());
        existing.setBuyBackAmount(dto.getBuyBackAmount());
        existing.setTransporterAndFreightForWarderDetails(dto.getTransporterAndFreightForWarderDetails());
        existing.setTypeOfSecurity(dto.getTypeOfSecurity());
        existing.setSecurityNumber(dto.getSecurityNumber());
        existing.setUpdatedBy(dto.getUpdatedBy());

        String startDate = dto.getStartDateAmc();
        existing.setStartDateAmc(startDate != null ? CommonUtils.convertStringToDateObject(startDate) : null);
        String endDate = dto.getEndDateAmc();
        existing.setEndDateAmc(endDate != null ? CommonUtils.convertStringToDateObject(endDate) : null);
        String deliveryDate = dto.getDeliveryDate();
        existing.setDeliveryDate(deliveryDate != null ? CommonUtils.convertStringToDateObject(deliveryDate) : null);
        String quotationDate = dto.getQuotationDate();
        existing.setQuotationDate(quotationDate != null ? CommonUtils.convertStringToDateObject(quotationDate) : null);
        String securityDate = dto.getSecurityDate();
        existing.setSecurityDate(securityDate != null ? CommonUtils.convertStringToDateObject(securityDate) : null);
        String expiryDate = dto.getExpiryDate();
        existing.setExpiryDate(expiryDate != null ? CommonUtils.convertStringToDateObject(expiryDate) : null);

        if (dto.getComparativeStatementFileName() != null && !dto.getComparativeStatementFileName().isEmpty())
            existing.setComparativeStatementFileName(saveBase64Files(dto.getComparativeStatementFileName(), basePath));
        if (dto.getGemContractFileName() != null && !dto.getGemContractFileName().isEmpty())
            existing.setGemContractUpload(saveBase64Files(dto.getGemContractFileName(), basePath));

        existing.getMaterials().clear();
        List<ServiceOrderMaterial> newMaterials = dto.getMaterials() == null
                ? Collections.emptyList()
                : dto.getMaterials().stream().map(m -> {
                    ServiceOrderMaterial mat = new ServiceOrderMaterial();
                    // mat.setMaterialCode(m.getMaterialCode());
                    mat.setJobCode(m.getJobCode());
                    mat.setSoId(soId);
                    mat.setJobDescription(m.getJobDescription());
                    mat.setQuantity(m.getQuantity());
                    mat.setRate(m.getRate());
                    mat.setExchangeRate(m.getExchangeRate());
                    mat.setCurrency(m.getCurrency());
                    mat.setGst(m.getGst());
                    mat.setDuties(m.getDuties());
                    mat.setBudgetCode(m.getBudgetCode());
                    mat.setServiceOrder(existing);
                    return mat;
                }).collect(Collectors.toList());

        existing.getMaterials().addAll(newMaterials);

        BigDecimal totalValue = newMaterials.stream()
                .map(m -> {
                    BigDecimal qty = m.getQuantity() != null ? m.getQuantity() : BigDecimal.ZERO;
                    BigDecimal rate = m.getRate() != null ? m.getRate() : BigDecimal.ZERO;
                    return qty.multiply(rate);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        existing.setTotalValueOfSo(totalValue);

        serviceOrderRepository.save(existing);
        return mapToResponseDTO(existing);
    }

    @Override
    public ServiceOrderResponseDTO submitSoDraft(String soId, ServiceOrderRequestDTO dto) {
        ServiceOrder existing = serviceOrderRepository.findById(soId)
                .orElseThrow(() -> new BusinessException(new ErrorDetails(
                        AppConstant.ERROR_CODE_RESOURCE, AppConstant.ERROR_TYPE_CODE_RESOURCE,
                        AppConstant.ERROR_TYPE_VALIDATION, "Draft Service Order not found: " + soId)));

        if (!"DRAFT".equals(existing.getCurrentStatus()))
            throw new BusinessException(new ErrorDetails(
                    AppConstant.ERROR_TYPE_CODE_VALIDATION, AppConstant.ERROR_TYPE_CODE_VALIDATION,
                    AppConstant.ERROR_TYPE_VALIDATION,
                    "Only DRAFT SOs can be submitted via this endpoint. Current status: " + existing.getCurrentStatus()));

        if (dto.getTenderId() == null || dto.getTenderId().isBlank())
            throw new BusinessException(new ErrorDetails(
                    AppConstant.ERROR_TYPE_CODE_VALIDATION, AppConstant.ERROR_TYPE_CODE_VALIDATION,
                    AppConstant.ERROR_TYPE_VALIDATION, "Tender ID is required to submit a Service Order."));

        existing.setTenderId(dto.getTenderId());
        existing.setConsignesAddress(dto.getConsignesAddress());
        existing.setBillingAddress(dto.getBillingAddress());
        existing.setJobCompletionPeriod(dto.getJobCompletionPeriod());
        existing.setIfLdClauseApplicable(dto.getIfLdClauseApplicable());
        existing.setIncoTerms(dto.getIncoTerms());
        existing.setPaymentTerms(dto.getPaymentTerms());
        existing.setVendorName(dto.getVendorName());
        existing.setVendorAddress(dto.getVendorAddress());
        existing.setApplicablePBGToBeSubmitted(dto.getApplicablePBGToBeSubmitted());
        existing.setVendorsAccountNo(dto.getVendorsAccountNo());
        existing.setVendorsZRSCCode(dto.getVendorsZRSCCode());
        existing.setVendorSwiftCode(dto.getVendorSwiftCode());
        existing.setVendorType(dto.getVendorType());
        existing.setVendorsAccountName(dto.getVendorsAccountName());
        existing.setVendorId(dto.getVendorId());
        existing.setProjectName(dto.getProjectName());
        existing.setIndentId(dto.getIndentId());
        existing.setWarranty(dto.getWarranty());
        existing.setDeliveryPeriod(dto.getDeliveryPeriod());
        existing.setQuotationNumber(dto.getQuotationNumber());
        existing.setAdditionalTermsAndConditions(dto.getAdditionalTermsAndConditions());
        existing.setBuyBackAmount(dto.getBuyBackAmount());
        existing.setTransporterAndFreightForWarderDetails(dto.getTransporterAndFreightForWarderDetails());
        existing.setTypeOfSecurity(dto.getTypeOfSecurity());
        existing.setSecurityNumber(dto.getSecurityNumber());
        existing.setUpdatedBy(dto.getUpdatedBy());

        String startDate = dto.getStartDateAmc();
        existing.setStartDateAmc(startDate != null ? CommonUtils.convertStringToDateObject(startDate) : null);
        String endDate = dto.getEndDateAmc();
        existing.setEndDateAmc(endDate != null ? CommonUtils.convertStringToDateObject(endDate) : null);
        String deliveryDate = dto.getDeliveryDate();
        existing.setDeliveryDate(deliveryDate != null ? CommonUtils.convertStringToDateObject(deliveryDate) : null);
        String quotationDate = dto.getQuotationDate();
        existing.setQuotationDate(quotationDate != null ? CommonUtils.convertStringToDateObject(quotationDate) : null);
        String securityDate = dto.getSecurityDate();
        existing.setSecurityDate(securityDate != null ? CommonUtils.convertStringToDateObject(securityDate) : null);
        String expiryDate = dto.getExpiryDate();
        existing.setExpiryDate(expiryDate != null ? CommonUtils.convertStringToDateObject(expiryDate) : null);

        if (dto.getComparativeStatementFileName() != null && !dto.getComparativeStatementFileName().isEmpty())
            existing.setComparativeStatementFileName(saveBase64Files(dto.getComparativeStatementFileName(), basePath));
        if (dto.getGemContractFileName() != null && !dto.getGemContractFileName().isEmpty())
            existing.setGemContractUpload(saveBase64Files(dto.getGemContractFileName(), basePath));

        existing.getMaterials().clear();
        List<ServiceOrderMaterial> finalMaterials = dto.getMaterials() == null
                ? Collections.emptyList()
                : dto.getMaterials().stream().map(m -> {
                    ServiceOrderMaterial mat = new ServiceOrderMaterial();
                    mat.setJobCode(m.getJobCode());
                    mat.setSoId(soId);
                    mat.setJobDescription(m.getJobDescription());
                    mat.setQuantity(m.getQuantity());
                    mat.setRate(m.getRate());
                    mat.setExchangeRate(m.getExchangeRate());
                    mat.setCurrency(m.getCurrency());
                    mat.setGst(m.getGst());
                    mat.setDuties(m.getDuties());
                    mat.setBudgetCode(m.getBudgetCode());
                    mat.setServiceOrder(existing);
                    return mat;
                }).collect(Collectors.toList());

        existing.getMaterials().addAll(finalMaterials);

        BigDecimal totalValue = finalMaterials.stream()
                .map(m -> {
                    BigDecimal qty = m.getQuantity() != null ? m.getQuantity() : BigDecimal.ZERO;
                    BigDecimal rate = m.getRate() != null ? m.getRate() : BigDecimal.ZERO;
                    return qty.multiply(rate);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        existing.setTotalValueOfSo(totalValue);

        budgetService.checkBudgetForSo(soId, dto.getTenderId(), finalMaterials);

        existing.setCurrentStatus(null);
        serviceOrderRepository.save(existing);

        return mapToResponseDTO(existing);
    }

    @Override
    public List<ServiceOrderResponseDTO> getUserSoDrafts(Integer userId) {
        return serviceOrderRepository
                .findByCreatedByAndCurrentStatus(String.valueOf(userId), "DRAFT")
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────────────────────────

    private ServiceOrderResponseDTO mapToResponseDTO(ServiceOrder ServiceOrder) {
        ServiceOrderResponseDTO response = new ServiceOrderResponseDTO();
        response.setSoId(ServiceOrder.getSoId());
        response.setTenderId(ServiceOrder.getTenderId());
        response.setConsignesAddress(ServiceOrder.getConsignesAddress());
        response.setBillingAddress(ServiceOrder.getBillingAddress());
        response.setJobCompletionPeriod(ServiceOrder.getJobCompletionPeriod());
        response.setIfLdClauseApplicable(ServiceOrder.getIfLdClauseApplicable());
        response.setIncoTerms(ServiceOrder.getIncoTerms());
        response.setPaymentTerms(ServiceOrder.getPaymentTerms());
        response.setVendorName(ServiceOrder.getVendorName());
        response.setVendorAddress(ServiceOrder.getVendorAddress());
        response.setApplicablePBGToBeSubmitted(ServiceOrder.getApplicablePBGToBeSubmitted());
        response.setVendorsAccountNo(ServiceOrder.getVendorsAccountNo());
        response.setVendorsZRSCCode(ServiceOrder.getVendorsZRSCCode());
        response.setVendorSwiftCode(ServiceOrder.getVendorSwiftCode());
        response.setVendorType(ServiceOrder.getVendorType());
        response.setVendorsAccountName(ServiceOrder.getVendorsAccountName());
        response.setVendorId(ServiceOrder.getVendorId());
        response.setProjectName(ServiceOrder.getProjectName());
        response.setSoVersion(ServiceOrder.getSoVersion());
response.setIsActive(ServiceOrder.getIsActive());
response.setParentSoId(ServiceOrder.getParentSoId());
response.setTotalValueOfSo(ServiceOrder.getTotalValueOfSo());
        response.setIndentId(ServiceOrder.getIndentId());
        response.setWarranty(ServiceOrder.getWarranty());
        response.setDeliveryPeriod(ServiceOrder.getDeliveryPeriod());
        response.setDeliveryDate(CommonUtils.convertDateToString(ServiceOrder.getDeliveryDate()));
        response.setQuotationNumber(ServiceOrder.getQuotationNumber());
        response.setQuotationDate(CommonUtils.convertDateToString(ServiceOrder.getQuotationDate()));
        response.setAdditionalTermsAndConditions(ServiceOrder.getAdditionalTermsAndConditions());
        response.setBuyBackAmount(ServiceOrder.getBuyBackAmount());
        response.setTransporterAndFreightForWarderDetails(ServiceOrder.getTransporterAndFreightForWarderDetails());
        response.setComparativeStatementFileName(ServiceOrder.getComparativeStatementFileName());
        response.setGemContractFileName(ServiceOrder.getGemContractUpload() != null
                ? Arrays.asList(ServiceOrder.getGemContractUpload().split(",")) : null);
        response.setTypeOfSecurity(ServiceOrder.getTypeOfSecurity());
        response.setSecurityNumber(ServiceOrder.getSecurityNumber());
        response.setSecurityDate(CommonUtils.convertDateToString(ServiceOrder.getSecurityDate()));
        response.setExpiryDate(CommonUtils.convertDateToString(ServiceOrder.getExpiryDate()));
        response.setStartDateAmc(CommonUtils.convertDateToString(ServiceOrder.getStartDateAmc()));
        response.setEndDateAmc(CommonUtils.convertDateToString(ServiceOrder.getEndDateAmc()));
        response.setCreatedBy(ServiceOrder.getCreatedBy());
        response.setUpdatedBy(ServiceOrder.getUpdatedBy());
        response.setCreatedDate(ServiceOrder.getCreatedDate());
        response.setUpdatedDate(ServiceOrder.getUpdatedDate());
        response.setCurrentStatus(ServiceOrder.getCurrentStatus());
        response.setMaterials(ServiceOrder.getMaterials().stream()
                .map(dto -> {
                    ServiceOrderMaterialResponseDTO material = new ServiceOrderMaterialResponseDTO();
                    // material.setMaterialCode(dto.getMaterialCode());
                    material.setJobCode(dto.getJobCode());
                    material.setJobDescription(dto.getJobDescription());
                    // material.setMaterialDescription(dto.getMaterialDescription());
                    material.setQuantity(dto.getQuantity());
                    material.setRate(dto.getRate());
                    material.setExchangeRate(dto.getExchangeRate());
                    material.setCurrency(dto.getCurrency());
                    material.setGst(dto.getGst());
                    material.setDuties(dto.getDuties());
                    material.setBudgetCode(dto.getBudgetCode()); // Associate with PurchaseOrder
                    return material;
                })
                .collect(Collectors.toList()));

        List<String> indentIds = indentIdRepository.findTenderWithIndent(ServiceOrder.getTenderId());

        // Calculate total tender value by summing totalPriceOfAllMaterials of all indents
        BigDecimal totalTenderValue = indentIds.stream()
                .map(indentCreationService::getIndentById) // Fetch Indent data
                .map(IndentCreationResponseDTO::getTotalPriceOfAllMaterials) // Extract total price
                .reduce(BigDecimal.ZERO, BigDecimal::add); // Sum up values
        response.setTotalValue(totalTenderValue);
        System.out.println("tottalTenderValue" + totalTenderValue);
        Optional<TenderRequest> tenderRequest = tenderRequestRepository.findByTenderId(ServiceOrder.getTenderId());

        String projectName = tenderRequest.map(TenderRequest::getProjectName).orElse(null);
        response.setProjectName(projectName);
        System.out.println("projectName:" + projectName);
        BigDecimal allocatedAmount = projectMasterRepository
                .findByProjectNameDescription(projectName)
                .map(ProjectMaster::getAllocatedAmount)
                .orElse(BigDecimal.ZERO);
        response.setProjectLimit(allocatedAmount);
        System.out.println("allocatedAmount: " + allocatedAmount);
        return response;
    }

private String extractBaseSoId(String soId) {
    if (soId == null) return null;
    int slashIdx = soId.indexOf('/');
    return slashIdx >= 0 ? soId.substring(0, slashIdx) : soId;
}

@Override
public List<ApprovedSoListReportDto> getApprovedSoListReport(String startDate, String endDate, Integer userId, String roleName) {
    LocalDate from = CommonUtils.convertStringToDateObject(startDate);
    LocalDate to = CommonUtils.convertStringToDateObject(endDate);

    List<Object[]> rows;
    if ("Indent Creator".equalsIgnoreCase(roleName)) {
        rows = serviceOrderRepository.getApprovedUserIdsSoReport(from, to, userId);
        System.out.println(roleName);
    } else {
        rows = serviceOrderRepository.getApprovedSoReport(from, to);
    }
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());
    mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    return rows.stream().map(row -> {
        ApprovedSoListReportDto dto = new ApprovedSoListReportDto();
        dto.setApprovedDate(CommonUtils.convertDateToString(row[0] != null
                ? ((Timestamp) row[0]).toLocalDateTime().toLocalDate()
                : null));
        dto.setSoId((String) row[1]);
        dto.setVendorName((String) row[2]);
        dto.setValue(row[3] != null
                ? ((BigDecimal) row[3]).doubleValue()
                : 0.0
        );
        dto.setTenderId((String) row[4]);
        dto.setProject((String) row[5]);
        dto.setVendorId((String) row[6]);
        dto.setIndentIds((String) row[7]);
        dto.setModeOfProcurement((String) row[8]);

        dto.setSoDate(CommonUtils.convertDateToString(row[9] != null
                ? ((Timestamp) row[9]).toLocalDateTime().toLocalDate()
                : null));
        dto.setIndentorName((String) row[10]);
        dto.setNonGemReason((String) row[11]);

        String mode = (String) row[8];
        String gemStatus = null;
        if (mode != null) {
            gemStatus = switch (mode) {
                case "GeM" -> "GeM";
                case "Proprietary/Single Tender" -> "Non-GeM (Proprietary/Single Tender)";
                case "Limited Pre Approved Vendor Tender" -> "Non-GeM (Limited Pre Approved Vendor Tender)";
                case "Brand PAC" -> "Non-GeM (Brand PAC)";
                case "Open Tender" -> "Non-GeM (Open Tender)";
                case "Global Tender" -> "Non-GeM (Global Tender)";
                default -> "Other";
            };
        }
        dto.setGemOrNonGem(gemStatus);

        String json = (String) row[12];
        try {
            List<ServiceOrderMaterialResponseDTO> materials = mapper.readValue(
                    json,
                    mapper.getTypeFactory().constructCollectionType(
                            List.class,
                            ServiceOrderMaterialResponseDTO.class
                    )
            );
            dto.setMaterials(materials);
        } catch (Exception e) {
            e.printStackTrace();
            dto.setMaterials(new ArrayList<>());
        }

        return dto;
    }).collect(Collectors.toList());
}
    // @Override
    // public List<ApprovedSoListReportDto> getApprovedSoListReport(String startDate, String endDate, Integer userId, String roleName) {
    //     LocalDate from = CommonUtils.convertStringToDateObject(startDate);
    //     LocalDate to = CommonUtils.convertStringToDateObject(endDate);

    //   //  List<Object[]> rows = serviceOrderRepository.getApprovedSoReport(from, to);
    //     List<Object[]> rows;
    //     if ("Indent Creator".equalsIgnoreCase(roleName)) {
    //         rows = serviceOrderRepository.getApprovedUserIdsSoReport(from, to, userId);
    //         System.out.println(roleName);
    //     } else {
    //         rows =serviceOrderRepository.getApprovedSoReport(from, to);
    //     }
    //     ObjectMapper mapper = new ObjectMapper();
    //     mapper.registerModule(new JavaTimeModule());
    //     mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    //     return rows.stream().map(row -> {
    //         ApprovedSoListReportDto dto = new ApprovedSoListReportDto();
    //         dto.setApprovedDate(CommonUtils.convertDateToString(row[0] != null
    //                 ? ((Timestamp) row[0]).toLocalDateTime().toLocalDate()
    //                 : null));
    //         dto.setSoId((String) row[1]);
    //         dto.setVendorName((String) row[2]);
    //         dto.setValue(row[3] != null
    //                 ? ((BigDecimal) row[3]).doubleValue()
    //                 : 0.0
    //         );
    //         dto.setTenderId((String) row[4]);
    //         dto.setProject((String) row[5]);
    //         dto.setVendorId((String) row[6]);
    //         dto.setIndentIds((String) row[7]);
    //         dto.setModeOfProcurement((String) row[8]);

    //         String json = (String) row[9];
    //         try {
    //             List<ServiceOrderMaterialResponseDTO> materials = mapper.readValue(
    //                     json,
    //                     mapper.getTypeFactory().constructCollectionType(
    //                             List.class,
    //                             ServiceOrderMaterialResponseDTO.class
    //                     )
    //             );
    //             dto.setMaterials(materials);
    //         } catch (Exception e) {
    //             dto.setMaterials(new ArrayList<>());
    //         }

    //         return dto;
    //     }).collect(Collectors.toList());
    // }


    @Override
    public List<PendingSoReportDto> getPendingSoReport(String startDate, String endDate , Integer userId, String roleName) {

        LocalDate from = CommonUtils.convertStringToDateObject(startDate);
        LocalDate to = CommonUtils.convertStringToDateObject(endDate);

       // List<Object[]> rows = serviceOrderRepository.getPendingSoReport(from, to);
        List<Object[]> rows;
        if ("Indent Creator".equalsIgnoreCase(roleName)) {
            rows = serviceOrderRepository.getPendingSoUserIdReport(from, to, userId);
            System.out.println(roleName);
        } else {
            rows =serviceOrderRepository.getPendingSoReport(from, to);
        }

        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        List<PendingSoReportDto> result = new ArrayList<>();

        for (Object[] row : rows) {
            PendingSoReportDto dto = new PendingSoReportDto();

            String soId = (String) row[0];
            dto.setSoId(soId);
            dto.setTenderId((String) row[1]);
            dto.setIndentIds((String) row[2]);

            if (row[3] != null) {
                dto.setValue(((BigDecimal) row[3]));
            }
            dto.setVendorName((String) row[4]);

            if (row[5] != null) {
                LocalDate submitted = ((Timestamp) row[5]).toLocalDateTime().toLocalDate();
                dto.setSubmittedDate(CommonUtils.convertDateToString(submitted));
            }

            dto.setPendingWith((String) row[6]);

            if (row[7] != null) {
                LocalDate pending = ((Timestamp) row[7]).toLocalDateTime().toLocalDate();
                dto.setPendingFrom(CommonUtils.convertDateToString(pending));
            }

            dto.setStatus((String) row[8]);
            dto.setAsOnDate(LocalDate.now());

            String materialsJson = (String) row[9];
            try {
                List<ServiceOrderMaterialResponseDTO> materials = mapper.readValue(
                        materialsJson,
                        mapper.getTypeFactory().constructCollectionType(
                                List.class,
                                ServiceOrderMaterialResponseDTO.class
                        )
                );
                dto.setMaterials(materials);
            } catch (Exception e) {
                dto.setMaterials(new ArrayList<>());
            }

            result.add(dto);
        }

        return result;
    }


}
