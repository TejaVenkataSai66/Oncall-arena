import { useEffect, useRef, useState } from "react";
import { API_URL } from "../api/client";

export default function TeammateChat({ attemptId }) {
    const [messages, setMessages] = useState([
        {
            role: "assistant",
            text: "Hey! I'm your on-call teammate. Open a clue and ask me anything—I'll only reason from the clues you've unlocked so far.",
        },
    ]);
    const [input, setInput] = useState("");
    const [streaming, setStreaming] = useState(false);
    const [error, setError] = useState("");
    const bottomRef = useRef(null);

    useEffect(() => {
        bottomRef.current?.scrollIntoView({ behavior: "smooth" });
    }, [messages]);

    const sendMessage = async (e) => {
        e.preventDefault();
        const text = input.trim();
        if (!text || streaming) return;

        setInput("");
        setError("");
        setStreaming(true);

        // Add user message + empty assistant bubble that will fill token by token
        setMessages((prev) => [
            ...prev,
            { role: "user", text },
            { role: "assistant", text: "" },
        ]);

        try {
            const token = localStorage.getItem("token");
            const res = await fetch(`${API_URL}/api/attempts/${attemptId}/chat`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    ...(token ? { Authorization: `Bearer ${token}` } : {}),
                },
                body: JSON.stringify({ message: text }),
            });

            if (!res.ok) {
                const errText = await res.text();
                let msg = `Chat failed (${res.status})`;
                try {
                    const parsed = JSON.parse(errText);
                    msg = parsed.message || parsed.error || msg;
                } catch {
                    // keep default message
                }
                throw new Error(msg);
            }

            const reader = res.body.getReader();
            const decoder = new TextDecoder("utf-8");
            let buffer = "";

            while (true) {
                const { done, value } = await reader.read();
                if (done) break;

                buffer += decoder.decode(value, { stream: true });
                const events = buffer.split(/\r?\n\r?\n/);
                buffer = events.pop() || "";

                for (const event of events) {
                    const lines = event.split(/\r?\n/);
                    for (const line of lines) {
                        if (line.startsWith("data:")) {
                            const chunk = line.slice(5);
                            setMessages((prev) => {
                                const updated = [...prev];
                                const last = updated[updated.length - 1];
                                if (last && last.role === "assistant") {
                                    updated[updated.length - 1] = {
                                        ...last,
                                        text: last.text + chunk,
                                    };
                                }
                                return updated;
                            });
                        }
                    }
                }
            }
        } catch (err) {
            setError(err.message);
            // Remove empty assistant placeholder if nothing streamed
            setMessages((prev) => {
                const last = prev[prev.length - 1];
                if (last && last.role === "assistant" && !last.text) {
                    return prev.slice(0, -1);
                }
                return prev;
            });
        } finally {
            setStreaming(false);
        }
    };

    return (
        <div className="card">
            <h3>AI Teammate</h3>
            <p style={{ color: "#94a3b8", fontSize: "0.9rem", marginTop: 0 }}>
                Streams live guidance based only on the clues you've opened.
            </p>

            <div
                style={{
                    background: "#0f172a",
                    borderRadius: 6,
                    padding: "0.75rem",
                    maxHeight: 280,
                    overflowY: "auto",
                    marginBottom: "0.75rem",
                    display: "flex",
                    flexDirection: "column",
                    gap: "0.5rem",
                }}
            >
                {messages.map((m, idx) => (
                    <div
                        key={idx}
                        style={{
                            alignSelf: m.role === "user" ? "flex-end" : "flex-start",
                            background: m.role === "user" ? "#2563eb" : "#1e293b",
                            color: "#f8fafc",
                            padding: "0.5rem 0.75rem",
                            borderRadius: 8,
                            maxWidth: "85%",
                            whiteSpace: "pre-wrap",
                            fontSize: "0.95rem",
                        }}
                    >
                        {m.text || (streaming && m.role === "assistant" ? "..." : "")}
                    </div>
                ))}
                <div ref={bottomRef} />
            </div>

            {error && <div className="error" style={{ marginBottom: "0.5rem" }}>{error}</div>}

            <form onSubmit={sendMessage} style={{ display: "flex", gap: "0.5rem" }}>
                <input
                    type="text"
                    placeholder="Ask your teammate what to check next..."
                    value={input}
                    onChange={(e) => setInput(e.target.value)}
                    disabled={streaming}
                    maxLength={1000}
                    style={{ flex: 1, marginBottom: 0 }}
                />
                <button type="submit" className="btn-primary" disabled={streaming || !input.trim()}>
                    {streaming ? "Thinking..." : "Send"}
                </button>
            </form>
        </div>
    );
}