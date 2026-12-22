import { useEffect, useState } from "react";
import { apiFetch } from "../api/client";

const EMPTY_FORM = {
    slug: "",
    title: "",
    topic: "database",
    difficulty: "EASY",
    alert: "",
    explanation: "",
    published: true,
};

export default function AdminPage() {
    const [incidents, setIncidents] = useState([]);
    const [usage, setUsage] = useState(null);
    const [form, setForm] = useState(EMPTY_FORM);
    const [editingId, setEditingId] = useState(null);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");

    const loadAll = async () => {
        try {
            const [incList, aiUsage] = await Promise.all([
                apiFetch("/api/admin/incidents"),
                apiFetch("/api/admin/ai-usage"),
            ]);
            setIncidents(incList);
            setUsage(aiUsage);
        } catch (err) {
            setError(err.message);
        }
    };

    useEffect(() => {
        loadAll();
    }, []);

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");
        setMessage("");
        try {
            if (editingId) {
                await apiFetch(`/api/admin/incidents/${editingId}`, {
                    method: "PUT",
                    body: JSON.stringify(form),
                });
                setMessage("Incident updated.");
            } else {
                await apiFetch("/api/admin/incidents", {
                    method: "POST",
                    body: JSON.stringify(form),
                });
                setMessage("Incident created.");
            }
            setForm(EMPTY_FORM);
            setEditingId(null);
            await loadAll();
        } catch (err) {
            setError(err.message);
        }
    };

    const startEdit = (inc) => {
        setEditingId(inc.id);
        setForm({
            slug: inc.slug,
            title: inc.title,
            topic: inc.topic,
            difficulty: inc.difficulty,
            alert: inc.alert,
            explanation: inc.explanation,
            published: inc.published,
        });
        setMessage("");
        setError("");
    };

    const handleDelete = async (id) => {
        if (!window.confirm("Delete this incident?")) return;
        setError("");
        try {
            await apiFetch(`/api/admin/incidents/${id}`, { method: "DELETE" });
            await loadAll();
        } catch (err) {
            setError(err.message);
        }
    };

    return (
        <div className="container">
            <h2>Admin Console</h2>
            {error && <div className="error" style={{ marginBottom: "1rem" }}>{error}</div>}
            {message && <div className="card" style={{ color: "#4ade80" }}>{message}</div>}

            {usage && (
                <div className="card">
                    <h3>AI Usage Summary</h3>
                    <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(150px, 1fr))", gap: "1rem", marginBottom: "1rem" }}>
                        <div><small style={{ color: "#94a3b8" }}>Total Calls</small><div><strong>{usage.totalCalls}</strong></div></div>
                        <div><small style={{ color: "#94a3b8" }}>Total Tokens</small><div><strong>{usage.totalTokens}</strong></div></div>
                        <div><small style={{ color: "#94a3b8" }}>Avg Latency</small><div><strong>{usage.averageLatencyMs} ms</strong></div></div>
                        <div><small style={{ color: "#94a3b8" }}>Est. Cloud Cost</small><div><strong>${usage.estimatedCostUsd}</strong></div></div>
                    </div>

                    {usage.byType?.length > 0 && (
                        <table style={{ width: "100%", borderCollapse: "collapse" }}>
                            <thead>
                            <tr style={{ textAlign: "left", borderBottom: "1px solid #334155" }}>
                                <th style={{ padding: "0.4rem" }}>Call Type</th>
                                <th style={{ padding: "0.4rem" }}>Model</th>
                                <th style={{ padding: "0.4rem" }}>Calls</th>
                                <th style={{ padding: "0.4rem" }}>Tokens</th>
                                <th style={{ padding: "0.4rem" }}>Avg Latency</th>
                            </tr>
                            </thead>
                            <tbody>
                            {usage.byType.map((row, idx) => (
                                <tr key={idx} style={{ borderBottom: "1px solid #1e293b" }}>
                                    <td style={{ padding: "0.4rem" }}>{row.callType}</td>
                                    <td style={{ padding: "0.4rem" }}>{row.model}</td>
                                    <td style={{ padding: "0.4rem" }}>{row.calls}</td>
                                    <td style={{ padding: "0.4rem" }}>{row.totalTokens}</td>
                                    <td style={{ padding: "0.4rem" }}>{row.averageLatencyMs} ms</td>
                                </tr>
                            ))}
                            </tbody>
                        </table>
                    )}
                </div>
            )}

            <div className="card">
                <h3>{editingId ? `Edit Incident #${editingId}` : "Create Incident"}</h3>
                <form onSubmit={handleSubmit} style={{ display: "grid", gap: "0.6rem" }}>
                    <input placeholder="Slug (e.g. cache-stampede)" value={form.slug} onChange={(e) => setForm({ ...form, slug: e.target.value })} required />
                    <input placeholder="Title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
                    <div style={{ display: "flex", gap: "0.6rem" }}>
                        <input placeholder="Topic (database, security, etc.)" value={form.topic} onChange={(e) => setForm({ ...form, topic: e.target.value })} required style={{ flex: 1 }} />
                        <select value={form.difficulty} onChange={(e) => setForm({ ...form, difficulty: e.target.value })}>
                            <option value="EASY">EASY</option>
                            <option value="MEDIUM">MEDIUM</option>
                            <option value="DIFFICULT">DIFFICULT</option>
                            <option value="EXPERT">EXPERT</option>
                        </select>
                    </div>
                    <textarea rows={2} placeholder="Alert message" value={form.alert} onChange={(e) => setForm({ ...form, alert: e.target.value })} required />
                    <textarea rows={3} placeholder="Postmortem explanation" value={form.explanation} onChange={(e) => setForm({ ...form, explanation: e.target.value })} required />
                    <label style={{ display: "flex", alignItems: "center", gap: "0.4rem" }}>
                        <input type="checkbox" style={{ width: "auto", margin: 0 }} checked={form.published} onChange={(e) => setForm({ ...form, published: e.target.checked })} />
                        Published
                    </label>
                    <div style={{ display: "flex", gap: "0.5rem" }}>
                        <button type="submit" className="btn-primary">{editingId ? "Update" : "Create"}</button>
                        {editingId && (
                            <button type="button" className="btn-secondary" onClick={() => { setEditingId(null); setForm(EMPTY_FORM); }}>
                                Cancel
                            </button>
                        )}
                    </div>
                </form>
            </div>

            <div className="card">
                <h3>All Incidents ({incidents.length})</h3>
                <table style={{ width: "100%", borderCollapse: "collapse" }}>
                    <thead>
                    <tr style={{ textAlign: "left", borderBottom: "1px solid #334155" }}>
                        <th style={{ padding: "0.5rem" }}>ID</th>
                        <th style={{ padding: "0.5rem" }}>Title</th>
                        <th style={{ padding: "0.5rem" }}>Topic</th>
                        <th style={{ padding: "0.5rem" }}>Level</th>
                        <th style={{ padding: "0.5rem" }}>Status</th>
                        <th style={{ padding: "0.5rem" }}>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    {incidents.map((inc) => (
                        <tr key={inc.id} style={{ borderBottom: "1px solid #1e293b" }}>
                            <td style={{ padding: "0.5rem" }}>{inc.id}</td>
                            <td style={{ padding: "0.5rem" }}>{inc.title}</td>
                            <td style={{ padding: "0.5rem" }}>{inc.topic}</td>
                            <td style={{ padding: "0.5rem" }}>{inc.difficulty}</td>
                            <td style={{ padding: "0.5rem" }}>{inc.published ? "Published" : "Draft"}</td>
                            <td style={{ padding: "0.5rem", display: "flex", gap: "0.4rem" }}>
                                <button type="button" className="btn-secondary" onClick={() => startEdit(inc)}>Edit</button>
                                <button type="button" className="btn-secondary" onClick={() => handleDelete(inc.id)}>Delete</button>
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </div>
        </div>
    );
}