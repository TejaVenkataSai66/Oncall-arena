import { useEffect, useRef } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function OAuthCallbackPage() {
    const [params] = useSearchParams();
    const { loginWithToken } = useAuth();
    const navigate = useNavigate();
    const handledRef = useRef(false);

    useEffect(() => {
        if (handledRef.current) return;
        handledRef.current = true;

        const token = params.get("token");
        if (token) {
            Promise.resolve(loginWithToken(token)).finally(() => {
                navigate("/library", { replace: true });
            });
        } else {
            navigate("/login", { replace: true });
        }
    }, [params, loginWithToken, navigate]);

    return <div className="container">Signing you in...</div>;
}