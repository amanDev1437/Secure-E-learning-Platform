import { Link, NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Layout({ children }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  const isStudent = user?.roles?.includes("ROLE_STUDENT");

  return (
    <div className="app-shell">
      <nav className="navbar navbar-expand-lg navbar-dark app-nav">
        <div className="container">
          <Link to="/" className="navbar-brand fw-semibold">
            SecureLearn
          </Link>
          <button className="navbar-toggler" data-bs-toggle="collapse" data-bs-target="#mainNav">
            <span className="navbar-toggler-icon" />
          </button>
          <div className="collapse navbar-collapse" id="mainNav">
            <div className="navbar-nav ms-auto gap-lg-2">
              <NavLink to="/" className="nav-link">Dashboard</NavLink>
              <NavLink to="/courses" className="nav-link">Courses</NavLink>
              {isStudent && <NavLink to="/reports" className="nav-link">Reports</NavLink>}
              <button className="btn btn-sm btn-outline-light ms-lg-3" onClick={handleLogout}>Logout</button>
            </div>
          </div>
        </div>
      </nav>
      <main className="container py-4">{children}</main>
    </div>
  );
}
