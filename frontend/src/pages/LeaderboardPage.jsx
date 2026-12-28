import { useEffect, useState } from "react";
import { apiFetch } from "../api/client";

export default function LeaderboardPage() {
    const [rows, setRows] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        apiFetch("/api/leaderboard?limit=25")
            .then(setRows)
            .catch((err) => setError(err.message))
            .finally(() => setLoading(false));
    }, []);

    if (loading) return <div className="container">Loading leaderboard...</div>;
    if (error) return <div className="container"><div className="error">{error}</div></div>;

    return (
        <div className="container">
            <h2>Leaderboard</h2>
            <div className="card">
                {rows.length === 0 ? (
                    <p style={{ color: "#94a3b8" }}>No solved incidents yet. Be the first on the board!</p>
                ) : (
                    <div className="table-wrap">
                        <table style={{ width: "100%", borderCollapse: "collapse", minWidth: "480px" }}>
                            <thead>
                            <tr style={{ textAlign: "left", borderBottom: "1px solid #334155" }}>
                                <th style={{ padding: "0.6rem" }}>Rank</th>
                                <th style={{ padding: "0.6rem" }}>Engineer</th>
                                <th style={{ padding: "0.6rem" }}>Total Best Score</th>
                                <th style={{ padding: "0.6rem" }}>Solved</th>
                                <th style={{ padding: "0.6rem" }}>Updated</th>
                            </tr>
                            </thead>
                            <tbody>
                            {rows.map((r) => (
                                <tr key={r.userId} style={{ borderBottom: "1px solid #1e293b" }}>
                                    <td style={{ padding: "0.6rem" }}>#{r.rank}</td>
                                    <td style={{ padding: "0.6rem" }}><strong>{r.name}</strong></td>
                                    <td style={{ padding: "0.6rem" }}>{r.totalBestScore}</td>
                                    <td style={{ padding: "0.6rem" }}>{r.incidentsSolved}</td>
                                    <td style={{ padding: "0.6rem", color: "#94a3b8", whiteSpace: "nowrap" }}>
                                        {new Date(r.updatedAt).toLocaleDateString()}
                                    </td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    </div>
                )}
            </div>
        </div>
    );
}