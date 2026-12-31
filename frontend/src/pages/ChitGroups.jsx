import CrudPage from "../components/CrudPage.jsx";
import { money } from "../api";

const columns = [
  { label: "Group Name", key: "groupName" },
  { label: "Chit Amount", render: (r) => money(r.chitAmount) },
  { label: "Monthly Installment", render: (r) => money(r.monthlyInstallment) },
  { label: "Members", key: "numberOfMembers" },
  { label: "Duration", render: (r) => r.durationMonths + " months" },
  { label: "Start Date", key: "startDate" },
  { label: "Status", render: (r) => <span className={`badge badge-${r.status.toLowerCase()}`}>{r.status}</span> },
];

const fields = [
  { name: "groupName", label: "Group Name", required: true,
    suggestFrom: {
      url: "/templates",
      key: "name",
      fill: (t) => ({
        templateName: t.name,
        chitAmount: t.schemeAmount,
        numberOfMembers: t.members,
        durationMonths: t.installments,
        monthlyInstallment: Math.round((t.schemeAmount / t.members) * 100) / 100,
      }),
    } },
  { name: "chitAmount", label: "Chit Amount", type: "number", min: 1, step: "0.01", required: true },
  { name: "monthlyInstallment", label: "Monthly Installment", type: "number", min: 1, step: "0.01", required: true },
  { name: "numberOfMembers", label: "Number of Members", type: "number", min: 1, required: true },
  { name: "durationMonths", label: "Duration (Months)", type: "number", min: 1, required: true },
  { name: "startDate", label: "Start Date", type: "date", required: true },
  { name: "status", label: "Status", type: "select", options: ["UPCOMING", "ACTIVE", "COMPLETED"], required: true },
];

export default function ChitGroups() {
  return (
    <CrudPage
      title="Chit Group"
      endpoint="/groups"
      columns={columns}
      fields={fields}
      searchParam="name"
      searchPlaceholder="Search chit group by name"
      addLabel="Add Chit Group"
      deleteConfirm="Delete this chit group?"
    />
  );
}
