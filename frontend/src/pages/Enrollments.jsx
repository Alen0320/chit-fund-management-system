import CrudPage from "../components/CrudPage.jsx";

const columns = [
  { label: "Member", key: "name" },
  { label: "Mobile", key: "mobile" },
  { label: "Email", key: "email" },
  { label: "Enrolled In", key: "chitGroup.groupName" },
  { label: "Monthly Installment", render: (r) => "₹" + Number(r.chitGroup.monthlyInstallment).toLocaleString("en-IN") },
];

const fields = [
  { name: "name", label: "Member Name", required: true },
  { name: "mobile", label: "Mobile Number", required: true, pattern: "[6-9][0-9]{9}",
    patternMessage: "Enter a valid 10-digit mobile number", maxLength: 10 },
  { name: "email", label: "Email Address", type: "email", required: true },
  { name: "address", label: "Address", type: "textarea", required: true },
  { name: "chitGroup.id", label: "Chit Group", type: "select", required: true,
    optionsFrom: { url: "/groups", label: (g) => `${g.groupName} (${g.status})` } },
];

export default function Enrollments() {
  return (
    <CrudPage
      title="Enrollment"
      endpoint="/enrollments"
      columns={columns}
      fields={fields}
      searchParam="keyword"
      searchPlaceholder="Search by member name, mobile or group"
      addLabel="Enroll Member"
      deleteLabel="Remove"
      deleteConfirm="Remove this member from the chit group? The member record will be kept."
    />
  );
}
