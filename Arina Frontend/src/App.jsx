import React, { useState } from "react";
import useWebSocket from "./hooks/useWebSocket";

function App() {
  const [token, settoken] = useState("eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJzYWdhcmJoYW5kYXJpOTAxQGdtYWlsLmNvbSIsImlhdCI6MTc2MzgyNjAxOCwiZXhwIjoxNzY2NDE4MDE4fQ.nYMO0glBsl1xbqsZN37YhvCmdb0Zkv_4qYfMyYgDQICdU_pC9DF9lTZEj_eKtHT4snULRhYg0kH70RgSP8nQOw");
  const { isConnected, messages, sendMessage } = useWebSocket(token);

  return (
    <div style={{ padding: 20 }}>
      <h2>WebSocket Client</h2>

      <div>
        <label>Your User ID: </label>
        <input
          value={token}
          onChange={(e) => settoken(e.target.value)}
          type="number"
        />
      </div>

      <h3>Status: {isConnected ? "🟢 Connected" : "🔴 Disconnected"}</h3>

      <button onClick={() => sendMessage("Hello from React!")}>
        Send Message
      </button>

      <h3>Messages from Server:</h3>
      <ul>
        {messages.map((msg, i) => (
          <li key={i}>{msg}</li>
        ))}
      </ul>
    </div>
  );
}

export default App;
