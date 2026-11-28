import { useEffect, useState } from "react";
import api, { getErrorMessage, money } from "../api";

export default function Dashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    api.get("/dashboard")
      .then((res) => setData(res.data))
      .catch((err) => setError(getErrorMessage(err)));
  }, []);

  if (error) return <div className="alert alert-error">{error}</div>;
  if (!data) return <p>Loading dashboard...</p>;

  const cards = [
    { label: "Total Chit Groups", value: data.totalGroups },
    { label: "Total Members", value: data.totalMembers },
    { label: "Active Chit Groups", value: data.activeGroups },
    { label: "Completed Chit Groups", value: data.completedGroups },
    { label: "Total Monthly Collections", value: money(data.totalCollections) },
    { label: "Pending Collections", value: money(data.pendingCollections), note: data.pendingCount + " pending payments" },
  ];

  return (
    <>
      <h1>Dashboard</h1>
      <div className="cards">
        {cards.map((c) => (
          <div className="card" key={c.label}>
            <span className="card-label">{c.label}</span>
            <strong className="card-value">{c.value}</strong>
            {c.note && <small className="muted">{c.note}</small>}
          </div>
        ))}
      </div>

      <h2>Recent Auctions</h2>
      <div className="table-wrap">
        <table>
          <thead>
            <tr><th>Chit Group</th><th>Winner</th><th>Bid Amount</th><th>Date</th></tr>
          </thead>
          <tbody>
            {data.recentAuctions.length === 0 && (
              <tr><td colSpan="4" className="empty">No auctions yet</td></tr>
            )}
            {data.recentAuctions.map((a) => (
              <tr key={a.id}>
                <td>{a.chitGroup.groupName}</td>
                <td>{a.winner.name}</td>
                <td>{money(a.bidAmount)}</td>
                <td>{a.auctionDate}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
