import React, { useEffect, useRef, useState } from "react";
import { message } from "antd";
import axios from "axios";
import { useReactToPrint } from "react-to-print";
import PoFormat from "./Po-Format";
const fetchPo = async (poId) => {
  const { data } = await axios.get(`/api/purchase-orders/base64Files`, {
    params: { poId },
  });
  if (!data?.responseData) throw new Error("Empty response");
  return data.responseData;
};

// A new version may come without vendor contact details,
// so take them from the first version if the vendor is the same.
const withVendorContact = async (po) => {
  if (po.poFormateData?.gstin || !po.poId?.includes("/")) return po;
  try {
    const first = await fetchPo(po.poId.split("/")[0]);
    if (first.vendorId !== po.vendorId) return po;
    const { gstin, contactNumber, email, indentDates } = first.poFormateData || {};
    return {
      ...po,
      poFormateData: { ...po.poFormateData, gstin, contactNumber, email, indentDates },
    };
  } catch {
    return po; // still print, with these fields blank
  }
};
// Single source of PO print data, shared by the PO page and the Queue modal.
export default function usePoPrint() {
  const ref = useRef();
  const [printData, setPrintData] = useState(null);

  const print = useReactToPrint({
    content: () => ref.current,
    documentTitle: `Po - ${printData?.poId || "Draft"}`,
  });

  // Print only after PoFormat has rendered with the new data
  useEffect(() => {
    if (printData) print();
  }, [printData]);

  const printPo = async (poId, unsavedData) => {
    // Not saved yet: print what is on screen
    if (!poId) {
      setPrintData({ ...unsavedData });
      return;
    }
    try {
    //   const { data } = await axios.get(`/api/purchase-orders/base64Files`, {
    //     params: { poId },
    //   });
    //   if (!data?.responseData) throw new Error("Empty response");
    //   setPrintData({ ...data.responseData });
    setPrintData(await withVendorContact(await fetchPo(poId)));
    } catch (error) {
      message.error(
        error?.response?.data?.responseStatus?.message || "Could not load PO for printing."
      );
    }
  };

  const printNode = printData ? <PoFormat ref={ref} po={printData} /> : null;

  return { printPo, printNode };
}