import countryList from "react-select-country-list";
import { Input } from "antd";

const countryOptions = [
  { label: "Austria", value: "Austria" },
  { label: "Australia", value: "Australia" },
  { label: "ARGENTINA", value: "ARGENTINA" },
  { label: "BELGIUM", value: "BELGIUM" }
];
/*const warrantyOptions = Array.from({ length: 20 }, (_, i) => {
  const year = i + 1;
  const label = `${year} Year${year > 1 ? "s" : ""}`;
  return {
    label: label,
    value: label
  };
});
*/
const warrantyOptions = [
  { label: "NA", value: "NA" },
  ...Array.from({ length: 20 }, (_, i) => {
    const year = i + 1;
    const label = `${year} Year${year > 1 ? "s" : ""}`;
    return {
      label: label,
      value: label
    };
  })
];

// Fallback options used until Form 9 (Tender Request) LOV values load in PO.jsx
const incoTermsOptionsDefault = [
  { label: "DAP", value: "DAP" },
  { label: "EXWORKS", value: "EXWORKS" },
  { label: "DDP", value: "DDP" },
  { label: "FCA", value: "FCA" },
  { label: "FOB", value: "FOB" },
  { label: "CIF", value: "CIF" },
  { label: "CIP", value: "CIP" },
  { label: "DPU", value: "DPU" },
  { label: "FAS", value: "FAS" },
  { label: "CFR", value: "CFR" },
  { label: "FOR", value: "FOR" },
  { label: "CPT", value: "CPT" },
  { label: "NA", value: "NA" }
];

const paymentTermsOptionsDefault = [
  { label: "100% payment within 30 days from the date of acceptance.", value: "100% payment within 30 days from the date of acceptance." },
  { label: "Quarterly in advance on submission of invoice (in case of AMCs)", value: "Quarterly in advance on submission of invoice (in case of AMCs)" }
];

const typeOfSecurityOptions = [
    { label: "Bank Guarantee", value: "Bank Guarantee" },
    { label: "Fixed Deposit Receipt", value: "Fixed Deposit Receipt" },
    { label: "Account Payee Demand Draft", value: "Account Payee Demand Draft" },
    { label: "Account Payee Cheque", value: "Account Payee Cheque" },
    { label: "Insurance Surety Bonds", value: "Insurance Surety Bonds" },
    { label: "Indemnity Bond", value: "Indemnity Bond" },
    { label: "Online Payment", value: "Online Payment" },
    { label: "Others", value: "Others" }
];


