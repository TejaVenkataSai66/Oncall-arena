import { useEffect } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function OAuthCallbackPage() {
    const [params] = useSearchParams();
    const { loginWithToken } = useAuth();
    const navigate = useNavigate();

    useEffect(() => {
        const token = params.get("token");
        if (token) {
            loginWithToken(token);
            navigate("/library", { replace: true });
        } else {
            navigate("/login", { replace: true });
        }
    }, [params, loginWithToken, navigate]);

    return <div className="container">Signing you in...</div>;
}