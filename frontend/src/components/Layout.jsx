import { Link, NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

function roleLabel(user) {
  return user?.roles?.[0]?.replace("ROLE_", "").toLowerCase().replace(/^\w/, (char) => char.toUpperCase()) || "Student";
}

function initials(name = "") {
  return name.trim().charAt(0).toUpperCase() || "R";
}

export default function Layout({ children }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate("/login");
  };

  return (
    <div className="app-shell">
      <header className="app-nav">
        <div className="nav-inner">
          <Link to="/" className="brand-mark" aria-label="Secure E-Learning home">
            <span className="brand-icon">[]</span>
            <span className="brand-text">Secure E-Learning</span>
          </Link>

          <nav className="nav-links" aria-label="Primary navigation">
            <NavLink to="/" className="nav-link-clean">
              <span className="grid-icon" aria-hidden="true">
                <span />
                <span />
                <span />
                <span />
              </span>
              Dashboard
            </NavLink>
            <NavLink to="/courses" className="nav-link-clean">
              Courses
            </NavLink>
            {user?.roles?.includes("ROLE_STUDENT") && (
              <NavLink to="/reports" className="nav-link-clean">
                History
              </NavLink>
            )}
          </nav>

          <div className="user-menu">
            <div className="user-copy">
              <strong>{user?.fullName || "Rahul Kumar"}</strong>
              <span>{roleLabel(user)}</span>
            </div>
            <div className="avatar" aria-hidden="true">{initials(user?.fullName)}</div>
            <button className="logout-button" type="button" onClick={handleLogout} aria-label="Logout" title="Logout">
              -&gt;
            </button>
          </div>
        </div>
      </header>
      <main className="app-main">{children}</main>
    </div>
  );
}
