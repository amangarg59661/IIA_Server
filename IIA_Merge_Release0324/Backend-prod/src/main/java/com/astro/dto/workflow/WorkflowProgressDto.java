package com.astro.dto.workflow;

import lombok.Data;
import java.util.List;
import java.util.Date;

@Data
public class WorkflowProgressDto {
    // Master definition fields
    private Integer transitionId;
    private Integer workflowId;
    private String workflowName;
    private String stageName; // transitionName from master
    private Integer transitionOrder;
    private Integer transitionSubOrder;
    private String expectedCurrentRole;
    private String expectedNextRole;
    
    // Runtime fields
    private Integer workflowTransitionId;
    private String requestId;
    private String status;
    private String currentRole; 
    private String nextRole;    
    private String action;
    private String remarks;
    private Date createdDate;      
    private Date modificationDate; 
    private Integer assignedToUserId;
    private String assignedToEmployeeId;
    private Long approverId;
    private Long branchId;
    private Integer workflowSequence;
    
    private List<SubWorkflowProgressDto> subWorkflows;
}