import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function Navbar() {
    const { user, logout } = useAuth();
    const navigate = useNavigate();

    const handleLogout = () => {
        logout();
        navigate("/login");
    };

    return (
        <nav className="navbar">
            <Link to="/library" className="brand">OnCall Arena</Link>
            {user && (
                <div className="nav-links">
                    <Link to="/library">Incidents</Link>
                    <Link to="/history">History</Link>
                    <Link to="/analytics">Analytics</Link>
                    <Link to="/leaderboard">Leaderboard</Link>
                    {user?.role === "ADMIN" && <Link to="/admin">Admin</Link>}
                    <span className="user-pill">{user.name} ({user.role})</span>
                    <button onClick={handleLogout} className="btn-secondary">Logout</button>
                </div>
            )}
        </nav>
    );
}