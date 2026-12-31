import { useEffect, useState } from "react";
import api, { getErrorMessage, money } from "../api";

// local date (toISOString would give yesterday before 5:30 am in India)
const today = () => new Date().toLocaleDateString("en-CA");
const label = (m) => `MEM-${m.id} - ${m.name}`;

export default function Payments() {
  const [members, setMembers] = useState([]);
  const [collections, setCollections] = useState([]);
  const [text, setText] = useState("");
  const [form, setForm] = useState({ date: today(), amount: "", mode: "", agent: "", receivedBy: "" });
  const [rows, setRows] = useState([]);
  const [message, setMessage] = useState("");

  async function load() {
    try {
      const [m, c] = await Promise.all(["/members", "/collections"].map((u) => api.get(u)));
      setMembers(m.data); setCollections(c.data);
    } catch (e) { setMessage(getErrorMessage(e)); }
  }
  useEffect(() => { load(); }, []);

  const member = members.find((m) => label(m) === text);
  const group = member?.chitGroup;
  const pending = collections
    .filter((c) => group && c.member.id === member.id && c.chitGroup.id === group.id && c.paymentStatus === "PENDING")
    .reduce((sum, c) => sum + Number(c.installmentAmount), 0);
  const set = (key) => (e) => setForm({ ...form, [key]: e.target.value });
  const clear = () => { setText(""); setForm({ ...form, amount: "" }); };

  function add(e) {
    e.preventDefault();
    if (!group) return setMessage("Pick a member who is enrolled in a chit group");
    if (rows.some((r) => r.memberId === member.id)) return setMessage("This member is already in the table");
    setRows([...rows, { ...form, amount: Number(form.amount), memberId: member.id,
      name: member.name }]);
    setMessage(""); clear();
  }

  async function save() {
    try {
      await api.post("/payments", rows);
      setRows([]); setMessage("Payments saved"); load();
    } catch (e) { setMessage(getErrorMessage(e)); }
  }

  return (
    <>
      <div className="page-head"><h1>Create Member Payments</h1></div>
      {message && <div className="alert alert-success">{message}</div>}
      <form className="form-card" onSubmit={add}>
        <div className="form-grid">
          <div><label>Member</label>
            <input required list="member-list" placeholder="Type a name or ID" value={text}
              onChange={(e) => setText(e.target.value)} />
            <datalist id="member-list">{members.map((m) => <option key={m.id} value={label(m)} />)}</datalist></div>
          <div><label>Date of Payment</label><input type="date" required value={form.date} onChange={set("date")} /></div>
          <div><label>Payment Category</label><input value="CHIT" readOnly /></div>
          <div><label>Pending Amount</label><input readOnly value={money(pending)} /></div>
          <div><label>Amount To Pay</label>
            <input type="number" min="1" step="0.01" required value={form.amount} onChange={set("amount")} /></div>
          <div><label>Payment Mode</label>
            <select required value={form.mode} onChange={set("mode")}>
              <option value="">Select Payment Mode</option>
              {["CASH", "UPI", "CARD", "BANK TRANSFER"].map((m) => <option key={m}>{m}</option>)}
            </select></div>
          <div><label>Agent</label><input value={form.agent} onChange={set("agent")} /></div>
          <div><label>Payment Received By</label>
            <input required placeholder="Office or bank account" value={form.receivedBy} onChange={set("receivedBy")} /></div>
        </div>
        <div className="form-actions">
          <button className="btn btn-primary">Add To Table</button>
          <button type="button" className="btn btn-light" onClick={clear}>Clear Form</button>
        </div>
      </form>

      <div className="table-wrap">
        <table>
          <thead><tr>{["S.No", "Name", "Total Paid", "Mode", "Receiver", "Action"].map((h) => <th key={h}>{h}</th>)}</tr></thead>
          <tbody>
            {rows.map((r, i) => (
              <tr key={r.memberId}>
                <td>{i + 1}</td><td>{r.name}</td><td>{money(r.amount)}</td>
                <td>{r.mode}</td><td>{r.receivedBy}</td>
                <td><button className="btn btn-small btn-danger"
                  onClick={() => setRows(rows.filter((x) => x !== r))}>Remove</button></td>
              </tr>
            ))}
            {rows.length === 0 && <tr><td colSpan="6" className="empty">No member payments</td></tr>}
          </tbody>
        </table>
      </div>
      <div className="form-actions">
        <button className="btn btn-light" disabled={!rows.length} onClick={() => setRows([])}>Clear All ({rows.length})</button>
        <button className="btn btn-primary" disabled={!rows.length} onClick={save}>Save All</button>
      </div>
    </>
  );
}
