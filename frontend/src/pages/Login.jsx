import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api, { getErrorMessage } from "../api";

export default function Login() {
  const navigate = useNavigate();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");

    if (!username.trim() || !password.trim()) {
      setError("Please enter both username and password");
      return;
    }

    try {
      setLoading(true);
      await api.post("/auth/login", { username: username.trim(), password });
      localStorage.setItem("admin", "true");
      navigate("/");
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="login-page">
      {/* Left: brand and quote */}
      <div className="login-info">
        <h1>Chit Fund Manager</h1>
        <p className="login-quote">
          Small savings, shared together, build big dreams.<br />
          Trust grows when every member wins.
        </p>
      </div>

      {/* Right: login card */}
      <form className="login-card" onSubmit={handleSubmit}>
        <h2>Admin Login</h2>
        <p className="muted" style={{ textAlign: "center", marginTop: 0 }}>
          Sign in to continue
        </p>

        {error && <div className="alert alert-error">{error}</div>}

        <label>Username</label>
        <input value={username} onChange={(e) => setUsername(e.target.value)} placeholder="admin" />

        <label>Password</label>
        <input type="password" value={password} onChange={(e) => setPassword(e.target.value)}
               placeholder="Enter password" />

        <button className="btn btn-primary" disabled={loading}>
          {loading ? "Signing in..." : "Login"}
        </button>
      </form>
    </div>
  );
}