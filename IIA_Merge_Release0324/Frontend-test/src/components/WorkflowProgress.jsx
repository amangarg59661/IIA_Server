import React, { useState, useEffect } from 'react';
import { Steps, Spin } from 'antd';
import axios from 'axios';

const WorkflowProgress = ({ 
    workflowId, 
    requestId, 
    currentStatus, 
    isFullyApproved, 
    pendingWith, 
    createdDate,
    creatorRole = 'Creator'
}) => {
    const [workflowProgressData, setWorkflowProgressData] = useState([]);
    const [loadingWorkflow, setLoadingWorkflow] = useState(false);

    useEffect(() => {
        const fetchWorkflowProgress = async () => {
            if (!requestId || currentStatus === 'DRAFT') {
                setWorkflowProgressData([]);
                return;
            }
            
            setLoadingWorkflow(true);
            try {
                const res = await axios.get(`/api/workflows/${workflowId}/progress/${requestId}`);
                setWorkflowProgressData(res.data?.responseData || []);
            } catch (error) {
                console.error("Error fetching workflow progress:", error);
            } finally {
                setLoadingWorkflow(false);
            }
        };
        
        fetchWorkflowProgress();
    }, [workflowId, requestId, currentStatus]);

    if (loadingWorkflow) return <Spin spinning={loadingWorkflow} />;
    if (!workflowProgressData || workflowProgressData.length === 0) return null;
    
    const backendSteps = [...workflowProgressData].sort((a, b) => a.transitionOrder - b.transitionOrder);
    
    const uniqueSteps = backendSteps;
    const totalStages = uniqueSteps.length;
    if (totalStages === 0) return <div>No workflow stages found</div>;
    
    let currentStepIndex = 0;
    const isApproved = isFullyApproved || currentStatus === 'APPROVED';
    
    const stepItems = uniqueSteps.map((step, idx) => {
        let stepStatus = 'wait';
        const statusLower = (step.status || '').toLowerCase();
        
        if (isApproved) {
            stepStatus = 'finish';
            currentStepIndex = totalStages;
        } 
        else if (statusLower.includes('change') || statusLower.includes('clarification') || statusLower.includes('reject')) {
            stepStatus = 'error';
            currentStepIndex = idx;
        } 
        else if (statusLower === 'pending') {
            stepStatus = 'wait';
        } 
        else if (statusLower === 'created' || statusLower === 'in-progress' || step.expectedCurrentRole === pendingWith) {
            stepStatus = 'process';
            currentStepIndex = idx;
        } 
        else if (statusLower === 'approved' || statusLower === 'forwarded' || statusLower === 'completed') {
            stepStatus = 'finish';
            currentStepIndex = idx + 1;
        }

        // Fallback if no conditions matched but we are behind currentStepIndex
        if (stepStatus === 'wait' && idx < currentStepIndex) {
            stepStatus = 'finish';
        }

        const hasError = stepStatus === 'error';
        const hasDate = Boolean(step.createdDate && stepStatus !== 'wait' && stepStatus !== 'error');

        return {
            title: step.stageName || step.expectedCurrentRole || `Step ${idx}`,
            status: stepStatus,
            description: (hasError || hasDate) ? (
                <div style={{ marginTop: '4px' }}>
                    {hasError && (
                        <div style={{ color: '#f5222d', marginTop: '4px' }}>
                            <strong>{step.status}:</strong> {step.remarks || ''}
                        </div>
                    )}
                    {hasDate && (
                        <div style={{ fontSize: '12px', color: '#bfbfbf', marginTop: '4px' }}>
                            {new Date(step.createdDate).toLocaleDateString('en-IN')}
                        </div>
                    )}
                </div>
            ) : null
        };
    });

    return (
        <div style={{ padding: '24px', backgroundColor: '#fafafa', borderRadius: '8px', border: '1px solid #f0f0f0' }}>
            <Steps
                progressDot
                current={currentStepIndex}
                direction="vertical"
                items={stepItems}
            />
        </div>
    );
};

export default WorkflowProgress;