import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { apiFetch } from "../api";
import { useAuth } from "../context/AuthContext";

export default function LoginPage() {
  const [form, setForm] = useState({ username: "", password: "" });
  const [error, setError] = useState("");
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError("");
    try {
      const response = await apiFetch("/auth/login", {
        method: "POST",
        body: JSON.stringify(form)
      });
      login(response);
      navigate("/");
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="auth-page">
      <section className="auth-hero">
        <div className="auth-hero-content">
          <div className="auth-brand-icon">[]</div>
          <h1>Secure E-Learning Course and Assessment Platform</h1>
          <p>Join thousands of students and instructors in a secure, intuitive, and powerful learning environment.</p>
        </div>
      </section>

      <section className="auth-form-wrap">
        <div className="auth-card">
          <h2>Welcome back</h2>
          <p className="mb-4">Enter your credentials to access your dashboard</p>
          {error && <div className="alert alert-danger py-2">{error}</div>}
          <form onSubmit={handleSubmit} className="d-grid gap-3">
            <label className="d-grid gap-1">
              <span className="small fw-bold">Email</span>
              <input
                className="form-control"
                placeholder="john@example.com"
                value={form.username}
                onChange={(e) => setForm({ ...form, username: e.target.value })}
              />
            </label>
            <label className="d-grid gap-1">
              <span className="small fw-bold">Password</span>
              <input
                className="form-control"
                type="password"
                value={form.password}
                onChange={(e) => setForm({ ...form, password: e.target.value })}
              />
            </label>
            <button className="btn btn-primary mt-1">Sign In</button>
          </form>
          <p className="mt-4 mb-0 text-center small">
            Don't have an account? <Link className="fw-bold" to="/register">Sign up</Link>
          </p>
        </div>
      </section>
    </div>
  );
}
