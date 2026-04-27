import { useEffect, useState } from "react";
import { apiFetch } from "../api";
import { useAuth } from "../context/AuthContext";

export default function DashboardPage() {
  const [dashboard, setDashboard] = useState(null);
  const [error, setError] = useState("");
  const { user } = useAuth();

  useEffect(() => {
    apiFetch("/dashboard")
      .then(setDashboard)
      .catch((err) => setError(err.message));
  }, []);

  return (
    <div className="d-grid gap-4">
      <section className="hero-panel">
        <div>
          <p className="eyebrow mb-2">{user?.roles?.[0]?.replace("ROLE_", "")}</p>
          <h2 className="mb-2">Welcome back, {user?.fullName}</h2>
          <p className="mb-0 text-secondary">Track secure learning flows, timed assessments, and academic performance from one dashboard.</p>
        </div>
      </section>

      {error && <div className="alert alert-danger">{error}</div>}

      <section className="row g-3">
        {dashboard &&
          Object.entries(dashboard.stats).map(([label, value]) => (
            <div key={label} className="col-md-4">
              <div className="metric-card">
                <span>{label.replace(/([A-Z])/g, " $1")}</span>
                <strong>{value}</strong>
              </div>
            </div>
          ))}
      </section>

      <section className="activity-panel">
        <h4>Recent activity</h4>
        <div className="table-responsive">
          <table className="table table-borderless align-middle">
            <thead>
              <tr>
                <th>Action</th>
                <th>Description</th>
                <th>User</th>
              </tr>
            </thead>
            <tbody>
              {dashboard?.recentActivity?.map((item, index) => (
                <tr key={`${item.action}-${index}`}>
                  <td>{item.action}</td>
                  <td>{item.description}</td>
                  <td>{item.user}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
