

import { Tabs, Spin } from 'antd';
import React, { useState, useEffect, useCallback } from 'react';
import QueueRequest from './QueueRequest';
import axios from 'axios';
import { useSelector } from 'react-redux';

const Queue1 = () => {
  const auth = useSelector((state) => state.auth);
  const { userId } = useSelector((state) => state.auth);

  const [allData, setAllData] = useState([]);
  const [cancellationRequests, setCancellationRequests] = useState([]);
  const [loading, setLoading] = useState(false);

  const fetchData = useCallback(async () => {
  if (!auth?.role) return;
  setLoading(true);
  try {
    const roleName = auth.role;
    const isPurchaseHead = roleName === 'Purchase Head';

    let responseData = [];

    const params = new URLSearchParams();
    params.append('roleName', roleName);
    if (userId) params.append('userId', userId);

    if (isPurchaseHead) {
      const [mainRes, cancellationRequestsRes] = await Promise.all([
        axios.get(`/completedIndentWorkflowTransition?${params.toString()}`),
        axios.get('/api/indents/cancellation/pending'),
      ]);

      // Main queue data: completed indents for Purchase Head
      responseData = mainRes.data.responseData || [];

      // Cancellation requests are kept separate, not run through the formatter below
      const mappedCancellationRequests = (cancellationRequestsRes.data.responseData || []).map((item) => ({
        key: `CANCEL-${item.id}`,
        requestId: item.indentId,
        cancellationRequestId: item.id,
        workflowId: 'CANCEL',
        workflowName: 'Indent Cancellation',
        action: 'Cancellation Requested',
        isCancellationRequest: true,
        requestedBy: item.requestedBy,
        requestedByName: item.requestedByName,
        cancellationReason: item.cancellationReason,
        createdDate: item.createdDate,
        requestStatus: item.requestStatus,
      }));

      setCancellationRequests(mappedCancellationRequests);
    } else {
      const response = await axios.get(`/pendingWorkflowTransitionQueue?${params.toString()}`);
      responseData = response.data.responseData || [];
    }

    const formattedData = responseData
      .map((item) => ({
        ...item, // keeps budgetName, indentorName, nextRole, currentRole, poNo, consignee, etc.
        key: item.requestId,
        createdDate: new Date(item.createdDate),
        remarks: item.transitionHistory?.[0]?.remarks || item.remarks || 'No remarks',
        status: item.nextAction,
      }))
      .sort((a, b) => b.createdDate - a.createdDate);

    setAllData(formattedData);
  } catch (error) {
    console.error('Queue1 fetchData error:', error);
  } finally {
    setLoading(false);
  }
}, [auth?.role, userId]);
  // const fetchData = useCallback(async () => {
  //   if (!auth?.role) return;
  //   setLoading(true);
  //   try {
  //     const roleName = auth.role;
  //     const isPurchaseHead = roleName === 'Purchase Head';

  //     let responseData = [];

  //     // Cancelled indents for Purchase Head come from a different endpoint
  //     // For all other cases (including Purchase Head non-cancelled tabs),
  //     // we fetch from the standard queue endpoint and merge if needed.
  //     const params = new URLSearchParams();
  //     params.append('roleName', roleName);
  //     if (userId) params.append('userId', userId);

  // //     if (isPurchaseHead) {
  // //       const [mainRes, cancelRes, cancellationRequestsRes] = await Promise.all([
  // //   axios.get(`/completedIndentWorkflowTransition?${params.toString()}`),
  // //   // axios.get('/allCancledIndents'),
  // //   axios.get('/api/indents/cancellation/pending'),
  // // ]);

  // // // Tag cancellation request items so Queue1 and QueueRequest can handle them separately
  // // const cancellationRequests = (cancellationRequestsRes.data.responseData || []).map((item) => ({
  // //   key: `CANCEL-${item.id}`,
  // //   requestId: item.indentId,
  // //   cancellationRequestId: item.id,               // IndentCancellationRequest PK — needed for approve API
  // //   workflowId: 'CANCEL',                         // special identifier — not a real workflowId
  // //   workflowName: 'Indent Cancellation',
  // //   action: 'Cancellation Requested',
  // //   isCancellationRequest: true,                  // flag for QueueRequest to branch on
  // //   requestedBy: item.requestedBy,
  // //   requestedByName: item.requestedByName,
  // //   cancellationReason: item.cancellationReason,
  // //   createdDate: item.createdDate,
  // //   requestStatus: item.requestStatus,
  // // }));

  // // responseData = [
  // //   ...(mainRes.data.responseData || []),
  // //   ...(cancelRes.data.responseData || []),
  // // ];

  // // // Store cancellation requests separately — don't mix into main responseData
  // // // because the formatting .map() below will break on them
  // // setCancellationRequests(cancellationRequests);
  // //       // // Fetch both: completed indents + cancelled indents in parallel
  // //       // const [mainRes, cancelRes] = await Promise.all([
  // //       //   axios.get(`/completedIndentWorkflowTransition?${params.toString()}`),
  // //       //   axios.get('/allCancledIndents'),
  // //       // ]);
  // //       // // Merge; cancelled ones will be filtered into the 'C' tab later
  // //       // responseData = [
  // //       //   ...(mainRes.data.responseData || []),
  // //       //   ...(cancelRes.data.responseData || []),
  // //       // ];
  // if (isPurchaseHead) {
  // const [mainRes, cancellationRequestsRes] = await Promise.all([
  //   axios.get(`/completedIndentWorkflowTransition?${params.toString()}`),
  //   axios.get('/api/indents/cancellation/pending'),
  // ]);

  // // Main queue data — completed indents for Purchase Head
  // responseData = mainRes.data.responseData || [];

  // // Cancellation requests — kept separate, not run through the formatter below
  // const mappedCancellationRequests = (cancellationRequestsRes.data.responseData || []).map((item) => ({
  //   key: `CANCEL-${item.id}`,
  //   requestId: item.indentId,
  //   cancellationRequestId: item.id,
  //   workflowId: 'CANCEL',
  //   workflowName: 'Indent Cancellation',
  //   action: 'Cancellation Requested',
  //   isCancellationRequest: true,
  //   requestedBy: item.requestedBy,
  //   requestedByName: item.requestedByName,
  //   cancellationReason: item.cancellationReason,
  //   createdDate: item.createdDate,
  //   requestStatus: item.requestStatus,
  // }));

  // setCancellationRequests(mappedCancellationRequests);

  //     } else {
  //       const response = await axios.get(`/pendingWorkflowTransitionQueue?${params.toString()}`);
  //       responseData = response.data.responseData || [];
  //     }

  //     // Format exactly as QueueRequest used to
  //     const formattedData = responseData
  //       .map((item) => ({
  //         key: item.requestId,
  //         requestId: item.requestId,
  //         workflowId: item.workflowId,
  //         workflowName: item.workflowName,
  //         createdDate: new Date(item.createdDate),
  //         remarks: item.transitionHistory?.[0]?.remarks || 'No remarks',
  //         status: item.nextAction,
  //         action: item.action,
  //         materialDesc: item.materialDesc,
  //         amount: item.amount,
  //         paymentType: item.paymentType,
  //         poNo: item.poNO,
  //         vendorName: item.vendorName,
  //         workflowTransitionId: item.workflowTransitionId,
  //         assignedToUserId: item.assignedToUserId,
  //         assignedToEmployeeName: item.assignedToEmployeeName,

  //         ...(item.workflowId === 1 && {
  //           indentorName: item.indentorName,
  //           amount: item.amount,
  //           projectName: item.projectName,
  //           budgetName: item.budgetName,
  //           modeOfProcurement: item.modeOfProcurement,
  //           consignee: item.consignee,
  //           status: item.status,
  //           action: item.action,
  //         }),
  //         ...(item.workflowId === 2 && {
  //           createdBy: item.createdBy,
  //           amount: item.amount,
  //           projectName: item.projectName,
  //           consignee: item.deliveryLocation,
  //         }),
  //         ...(item.workflowId === 3 && {
  //           createdBy: item.createdBy,
  //           amount: item.amount,
  //           projectName: item.projectName,
  //           budgetCode: item.budgetCode,
  //           procurementType: item.procurementType,
  //           modeOfProcurement: item.modeOfProcurement,
  //           consignee: item.consignee,
  //         }),
  //         ...((item.workflowId === 4 || item.workflowId === 7) && {
  //           createdBy: item.createdBy,
  //           projectName: item.projectName,
  //           budgetCode: item.budgetCode,
  //           modeOfProcurement: item.modeOfProcurement,
  //           consignee: item.consignee,
  //           amount: item.amount,
  //         }),
  //         ...(item.workflowId === 5 && {
  //           createdBy: item.createdBy,
  //           projectName: item.projectName,
  //           budgetCode: item.budgetCode,
  //           procurementType: item.procurementType,
  //           consignee: item.consignee,
  //         }),
  //         ...(item.workflowId === 9 && {
  //           indentorName: item.indentorName,
  //           status: item.status,
  //           materialDesc: item.materialDesc,
  //           // materialDesc = item.materialDesc,
  //           action: item.action,
  //           amount: item.amount,
  //         }),
  //         ...(item.workflowId === 10 && {
  //           indentorName: item.indentorName,
  //           amount: item.amount,
  //           poNo: item.poNo,
  //           vendorName: item.vendorName,
  //           paymentType: item.paymentType,
  //         }),
          
  //         ...(item.workflowId === 11 && {
  //            indentorName: item.indentorName,
  //           status: item.status,
  //           materialDesc: item.materialDesc,
  //           action: item.action,
  //           amount: item.amount,
  //         }),
  //       }))
  //       .sort((a, b) => b.createdDate - a.createdDate);

  //     setAllData(formattedData);
  //   } catch (error) {
  //     console.error('Queue1 fetchData error:', error);
  //   } finally {
  //     setLoading(false);
  //   }
  // }, [auth?.role, userId]);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  // ---------------------------------------------------------------------------
  // Filtering helpers — same logic that was inside QueueRequest.fetchData
  // ---------------------------------------------------------------------------
  const byWorkflowId = (id) => allData.filter((item) => item.workflowId === id);
  const byWorkflowName = (name) => allData.filter((item) => item.workflowName === name);
  const tenderData = allData.filter((item) => item.workflowId === 4 || item.workflowId === 7);
  const cancelledData = allData.filter((item) => item.action === 'Indentor Cancelled');
  const pvData = allData.filter((item) => item.workflowId === 10);
const siData = byWorkflowId(11);
  const tabs = [
    {
      key: 'IND',
      label: `Indent (${byWorkflowId(1).length})`,
      data: byWorkflowId(1),
      props: { workflowId: 1 },
    },
    {
      key: 'T',
      label: `Tender (${tenderData.length})`,
      data: tenderData,
      props: { requestType: 'Tender' },
    },
    {
      key: 'CP',
      label: `Contingency Purchase (${byWorkflowId(2).length})`,
      data: byWorkflowId(2),
      props: { workflowId: 2 },
    },
    {
      key: 'PO',
      label: `Purchase Order (${byWorkflowId(3).length})`,
      data: byWorkflowId(3),
      props: { workflowId: 3 },
    },
    {
      key: 'SO',
      label: `Service Order (${byWorkflowId(5).length})`,
      data: byWorkflowId(5),
      props: { workflowId: 5 },
    },
      {
      key: 'SI',
      label: `Service Inspection (${siData.length})`,
      data: siData,
      props: { workflowId: 11 },
    },
    {
      key: 'M',
      label: `Material (${byWorkflowName('Material Workflow').length})`,
      data: byWorkflowName('Material Workflow'),
      props: { requestType: 'M' },
    },
    {
      key: 'J',
      label: `Job (${byWorkflowName('Job Workflow').length})`,
      data: byWorkflowName('Job Workflow'),
      props: { requestType: 'J' },
    },
    {
      key: 'V',
      label: `Vendor (${byWorkflowName('Vendor Workflow').length})`,
      data: byWorkflowName('Vendor Workflow'),
      props: { requestType: 'V' },
    },
    {
      key: 'C',
      label: `Cancelled Indents (${cancelledData.length})`,
      data: cancelledData,
      props: { requestType: 'C' },
    },
    ...(auth.role === 'Purchase Head' ? [{
  key: 'CR',
  label: `Cancellation Requests (${cancellationRequests.length})`,
  data: cancellationRequests,
  props: { requestType: 'CR' },
}] : []),
    {
      key: 'PV',
      label: `Payment Voucher (${pvData.length})`,
      data: pvData,
      props: { requestType: 'PV' },
    },
  ];

  if (loading) {
    return <Spin size="large" tip="Loading queue..." style={{ marginTop: 48, display: 'block' }} />;
  }

  return (
    <Tabs
      items={tabs.map(({ key, label, data, props }) => ({
        key,
        label,
        children: (
          <QueueRequest
            {...props}
            data={data}
            loading={loading}
            refetchData={fetchData}
          />
        ),
      }))}
    />
  );
};

export default Queue1;
