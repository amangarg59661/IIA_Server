package com.astro.dto.workflow;

import lombok.Data;
import java.util.Date;

@Data
public class SubWorkflowProgressDto {
    private Integer subWorkflowTransitionId;
    private Integer workflowTransitionId;
    private String status;
    private String action;
    private String transitionName;
    private String transitionType;
    private Integer actionOn;
    private String remarks;
    private Date createdDate;
    private Date modificationDate;
}