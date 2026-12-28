import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { API_URL, apiFetch } from "../api/client";
import { useAuth } from "../context/AuthContext";

export default function LoginPage() {
    const [isRegister, setIsRegister] = useState(false);
    const [name, setName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");
    const { loginWithToken } = useAuth();
    const navigate = useNavigate();

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");
        setSuccess("");
        try {
            const path = isRegister ? "/api/auth/register" : "/api/auth/login";
            const body = isRegister ? { name, email, password } : { email, password };
            const res = await apiFetch(path, { method: "POST", body: JSON.stringify(body) });

            if (isRegister) {
                setIsRegister(false);
                setName("");
                setPassword("");
                setSuccess("Account created! Please sign in.");
                return;
            }

            loginWithToken(res.token);
            navigate("/library");
        } catch (err) {
            setError(err.message);
        }
    };

    const handleGuest = async () => {
        setError("");
        setSuccess("");
        try {
            const res = await apiFetch("/api/auth/guest", { method: "POST" });
            loginWithToken(res.token);
            navigate("/library");
        } catch (err) {
            setError(err.message);
        }
    };

    const toggleMode = () => {
        setError("");
        setSuccess("");
        setIsRegister(!isRegister);
    };

    return (
        <div className="container" style={{ maxWidth: 420 }}>
            <div className="card">
                <h2>{isRegister ? "Create Account" : "Sign In to OnCall Arena"}</h2>
                {error && <div className="error">{error}</div>}
                {success && (
                    <div style={{ color: "#22c55e", marginBottom: "0.75rem", textAlign: "center" }}>
                        {success}
                    </div>
                )}
                <form onSubmit={handleSubmit}>
                    {isRegister && (
                        <input placeholder="Your name" value={name} onChange={(e) => setName(e.target.value)} required />
                    )}
                    <input type="email" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} required />
                    <input type="password" placeholder="Password" value={password} onChange={(e) => setPassword(e.target.value)} required />
                    <button type="submit" className="btn-primary" style={{ width: "100%" }}>
                        {isRegister ? "Register" : "Login"}
                    </button>
                </form>

                <button onClick={handleGuest} className="btn-secondary" style={{ width: "100%", marginTop: "0.6rem" }}>
                    Try as Guest
                </button>

                <a href={`${API_URL}/oauth2/authorization/google`} className="btn-google">
                    Sign in with Google
                </a>

                <p style={{ marginTop: "1rem", textAlign: "center" }}>
                    <button className="btn-secondary" onClick={toggleMode}>
                        {isRegister ? "Already have an account? Login" : "New here? Create an account"}
                    </button>
                </p>
            </div>
        </div>
    );
}