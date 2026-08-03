import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { apiFetch } from "../api";
import { useAuth } from "../context/AuthContext";

export default function RegisterPage() {
  const [form, setForm] = useState({
    fullName: "",
    username: "",
    email: "",
    password: "",
    roles: ["STUDENT"]
  });
  const [error, setError] = useState("");
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError("");
    try {
      const response = await apiFetch("/auth/register", {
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
          <p>Create a secure learning account for courses, timed assessments, and progress history.</p>
        </div>
      </section>

      <section className="auth-form-wrap">
        <div className="auth-card">
          <h2>Create account</h2>
          <p className="mb-4">Enter your details to start learning</p>
          {error && <div className="alert alert-danger py-2">{error}</div>}
          <form onSubmit={handleSubmit} className="d-grid gap-3">
            <input className="form-control" placeholder="Full name" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
            <input className="form-control" placeholder="Username" value={form.username} onChange={(e) => setForm({ ...form, username: e.target.value })} />
            <input className="form-control" type="email" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
            <input className="form-control" type="password" placeholder="Password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} />
            <select className="form-select" value={form.roles[0]} onChange={(e) => setForm({ ...form, roles: [e.target.value] })}>
              <option value="STUDENT">Student</option>
              <option value="INSTRUCTOR">Instructor</option>
            </select>
            <button className="btn btn-primary">Sign Up</button>
          </form>
          <p className="mt-4 mb-0 text-center small">
            Already have an account? <Link className="fw-bold" to="/login">Sign in</Link>
          </p>
        </div>
      </section>
    </div>
  );
}
