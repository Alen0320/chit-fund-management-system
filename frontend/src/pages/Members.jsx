import CrudPage from "../components/CrudPage.jsx";

const columns = [
  { label: "Name", key: "name" },
  { label: "Mobile", key: "mobile" },
  { label: "Email", key: "email" },
  { label: "Address", key: "address" },
  { label: "Chit Group", render: (r) => (r.chitGroup ? r.chitGroup.groupName : "Not assigned") },
];

const fields = [
  { name: "name", label: "Member Name", required: true },
  { name: "mobile", label: "Mobile Number", required: true, pattern: "[6-9][0-9]{9}",
    patternMessage: "Enter a valid 10-digit mobile number", maxLength: 10 },
  { name: "email", label: "Email Address", type: "email", required: true },
  { name: "address", label: "Address", type: "textarea", required: true },
  { name: "chitGroup.id", label: "Chit Group", type: "select",
    optionsFrom: { url: "/groups", label: (g) => g.groupName } },
];

export default function Members() {
  return (
    <CrudPage
      title="Member"
      endpoint="/members"
      columns={columns}
      fields={fields}
      searchParam="keyword"
      searchPlaceholder="Search by name, mobile or email"
      addLabel="Add Member"
      deleteConfirm="Delete this member?"
    />
  );
}
