import { useEffect, useState } from "react";
import api, { getErrorMessage, money } from "../api";

const blank = { name: "", schemeAmount: "", installments: "", members: "", commission: "5" };
const inputs = [["name", "Template Name"], ["schemeAmount", "Scheme Amount"],
  ["installments", "Number Of Installment"], ["members", "Total Members"], ["commission", "Commission (%)"]];

export default function Templates() {
  const [form, setForm] = useState(blank);
  const [discounts, setDiscounts] = useState([]);
  const [saved, setSaved] = useState([]);
  const [message, setMessage] = useState("");

  const load = () => api.get("/templates").then((r) => setSaved(r.data))
    .catch((e) => setMessage(getErrorMessage(e)));
  useEffect(() => { load(); }, []);

  const scheme = Number(form.schemeAmount);
  const fee = (scheme * Number(form.commission)) / 100;
  const schedule = discounts.map((d, i) => {
    const discount = Number(d);
    const dividend = Math.max(discount - fee, 0) / Number(form.members);
    return { sno: i + 1, discount, auctionAmount: scheme - discount,
      installment: Math.round((scheme / Number(form.members) - dividend) * 100) / 100 };
  });

  function view(e) {
    e.preventDefault();
    setDiscounts(Array(Number(form.installments)).fill(""));
  }

  async function save() {
    if (schedule.some((r) => r.discount < 0 || r.discount > scheme)) {
      return setMessage("Discount must be between 0 and the scheme amount");
    }
    try {
      await api.post("/templates", { ...form, schedule });
      setForm(blank); setDiscounts([]); setMessage("Template saved"); load();
    } catch (e) { setMessage(getErrorMessage(e)); }
  }

  async function remove(id) {
    if (!window.confirm("Delete this template?")) return;
    try { await api.delete(`/templates/${id}`); load(); }
    catch (e) { setMessage(getErrorMessage(e)); }
  }

  return (
    <>
      <div className="page-head"><h1>Create New Template</h1></div>
      {message && <div className="alert alert-success">{message}</div>}
      <form className="form-card" onSubmit={view}>
        <div className="form-grid">
          {inputs.map(([key, label]) => (
            <div key={key}>
              <label>{label}</label>
              <input required value={form[key]} type={key === "name" ? "text" : "number"}
                min={key === "commission" ? 0 : 1} step={key === "commission" ? "0.01" : "1"}
                max={key === "installments" ? 120 : undefined}
                onChange={(e) => { setForm({ ...form, [key]: e.target.value }); setDiscounts([]); }} />
            </div>
          ))}
        </div>
        <div className="form-actions"><button className="btn btn-primary">View Template</button></div>
      </form>

      {schedule.length > 0 && (
        <div className="table-wrap">
          <table>
            <thead><tr><th>S.No</th><th>Monthly Installment</th><th>Discount</th><th>Auction Amount</th></tr></thead>
            <tbody>
              {schedule.map((r, i) => (
                <tr key={r.sno}>
                  <td>{r.sno}</td>
                  <td>{money(r.installment)}</td>
                  <td><input type="number" min="0" value={discounts[i]}
                    onChange={(e) => setDiscounts(discounts.map((d, j) => (j === i ? e.target.value : d)))} /></td>
                  <td>{money(r.auctionAmount)}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <button className="btn btn-primary" onClick={save}>Save Template</button>
        </div>
      )}

      <h2>Saved Templates</h2>
      <div className="table-wrap">
        <table>
          <tbody>
            {saved.map((t) => (
              <tr key={t.id}>
                <td>{t.name}</td><td>{money(t.schemeAmount)}</td><td>{t.installments} installments</td>
                <td><button className="btn btn-small btn-danger" onClick={() => remove(t.id)}>Delete</button></td>
              </tr>
            ))}
            {saved.length === 0 && <tr><td className="empty">No templates yet</td></tr>}
          </tbody>
        </table>
      </div>
    </>
  );
}
