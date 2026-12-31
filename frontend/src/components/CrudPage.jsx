import { useEffect, useState } from "react";
import api, { getErrorMessage } from "../api";


function getValue(obj, path) {
  return path.split(".").reduce((o, key) => (o ? o[key] : undefined), obj);
}

function setValue(obj, path, value) {
  const keys = path.split(".");
  const copy = { ...obj };
  let current = copy;
  keys.forEach((key, i) => {
    if (i === keys.length - 1) {
      current[key] = value;
    } else {
      current[key] = { ...(current[key] || {}) };
      current = current[key];
    }
  });
  return copy;
}


function buildPayload(form) {
  const payload = { ...form };
  Object.keys(payload).forEach((key) => {
    const v = payload[key];
    if (v && typeof v === "object" && "id" in v && v.id === "") {
      payload[key] = null;
    }
  });
  return payload;
}

export default function CrudPage({
  title, endpoint, columns, fields,
  searchParam, searchPlaceholder,
  addLabel = "Add New", deleteLabel = "Delete", deleteConfirm = "Are you sure you want to delete this record?",
}) {
  const [rows, setRows] = useState([]);
  const [search, setSearch] = useState("");
  const [form, setForm] = useState({});
  const [editingId, setEditingId] = useState(null);
  const [showForm, setShowForm] = useState(false);
  const [options, setOptions] = useState({});
  const [suggestions, setSuggestions] = useState({});
  const [message, setMessage] = useState(null);
  const [loading, setLoading] = useState(true);

  async function loadRows(keyword = "") {
    setLoading(true);
    try {
      const params = keyword ? { [searchParam]: keyword } : {};
      const res = await api.get(endpoint, { params });
      setRows(res.data);
    } catch (err) {
      setMessage({ type: "error", text: getErrorMessage(err) });
    } finally {
      setLoading(false);
    }
  }

  
  useEffect(() => {
    loadRows();
    fields.filter((f) => f.suggestFrom).forEach(async (f) => {
      try {
        const res = await api.get(f.suggestFrom.url);
        setSuggestions((prev) => ({ ...prev, [f.name]: res.data }));
      } catch (err) {
        setMessage({ type: "error", text: getErrorMessage(err) });
      }
    });
    fields.filter((f) => f.optionsFrom).forEach(async (f) => {
      try {
        const res = await api.get(f.optionsFrom.url);
        const list = res.data.map((item) => ({ value: item.id, label: f.optionsFrom.label(item) }));
        setOptions((prev) => ({ ...prev, [f.name]: list }));
      } catch (err) {
        setMessage({ type: "error", text: getErrorMessage(err) });
      }
    });
    
  }, []);

  function openAdd() {
    const initial = {};
    fields.forEach((f) => {
      if (f.default !== undefined) initial[f.name] = f.default;
    });
    setForm(initial);
    setEditingId(null);
    setMessage(null);
    setShowForm(true);
  }

  function openEdit(row) {
    setForm(JSON.parse(JSON.stringify(row)));
    setEditingId(row.id);
    setMessage(null);
    setShowForm(true);
  }

  function closeForm() {
    setShowForm(false);
    setEditingId(null);
  }

  function handleChange(field, raw) {
    let value = raw;
    if (field.type === "select" && field.name.endsWith(".id") && raw !== "") {
      value = Number(raw);
    }
    // picking a suggestion also fills the related fields
    const match = field.suggestFrom
      && (suggestions[field.name] || []).find((s) => s[field.suggestFrom.key] === value);
    setForm((prev) => ({ ...setValue(prev, field.name, value), ...(match ? field.suggestFrom.fill(match) : {}) }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    try {
      const payload = buildPayload(form);
      if (editingId) {
        await api.put(`${endpoint}/${editingId}`, payload);
        setMessage({ type: "success", text: `${title} updated successfully` });
      } else {
        await api.post(endpoint, payload);
        setMessage({ type: "success", text: `${title} added successfully` });
      }
      closeForm();
      setSearch("");
      loadRows();
    } catch (err) {
      setMessage({ type: "error", text: getErrorMessage(err) });
    }
  }

  async function handleDelete(id) {
    if (!window.confirm(deleteConfirm)) return;
    try {
      const res = await api.delete(`${endpoint}/${id}`);
      setMessage({ type: "success", text: res.data.message });
      loadRows(search);
    } catch (err) {
      setMessage({ type: "error", text: getErrorMessage(err) });
    }
  }

  function handleSearch(e) {
    e.preventDefault();
    loadRows(search.trim());
  }

  function clearSearch() {
    setSearch("");
    loadRows();
  }

  function renderInput(field) {
    const value = getValue(form, field.name) ?? "";

    if (field.type === "select") {
      const list = field.options
        ? field.options.map((o) => ({ value: o, label: o }))
        : options[field.name] || [];
      return (
        <select value={value} required={field.required}
                onChange={(e) => handleChange(field, e.target.value)}>
          <option value="">-- Select --</option>
          {list.map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
        </select>
      );
    }

    if (field.type === "textarea") {
      return <textarea rows="2" value={value} required={field.required}
                       onChange={(e) => handleChange(field, e.target.value)} />;
    }

    if (field.suggestFrom) {
      const listId = `${field.name}-list`;
      return (
        <>
          <input list={listId} value={value} required={field.required} placeholder="Type or pick a template"
                 onChange={(e) => handleChange(field, e.target.value)} />
          <datalist id={listId}>
            {(suggestions[field.name] || []).map((s) => <option key={s.id} value={s[field.suggestFrom.key]} />)}
          </datalist>
        </>
      );
    }

    return (
      <input type={field.type || "text"} value={value} required={field.required}
             min={field.min} step={field.step} pattern={field.pattern} title={field.patternMessage}
             maxLength={field.maxLength}
             onChange={(e) => handleChange(field, e.target.value)} />
    );
  }

  return (
    <>
      <div className="page-head">
        <h1>{title}</h1>
        <button className="btn btn-primary" onClick={openAdd}>+ {addLabel}</button>
      </div>

      {message && (
        <div className={`alert alert-${message.type}`}>
          {message.text}
          <button className="alert-close" onClick={() => setMessage(null)}>×</button>
        </div>
      )}

      <form className="search-bar" onSubmit={handleSearch}>
        <input value={search} placeholder={searchPlaceholder}
               onChange={(e) => setSearch(e.target.value)} />
        <button className="btn btn-primary">Search</button>
        <button type="button" className="btn btn-light" onClick={clearSearch}>Clear</button>
      </form>

      {showForm && (
        <form className="form-card" onSubmit={handleSubmit}>
          <h3>{editingId ? `Edit ${title}` : addLabel}</h3>
          <div className="form-grid">
            {fields.map((f) => (
              <div className="form-field" key={f.name}>
                <label>{f.label}{f.required && <span className="req"> *</span>}</label>
                {renderInput(f)}
              </div>
            ))}
          </div>
          <div className="form-actions">
            <button className="btn btn-primary">{editingId ? "Update" : "Save"}</button>
            <button type="button" className="btn btn-light" onClick={closeForm}>Cancel</button>
          </div>
        </form>
      )}

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>#</th>
              {columns.map((c) => <th key={c.label}>{c.label}</th>)}
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {loading && <tr><td colSpan={columns.length + 2} className="empty">Loading...</td></tr>}
            {!loading && rows.length === 0 && (
              <tr><td colSpan={columns.length + 2} className="empty">No records found</td></tr>
            )}
            {!loading && rows.map((row, index) => (
              <tr key={row.id}>
                <td>{index + 1}</td>
                {columns.map((c) => (
                  <td key={c.label}>{c.render ? c.render(row) : getValue(row, c.key) ?? "-"}</td>
                ))}
                <td className="actions">
                  <button className="btn btn-small" onClick={() => openEdit(row)}>Edit</button>
                  <button className="btn btn-small btn-danger" onClick={() => handleDelete(row.id)}>
                    {deleteLabel}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  );
}
