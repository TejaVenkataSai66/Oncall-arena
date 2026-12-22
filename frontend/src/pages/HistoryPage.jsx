import { useEffect, useState } from "react";
import { apiFetch } from "../api/client";

export default function HistoryPage() {
    const [attempts, setAttempts] = useState([]);
    const [replay, setReplay] = useState(null);
    const [error, setError] = useState("");

    useEffect(() => {
        apiFetch("/api/attempts").then(setAttempts).catch((e) => setError(e.message));
    }, []);

    const loadReplay = async (attemptId) => {
        try {
            const data = await apiFetch(`/api/attempts/${attemptId}`);
            setReplay(data);
        } catch (e) {
            setError(e.message);
        }
    };

    return (
        <div className="container">
            <h2>Investigation History</h2>
            {error && <div className="error">{error}</div>}

            <div className="card">
                {attempts.length === 0 ? (
                    <p>No attempts yet. Start an incident from the library!</p>
                ) : (
                    attempts.map((a) => (
                        <div key={a.attemptId} style={{ display: "flex", justifyContent: "space-between", alignItems: "center", padding: "0.6rem 0", borderBottom: "1px solid #334155" }}>
                            <div>
                                <strong>{a.incidentTitle}</strong>{" "}
                                <span className="badge">{a.difficulty}</span>
                                <span className="badge">{a.status}</span>
                                <div style={{ fontSize: "0.85rem", color: "#94a3b8" }}>
                                    Score: {a.score ?? "-"} / 100 · {Math.floor(a.durationSeconds / 60)}m {a.durationSeconds % 60}s
                                </div>
                            </div>
                            <button className="btn-secondary" onClick={() => loadReplay(a.attemptId)}>View Replay</button>
                        </div>
                    ))
                )}
            </div>

            {replay && (
                <div className="card">
                    <h3>Replay Timeline: {replay.incidentTitle}</h3>
                    <p><strong>Your Explanation:</strong> {replay.explanation || "Not submitted yet"}</p>
                    <ul>
                        {replay.actions.map((act) => (
                            <li key={act.id} style={{ marginBottom: "0.4rem" }}>
                                <strong>{act.type}</strong> — <code>{act.payload}</code>{" "}
                                <span style={{ color: "#94a3b8", fontSize: "0.8rem" }}>
                  ({new Date(act.createdAt).toLocaleTimeString()})
                </span>
                            </li>
                        ))}
                    </ul>
                </div>
            )}
        </div>
    );
}