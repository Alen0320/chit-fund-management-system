import CrudPage from "../components/CrudPage.jsx";
import { money } from "../api";

const columns = [
  { label: "Member", key: "member.name" },
  { label: "Chit Group", key: "chitGroup.groupName" },
  { label: "Installment", render: (r) => money(r.installmentAmount) },
  { label: "Payment Date", key: "paymentDate" },
  { label: "Mode", key: "paymentMode" },
  { label: "Status", render: (r) => <span className={`badge badge-${r.paymentStatus.toLowerCase()}`}>{r.paymentStatus}</span> },
];

const fields = [
  { name: "member.id", label: "Member", type: "select", required: true,
    optionsFrom: { url: "/members", label: (m) => `${m.name} (${m.mobile})` } },
  { name: "chitGroup.id", label: "Chit Group", type: "select", required: true,
    optionsFrom: { url: "/groups", label: (g) => g.groupName } },
  { name: "installmentAmount", label: "Installment Amount", type: "number", min: 1, step: "0.01", required: true },
  { name: "paymentDate", label: "Payment Date", type: "date", required: true },
  { name: "paymentMode", label: "Payment Mode", type: "select", required: true,
    options: ["CASH", "UPI", "CARD", "BANK TRANSFER"] },
  { name: "paymentStatus", label: "Payment Status", type: "select", required: true,
    options: ["PAID", "PENDING"], default: "PAID" },
];

export default function Collections() {
  return (
    <CrudPage
      title="Collection"
      endpoint="/collections"
      columns={columns}
      fields={fields}
      searchParam="keyword"
      searchPlaceholder="Search by member or group name"
      addLabel="Record Collection"
      deleteConfirm="Delete this collection record?"
    />
  );
}