export const PoDetails = [
   {
            heading: "Search PO",
            colCnt: 2,
            fieldList: [
        {
            name: "searchValue",
            label: "Search Value",
            type: "indentSearch",
      // formData.searchType === "submittedDate" ? "date" : "text"
        },
    ]
    },
     {
        heading: "Status",
        colCnt:2,
        fieldList:[
    {
        name: "processStage",
        label: "Process Stage",
        type: "text",
        disabled: true
    },
    {
        name: "status",
        label: "Status",
        type: "text",
        disabled: true
    }
        ]
    },
    {
      heading: "PO Search",
      colCnt: 4,
      fieldList: [{
        name: "poId",
        label: "PO ID",
       // type: "search",
        type: "select",
        span: 1
      }]
    },
    {
      heading: "Purchase Order Description",
      colCnt: 2,
      fieldList: [
        {
          name: "poDescription",
          label: "PO Description",
          type: "text",
          span: 2
        }
      ]
    },
    {
      heading: "Tender Details",
      colCnt: 4,
      fieldList: [
        {
          name: "tenderId",
          label: "Tender ID",
          type: "select",
          options: [],
          required: true
        },
        {
          name:"indentorName",
          label:"Indentor Name",
          type:"text",
          disabled:true,
          span: 2
        },
        {
          name: "consignesAddress",
          label: "Consignee Address",
          type: "text",
          disabled: true,
        },
        {
          name: "billingAddress",
          label: "Billing Address",
          type: "text",
          required: true,
          disabled: true, 
          span: 2
        },
       {
        name: "deliveryPeriod",
        label: "Delivery Period",
        type: "select",
        span: 2,
        options: [
          ...Array.from({ length: 20 }, (_, i) => ({
          label: `${i + 1} ${i + 1 === 1 ? "Week" : "Weeks"}`, // pluralize
          value: String(i + 1),
        })),
      ],
      },
        {
          name:"deliveryDate",
          label:"Delivery Date",
          type:"date",
          required:true
        },
        
      ]
    },
    {
      heading: "Material Details",
      name: "materialDtlList",
      colCnt: 4,
      children: [
        {
            name: "srNo",
            label: "S.No.",
            type: "custom",
            span:3,
            render: (index) => <Input value={index + 1} disabled />
        },
        {
          name: "materialCode",
          label: "Material Code",
          type: "text",
          disabled: true,
          required: true,
          span: 2
        },
        {
          name: "materialDescription",
          label: "Material Description as per indent",
          type: "text",
          disabled: true,
          required: true,
          span: 2
        },

        {
          name: "materialDescriptionQuotation",
          label: "Material Description as per Offer / quotation",
          type: "text",
          // disabled: true,
          required: true,
          span: 2
        },
        {
          name: "uom",
          label: "UOM",
          type: "text",
          disabled: true,
          required: true,
          span: 1
        },
        {
          name: "quantity",
          label: "Quantity",
          type: "text",
          required: true
        },
        {
          name:"modeOfProcurement",
          label:"Mode of Procurement",
          type:"text" ,
          disabled: true,
          span: 2
        },
        {
          name: "projectName",
          label: "Project Name",
          type: "text",
          disabled: true,
          span: 2
        },
        {
          name: "budgetCode",
          label: "Budget Code",
          type: "select",
          // disabled: true,
          required: true,
          span: 2
        },
        {
          name: "currency",
          label: "Currency",
          type: "text",
          disabled: true,
          required: true
        },
        {
          name: "rate",
          label: "Unit Rate",
          type: "text",
          required: true
        },
        {
            name: "exchangeRate",
            label: "Exchange Rate(INR) ",
            type: "text",
            span: 1
        },
        // {
        //   name:"buyBackAmount",
        //   label:"Buy Back Amount",
        //   type:"text",
        //   // required:true
        // },
        {
            name: "gst",
            label: "GST (%)",
            type: "select",
            required: true,
            options: [ ]
        },
        {
          name: "gstAmount",
          label: "GST Amount",
          type: "text",
          disabled: true,
          required: true,
        },

        {
            name: "duties",
            label: "Duties Amount (INR)",
            type: "text",
        },
        {
          name: "gstDuties",
          label: "GST on Duties",
          type: "select",
          // disabled: true,
          // required: true,
        },
        {
            name: "freightCharge",
            label: "Freight Charges Amount (INR) ",
            type: "text", 
            span: 3
        },
        {
          name: "gstFreight",
          label: "GST on Freight Charges",
          type: "select",
          // disabled: true,
          // required: true,
        },
        {
            name: "inrEquivalent",
            label: "Unit Price in INR",
            type: "text",
            disabled: true,
            span: 3
        },
        {
            name: "estimatedItemTotal",
            label: "Total Amount",
            type: "text",
            disabled: true,
            span: 3
        }

      ]
    },
    {
      heading: "Purchase Details",
      colCnt: 2,
      fieldList: [
        {
          name: "buyBackAmount",
          label: "Buy Back Amount",
          type: "text",
        },
        {
          name: "warranty",
          label: "Warranty",
          //type: "text",        
          type:"select",
          options:warrantyOptions,
        }, 
        {
          name: "ifLdClauseApplicable",
          label: "LD Clause Applicable",
          type: "select",
          options: []
        },
        {
          name: "incoTerms",
          label: "Inco Terms",
          // type: "text",  
          type: "select",
          options: incoTermsOptionsDefault,
        },
        {
          name: "paymentTerms",
          label: "Payment Terms",
          // type: "text",
          type: "select",
          options: paymentTermsOptionsDefault,
        },
        {
          name: "applicablePbgToBeSubmitted",
          label: "Applicable PBG to be Submitted",
          type: "select",
          // span: 1,
          options: [
            ...Array.from({ length: 20 }, (_, i) => ({
            label: `${i + 1}%`,
            value: String(i + 1),
          })),
          { label: "NA", value: "NA" },
          ],
        },
         {
          name: "quotationNumber",
          label: "Quotation Number",
          type: "text",
          required: true,
         // options: [],
        },
         {
          name: "quotationDate",
          label: "Quotation Date",
          type: "date",
          required: true,
         // options: [],
        }, 
         {
          name: "additionalTermsAndConditions",
          label: "Additional Terms And Conditions(ATC)",
          type: "text",
          multiline: true,
         // required: true,
         // options: [],
        }, 

        {
            name: "transporterAndFreightForWarderDetails",
            label: "Freight Forwarder",
            type: "select",
            options: countryOptions,
            span: 2,
            required: false
        },
        {
                    name: "comparativeStatementFileName",
                    label: "Comparative Statement",
                    type: "multiImage",
                    accept: ".jpg,.jpeg,.png,.gif,.webp,.pdf,.xlsx,.xls,.doc,.docx",
                    span:2,
                    //required: true,
        },
         {
                    name: "gemContractFileName",
                    label: "Gem Contract Upload",
                    // type: "multiImage",
                    type: "multiImage",
                    accept: ".jpg,.jpeg,.png,.gif,.webp,.pdf,.xlsx,.xls,.doc,.docx",
                    span:2,
                    //required: true,
        }
      ]
    },
     {
      heading: "Performance And Warranty Security",
      colCnt: 3,
      fieldList: [
        {
          name: "typeOfSecurity",
          label: "Type Of Security",
          type: "select",
          options :typeOfSecurityOptions,
         // required: true,
         // options: [],
        }, 
        {
          name: "securityNumber",
          label: "Security Number",
          type: "text",
         // required: true,
         // options: [],
        }, 
        {
          name: "securityDate",
          label: "Security Date",
          type: "date",
        },
        {
          name: "expiryDate",
          label: "Expiry Date",
          type: "date",
        },
     ]
    },
    {
      heading: "Vendor Details",
      colCnt: 3,
      fieldList: [
        {
          name: "vendorName",
          label: "Vendor Name",
          type: "select",
          disabled: true,
         required: true,
         // options: [],
        }, 
        {
          name: "vendorId",
          label: "Vendor ID",
          type: "select",
          required: true 
        },
        {
          name: "vendorAddress",
          label: "Vendor Address",
          type: "text",
          required: true,
         disabled: true,
        },
        {
          name: "vendorAccountNumber",
          label: "Vendor A/C No.",
          type: "text",
          required: true,
         disabled: true,
        },
        {
            name: "vendorsIfscCode",
            label: "Vendor IFSC Code",
            type: "text",
            required: true,
            disabled: true,
        },
        {
            name: "vendorSwiftCode",
            label: "Vendor SWIFT Code",
            type: "text",
            required: true,
            disabled: true,
        },
        {
            name: "vendorAccountName",
            label: "Bank Name",
            type: "text",
            required: true,
            disabled: true,
        }
      ]
    },
    {
      heading: "Additional Info",
      colCnt: 2,
      fieldList: [
        {
          name: "gemVendorName",
          label: "Gem Vendor Name",
          type: "text",
        },
        {
          name: "gemContractDocuments",
          label: "Gem Contract Documents",
          type: "multiImage",
          accept: ".jpg,.jpeg,.png,.gif,.webp,.pdf,.xlsx,.xls,.doc,.docx",
        }
      ]
    }
  ];