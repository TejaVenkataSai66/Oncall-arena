import { Link, useLocation } from "react-router-dom";

export default function ScorecardPage() {
    const { state } = useLocation();
    const s = state?.scorecard;

    if (!s) {
        return (
            <div className="container">
                <div className="card">
                    <p>Scorecard not found.</p>
                    <Link to="/library">Back to Incidents</Link>
                </div>
            </div>
        );
    }

    const mins = Math.floor(s.durationSeconds / 60);
    const secs = s.durationSeconds % 60;
    const fb = s.aiFeedback;

    return (
        <div className="container">
            <div className="card">
                <h2>Scorecard{state?.title ? `: ${state.title}` : ""}</h2>
                <h1 style={{ fontSize: "2.5rem", margin: "0.5rem 0" }}>{s.score} / 100</h1>
                <p style={{ color: "#94a3b8" }}>Solved in {mins}m {secs}s</p>

                <ul>
                    <li>Root Cause: {s.rootCausePoints} / 40</li>
                    <li>Fix: {s.fixPoints} / 30</li>
                    <li>Key Clues: {s.cluePoints} / 20</li>
                    <li>Time Bonus: {s.timePoints} / 10</li>
                    <li>Hint Penalty: -{s.hintPenalty}</li>
                </ul>

                {s.missedKeyClues?.length > 0 && (
                    <p className="error">Missed key clues: {s.missedKeyClues.join(", ")}</p>
                )}
            </div>

            {fb && (
                <div className="card">
                    <h3>AI Mentor Feedback</h3>
                    {fb.summary && <p>{fb.summary}</p>}

                    {fb.whatWentWell?.length > 0 && (
                        <>
                            <p><strong>What went well:</strong></p>
                            <ul>
                                {fb.whatWentWell.map((item, i) => (
                                    <li key={i}>{item}</li>
                                ))}
                            </ul>
                        </>
                    )}

                    {fb.whatToImprove?.length > 0 && (
                        <>
                            <p><strong>What to improve:</strong></p>
                            <ul>
                                {fb.whatToImprove.map((item, i) => (
                                    <li key={i}>{item}</li>
                                ))}
                            </ul>
                        </>
                    )}

                    {fb.keyLesson && (
                        <p style={{ marginTop: "0.75rem" }}>
                            <strong>Key Lesson:</strong> {fb.keyLesson}
                        </p>
                    )}
                </div>
            )}

            <div className="card">
                <h3>Postmortem</h3>
                <p><strong>Correct Root Cause:</strong> {s.correctCause}</p>
                <p><strong>Correct Fix:</strong> {s.correctFix}</p>
                <p><strong>Why the fix works:</strong> {s.whyFixWorks}</p>
                <Link to="/library" className="btn-primary" style={{ display: "inline-block", marginTop: "0.5rem" }}>
                    Back to Incident Library
                </Link>
            </div>
        </div>
    );
}