import { useEffect, useState } from "react";
import { useLocation, useNavigate, useParams } from "react-router-dom";
import { apiFetch } from "../api/client";
import TeammateChat from "../components/TeammateChat";

export default function InvestigationPage() {
    const { incidentId, attemptId } = useParams();
    const { state } = useLocation();
    const navigate = useNavigate();

    const [incident, setIncident] = useState(null);
    const [activeClueId, setActiveClueId] = useState(null);
    const [clueContents, setClueContents] = useState({});
    const [hints, setHints] = useState([]);
    const [selectedClues, setSelectedClues] = useState([]);
    const [causeOptionId, setCauseOptionId] = useState(null);
    const [fixOptionId, setFixOptionId] = useState(null);
    const [explanation, setExplanation] = useState("");
    const [elapsedSec, setElapsedSec] = useState(0);
    const [error, setError] = useState("");
    const [submitting, setSubmitting] = useState(false);

    const startedMs = state?.startedAt ? new Date(state.startedAt).getTime() : Date.now();
    const limitMin = state?.timeLimitMinutes || 20;

    useEffect(() => {
        apiFetch(`/api/incidents/${incidentId}`)
            .then((data) => {
                setIncident(data);
                if (data.clues?.length) openClue(data.clues[0].id);
            })
            .catch((err) => setError(err.message));
    }, [incidentId]);

    useEffect(() => {
        const id = setInterval(() => {
            setElapsedSec(Math.max(0, Math.floor((Date.now() - startedMs) / 1000)));
        }, 1000);
        return () => clearInterval(id);
    }, [startedMs]);

    const openClue = async (clueId) => {
        setActiveClueId(clueId);
        if (clueContents[clueId]) return;
        try {
            const res = await apiFetch(`/api/attempts/${attemptId}/clues/${clueId}`, { method: "POST" });
            setClueContents((prev) => ({ ...prev, [clueId]: res.content }));
        } catch (err) {
            setError(err.message);
        }
    };

    const buyHint = async () => {
        setError("");
        try {
            const hint = await apiFetch(`/api/attempts/${attemptId}/hints`, { method: "POST" });
            setHints((prev) => [...prev, hint]);
        } catch (err) {
            setError(err.message);
        }
    };

    const toggleEvidence = (clueId) => {
        setSelectedClues((prev) => {
            if (prev.includes(clueId)) return prev.filter((id) => id !== clueId);
            if (prev.length >= 3) return prev;
            return [...prev, clueId];
        });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        if (!causeOptionId || !fixOptionId || !explanation.trim()) {
            setError("Please select a root cause, a fix, and write a short explanation.");
            return;
        }
        setSubmitting(true);
        setError("");
        try {
            const scorecard = await apiFetch(`/api/attempts/${attemptId}/submission`, {
                method: "POST",
                body: JSON.stringify({
                    causeOptionId: Number(causeOptionId),
                    fixOptionId: Number(fixOptionId),
                    clueIds: selectedClues,
                    explanation,
                }),
            });
            navigate(`/scorecard/${attemptId}`, { state: { scorecard, title: incident.title } });
        } catch (err) {
            setError(err.message);
            setSubmitting(false);
        }
    };

    if (!incident) return <div className="container">{error || "Loading incident..."}</div>;

    const mins = String(Math.floor(elapsedSec / 60)).padStart(2, "0");
    const secs = String(elapsedSec % 60).padStart(2, "0");

    return (
        <div className="container">
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                <h2>{incident.title}</h2>
                <span className="user-pill">Time: {mins}:{secs} / {limitMin}:00</span>
            </div>

            <div className="alert-box">
                <strong>ALERT:</strong> {incident.alert}
            </div>

            {error && <div className="error">{error}</div>}

            <div className="card">
                <h3>Clues</h3>
                <div className="tabs">
                    {incident.clues.map((c) => (
                        <button
                            key={c.id}
                            type="button"
                            className={activeClueId === c.id ? "tab-active" : "btn-secondary"}
                            onClick={() => openClue(c.id)}
                        >
                            {c.type}
                        </button>
                    ))}
                </div>
                <pre style={{ background: "#0f172a", padding: "1rem", borderRadius: 6, whiteSpace: "pre-wrap" }}>
          {clueContents[activeClueId] || "Select a clue tab..."}
        </pre>
            </div>

            <div className="card">
                <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                    <h3>Hints ({hints.length}/3 used)</h3>
                    <button type="button" className="btn-secondary" onClick={buyHint} disabled={hints.length >= 3}>
                        Buy Next Hint (-{hints.length === 0 ? 5 : hints.length === 1 ? 10 : 15} pts)
                    </button>
                </div>
                {hints.map((h) => (
                    <p key={h.level}><strong>Hint {h.level} (-{h.cost} pts):</strong> {h.text}</p>
                ))}
            </div>

            <TeammateChat attemptId={attemptId} />

            <form onSubmit={handleSubmit} className="card">

                <h3>Submit Your Diagnosis</h3>

                <p><strong>1. Pick up to 3 key clues as evidence ({selectedClues.length}/3):</strong></p>
                <div style={{ display: "flex", gap: "1rem", flexWrap: "wrap", marginBottom: "1rem" }}>
                    {incident.clues.map((c) => (
                        <label key={c.id} style={{ display: "flex", alignItems: "center", gap: "0.4rem" }}>
                            <input
                                type="checkbox"
                                style={{ width: "auto", margin: 0 }}
                                checked={selectedClues.includes(c.id)}
                                onChange={() => toggleEvidence(c.id)}
                            />
                            {c.type}
                        </label>
                    ))}
                </div>

                <p><strong>2. Root Cause:</strong></p>
                {incident.causes.map((o) => (
                    <label key={o.id} style={{ display: "block", marginBottom: "0.4rem" }}>
                        <input
                            type="radio"
                            name="cause"
                            style={{ width: "auto", marginRight: "0.5rem" }}
                            value={o.id}
                            onChange={(e) => setCauseOptionId(e.target.value)}
                        />
                        {o.text}
                    </label>
                ))}

                <p style={{ marginTop: "1rem" }}><strong>3. Fix:</strong></p>
                {incident.fixes.map((o) => (
                    <label key={o.id} style={{ display: "block", marginBottom: "0.4rem" }}>
                        <input
                            type="radio"
                            name="fix"
                            style={{ width: "auto", marginRight: "0.5rem" }}
                            value={o.id}
                            onChange={(e) => setFixOptionId(e.target.value)}
                        />
                        {o.text}
                    </label>
                ))}

                <p style={{ marginTop: "1rem" }}><strong>4. Short Explanation:</strong></p>
                <textarea
                    rows={3}
                    placeholder="Explain why this happened and how the fix resolves it..."
                    value={explanation}
                    onChange={(e) => setExplanation(e.target.value)}
                    required
                />

                <button type="submit" className="btn-primary" disabled={submitting}>
                    {submitting ? "Scoring..." : "Submit Investigation"}
                </button>
            </form>
        </div>
    );
}