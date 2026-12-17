// import { Form, Select } from 'antd'
// import React from 'react'

// const CustomSelect = ({name, label, required, options, disabled, onChange, multiselect, className}) => {

//     const handleChange = (value) => {
//         if (onChange) {
//             onChange(name, value)
//         }
//     }
//   return (
//     <Form.Item name={name} label={label} required={required} className={className}>
//       <Select options={options} onChange={handleChange} disabled={disabled} mode={multiselect ? 'multiple' : 'default'} />
//     </Form.Item>
//   )
// }

// export default CustomSelect


import { Form, Select } from 'antd';
import React from 'react';

const getIdParts = (id = '') => {
  const match = String(id).match(/^(.*?)(\d+)(?:\/(\d+))?$/);

  return match
    ? {
        prefix: match[1],
        base: Number(match[2]),
        version: Number(match[3] || 0),
      }
    : {
        prefix: String(id),
        base: -1,
        version: 0,
      };
};

const sortDocumentIds = (options = []) =>
  [...options].sort((a, b) => {
    const A = getIdParts(a.value);
    const B = getIdParts(b.value);

    return (
      B.base - A.base ||
      B.version - A.version ||
      A.prefix.localeCompare(B.prefix)
    );
  });

const CustomSelect = ({
  name,
  label,
  required,
  options = [],
  disabled,
  onChange,
  multiselect,
  className,
  sortByDocumentId = false,
}) => {
  const handleChange = (value) => {
    if (onChange) {
      onChange(name, value);
    }
  };

  const displayedOptions = sortByDocumentId
    ? sortDocumentIds(options)
    : options;

  return (
    <Form.Item
      name={name}
      label={label}
      required={required}
      className={className}
    >
      <Select
        options={displayedOptions}
        onChange={handleChange}
        disabled={disabled}
        mode={multiselect ? 'multiple' : 'default'}
      />
    </Form.Item>
  );
};

export default CustomSelect;
export { sortDocumentIds };