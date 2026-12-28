import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { apiFetch } from "../api/client";

export default function LibraryPage() {
    const [incidents, setIncidents] = useState([]);
    const [topic, setTopic] = useState("");
    const [difficulty, setDifficulty] = useState("");
    const [q, setQ] = useState("");
    const [error, setError] = useState("");
    const navigate = useNavigate();

    useEffect(() => {
        const params = new URLSearchParams();
        if (topic) params.set("topic", topic);
        if (difficulty) params.set("difficulty", difficulty);
        if (q) params.set("q", q);
        apiFetch(`/api/incidents?${params.toString()}`)
            .then(setIncidents)
            .catch((err) => setError(err.message));
    }, [topic, difficulty, q]);

    const startIncident = async (incidentId) => {
        try {
            const attempt = await apiFetch(`/api/incidents/${incidentId}/attempts`, { method: "POST" });
            navigate(`/investigate/${incidentId}/${attempt.attemptId}`, { state: { startedAt: attempt.startedAt, timeLimitMinutes: attempt.timeLimitMinutes } });
        } catch (err) {
            setError(err.message);
        }
    };

    return (
        <div className="container">
            <h2>Incident Library</h2>
            {error && <div className="error">{error}</div>}
            <div className="card filter-bar">
                <input placeholder="Search incidents..." value={q} onChange={(e) => setQ(e.target.value)} />
                <select value={topic} onChange={(e) => setTopic(e.target.value)}>
                    <option value="">All Topics</option>
                    <option value="database">database</option>
                    <option value="security">security</option>
                    <option value="web">web</option>
                    <option value="operations">operations</option>
                    <option value="payments">payments</option>
                    <option value="memory">memory</option>
                    <option value="concurrency">concurrency</option>
                    <option value="transactions">transactions</option>
                    <option value="reliability">reliability</option>
                    <option value="caching">caching</option>
                    <option value="deployment">deployment</option>
                </select>
                <select value={difficulty} onChange={(e) => setDifficulty(e.target.value)}>
                    <option value="">All Levels</option>
                    <option value="EASY">EASY</option>
                    <option value="MEDIUM">MEDIUM</option>
                    <option value="DIFFICULT">DIFFICULT</option>
                    <option value="EXPERT">EXPERT</option>
                </select>
            </div>

            <div className="grid">
                {incidents.map((inc) => (
                    <div key={inc.id} className="card">
                        <span className="badge">{inc.difficulty}</span>
                        <span className="badge">{inc.topic}</span>
                        <h3>{inc.title}</h3>
                        <p style={{ color: "#94a3b8" }}>{inc.alert}</p>
                        <button className="btn-primary" onClick={() => startIncident(inc.id)}>
                            Start Investigation
                        </button>
                    </div>
                ))}
            </div>
        </div>
    );
}