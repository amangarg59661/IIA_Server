// components/QuotationHistoryModal.jsx
import { Modal, Table, Spin, Tag } from 'antd';
import { useEffect, useState } from 'react';
import axios from 'axios';
import { baseURL } from '../App';
import { HistoryOutlined } from '@ant-design/icons';

const fileLink = (label, name) => name ? (
  <div>
    <a href={`${baseURL}/file/view/Tender/${name}`} target="_blank" rel="noopener noreferrer">
      {label}
    </a>
  </div>
) : null;

const QuotationHistoryModal = ({ tenderId, vendorId, open, onClose }) => {
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(false);

  const columns = [
    {
  title: 'Status',
  dataIndex: 'status',
  key: 'status',
    render: (text) => {
    const color =
      text?.toUpperCase() === 'REJECTED' ? 'red'
        : text === 'CHANGE_REQUESTED' ? 'orange'
        : text === 'RESPONDED' ? 'blue'
        : text === 'CLOSED' ? 'default'
        : 'green';

    const label = text === 'CHANGE_REQUESTED' ? 'Clarification sought' : text;

    return <Tag color={color}>{label}</Tag>;
  }
},
        {
      title: 'Question Asked',
      dataIndex: 'remarks',
      key: 'remarks',
      render: (text) => <div style={{ whiteSpace: 'pre-wrap' }}>{text || '--'}</div>,
    },
    {
      title: 'Your Response',
      dataIndex: 'responseText',
      key: 'responseText',
      render: (text) => <div style={{ whiteSpace: 'pre-wrap' }}>{text || '--'}</div>,
    },
    {
      title: 'Documents',
      key: 'documents',
      render: (_, r) =>
        r.quotationFileName || r.priceBidFileName || r.questionFileName || r.responseFileName ? (
          <>
            {fileLink('Technical Document', r.quotationFileName)}
            {fileLink('Financial Document', r.priceBidFileName)}
            {fileLink('Question Attachment', r.questionFileName)}
            {fileLink('Your Attachment', r.responseFileName)}
          </>
        ) : '--',
    },
//   render: (text) => {
//     let color =
//       text === 'Rejected'
//         ? 'red'
//         : text === 'CHANGE_REQUESTED'
//         ? 'orange'
//         : 'green';

//     let label = text === 'CHANGE_REQUESTED'
//       ? 'Clarification sought'
//       : text;

//     return <Tag color={color}>{label}</Tag>;
//   }
// },
//     {
//       title: 'Remarks',
//       dataIndex: 'remarks',
//       key: 'remarks',
//       render: (text) => text || '--',
//     },
    {
      title: 'Date',
      dataIndex: 'date',
      key: 'date',
      render: (text) =>
        text ? new Date(text).toLocaleString('en-IN') : '--',
    },
  ];

  useEffect(() => {
    if (open && tenderId && vendorId) {
      setLoading(true);
      axios
        .get(`/api/vendor-quotation/vendorHistory`,{params: {tenderId : tenderId,vendorId:vendorId}})
        .then((res) => {
          const data = res.data?.responseData || [];
          setHistory(data);
        })
        .catch((err) => {
          console.error("Error fetching quotation history:", err);
          setHistory([]);
        })
        .finally(() => setLoading(false));
    }
  }, [open, tenderId, vendorId]);

  return (
    <Modal
      open={open}
      onCancel={onClose}
      footer={null}
      width={1000}
      title={
        <span>
          <HistoryOutlined /> Quotation History for Vendor {vendorId}
        </span>
      }
    >
      <Spin spinning={loading}>
        <Table
          columns={columns}
          dataSource={history}
          rowKey="date"
          size="small"
          bordered
          pagination={false}
          locale={{ emptyText: 'No quotation history found.' }}
        />
      </Spin>
    </Modal>
  );
};

export default QuotationHistoryModal;
