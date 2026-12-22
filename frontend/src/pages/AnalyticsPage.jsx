import { useEffect, useState } from "react";
import { apiFetch } from "../api/client";

export default function AnalyticsPage() {
    const [data, setData] = useState(null);
    const [error, setError] = useState("");

    useEffect(() => {
        apiFetch("/api/analytics/me")
            .then(setData)
            .catch((err) => setError(err.message));
    }, []);

    if (error) return <div className="container"><div className="error">{error}</div></div>;
    if (!data) return <div className="container">Loading analytics...</div>;

    const avgMins = Math.floor(data.averageTimeSeconds / 60);
    const avgSecs = Math.round(data.averageTimeSeconds % 60);

    return (
        <div className="container">
            <h2>My Analytics</h2>

            <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(180px, 1fr))", gap: "1rem", marginBottom: "1rem" }}>
                <div className="card">
                    <p style={{ color: "#94a3b8", margin: 0 }}>Total Attempts</p>
                    <h2 style={{ margin: "0.25rem 0 0" }}>{data.totalAttempts}</h2>
                </div>
                <div className="card">
                    <p style={{ color: "#94a3b8", margin: 0 }}>Solved</p>
                    <h2 style={{ margin: "0.25rem 0 0" }}>{data.solvedCount}</h2>
                </div>
                <div className="card">
                    <p style={{ color: "#94a3b8", margin: 0 }}>Avg Score</p>
                    <h2 style={{ margin: "0.25rem 0 0" }}>{data.averageScore} / 100</h2>
                </div>
                <div className="card">
                    <p style={{ color: "#94a3b8", margin: 0 }}>Avg Time</p>
                    <h2 style={{ margin: "0.25rem 0 0" }}>{avgMins}m {avgSecs}s</h2>
                </div>
            </div>

            <div className="card">
                <h3>Topics (Weakest First)</h3>
                {data.topicStats?.length === 0 ? (
                    <p style={{ color: "#94a3b8" }}>Solve an incident to see topic breakdowns.</p>
                ) : (
                    <table style={{ width: "100%", borderCollapse: "collapse" }}>
                        <thead>
                        <tr style={{ textAlign: "left", borderBottom: "1px solid #334155" }}>
                            <th style={{ padding: "0.5rem" }}>Topic</th>
                            <th style={{ padding: "0.5rem" }}>Attempts</th>
                            <th style={{ padding: "0.5rem" }}>Avg Score</th>
                        </tr>
                        </thead>
                        <tbody>
                        {data.topicStats.map((t) => (
                            <tr key={t.topic} style={{ borderBottom: "1px solid #1e293b" }}>
                                <td style={{ padding: "0.5rem" }}>{t.topic}</td>
                                <td style={{ padding: "0.5rem" }}>{t.attempts}</td>
                                <td style={{ padding: "0.5rem" }}>{t.averageScore} / 100</td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                )}
            </div>

            <div className="card">
                <h3>Score Trend</h3>
                {data.scoreTrend?.length === 0 ? (
                    <p style={{ color: "#94a3b8" }}>No submitted attempts yet.</p>
                ) : (
                    <table style={{ width: "100%", borderCollapse: "collapse" }}>
                        <thead>
                        <tr style={{ textAlign: "left", borderBottom: "1px solid #334155" }}>
                            <th style={{ padding: "0.5rem" }}>Incident</th>
                            <th style={{ padding: "0.5rem" }}>Score</th>
                            <th style={{ padding: "0.5rem" }}>Submitted</th>
                        </tr>
                        </thead>
                        <tbody>
                        {data.scoreTrend.map((p) => (
                            <tr key={p.attemptId} style={{ borderBottom: "1px solid #1e293b" }}>
                                <td style={{ padding: "0.5rem" }}>{p.incidentTitle}</td>
                                <td style={{ padding: "0.5rem" }}>{p.score} / 100</td>
                                <td style={{ padding: "0.5rem", color: "#94a3b8" }}>
                                    {p.submittedAt ? new Date(p.submittedAt).toLocaleString() : "-"}
                                </td>
                            </tr>
                        ))}
                        </tbody>
                    </table>
                )}
            </div>
        </div>
    );
}