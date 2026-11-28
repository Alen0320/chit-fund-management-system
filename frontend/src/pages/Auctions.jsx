import CrudPage from "../components/CrudPage.jsx";
import { money } from "../api";

const columns = [
  { label: "Chit Group", key: "chitGroup.groupName" },
  { label: "Winner", key: "winner.name" },
  { label: "Bid Amount", render: (r) => money(r.bidAmount) },
  { label: "Auction Date", key: "auctionDate" },
];

const fields = [
  { name: "chitGroup.id", label: "Chit Group", type: "select", required: true,
    optionsFrom: { url: "/groups", label: (g) => g.groupName } },
  { name: "winner.id", label: "Auction Winner", type: "select", required: true,
    optionsFrom: { url: "/members", label: (m) => `${m.name} - ${m.chitGroup ? m.chitGroup.groupName : "no group"}` } },
  { name: "bidAmount", label: "Bid Amount", type: "number", min: 1, step: "0.01", required: true },
  { name: "auctionDate", label: "Auction Date", type: "date", required: true },
];

export default function Auctions() {
  return (
    <CrudPage
      title="Auction"
      endpoint="/auctions"
      columns={columns}
      fields={fields}
      searchParam="keyword"
      searchPlaceholder="Search by group or winner name"
      addLabel="Create Auction"
      deleteConfirm="Delete this auction?"
    />
  );
}
