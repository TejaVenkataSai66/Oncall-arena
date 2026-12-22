import { createContext, useContext, useState } from "react";

const AuthContext = createContext(null);

function parseJwt(token) {
    try {
        const base64 = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
        const payload = JSON.parse(atob(base64));
        return { token, userId: Number(payload.sub), name: payload.name, role: payload.role };
    } catch {
        return null;
    }
}

export function AuthProvider({ children }) {
    const [user, setUser] = useState(() => {
        const saved = localStorage.getItem("token");
        return saved ? parseJwt(saved) : null;
    });

    const loginWithToken = (token) => {
        localStorage.setItem("token", token);
        setUser(parseJwt(token));
    };

    const logout = () => {
        localStorage.removeItem("token");
        setUser(null);
    };

    return (
        <AuthContext.Provider value={{ user, loginWithToken, logout }}>
            {children}
        </AuthContext.Provider>
    );
}

export const useAuth = () => useContext(AuthContext);