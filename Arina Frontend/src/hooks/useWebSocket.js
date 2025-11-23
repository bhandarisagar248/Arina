import { useEffect, useRef, useState } from "react";

export default function useWebSocket(token) {
  const socketRef = useRef(null);
  const [isConnected, setIsConnected] = useState(false);
  const [messages, setMessages] = useState([]);

  useEffect(() => {
    if (!token) return;
// ws://localhost:8085/ws?token=eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJzYWdhcmJoYW5kYXJpOTAxQGdtYWlsLmNvbSIsImlhdCI6MTc2MzYxMTk3NiwiZXhwIjoxNzY2MjAzOTc2fQ.HTojAGbeU9rFPYmxjWPDlK3enoqNYbTt08N_WM-aKy7hLj7pViQuXU0cQCaxH2_2oLJkhMToowdhRuRXxiuuOw
    const connectSocket = () => {
      const ws = new WebSocket(`ws://localhost:8085/ws?token=${token}`);
      socketRef.current = ws;

      ws.onopen = () => {
        console.log("Connected to WebSocket");
        setIsConnected(true);
      };

      ws.onmessage = (msg) => {
        console.log("Received:", msg.data);
        setMessages((prev) => [...prev, msg.data]);
      };

      ws.onclose = () => {
        console.log("WebSocket disconnected. Reconnecting...");
        setIsConnected(false);
        setTimeout(connectSocket, 2000); // auto reconnect
      };

      ws.onerror = (err) => {
        console.error("WebSocket error:", err);
      };
    };

    connectSocket();

    return () => {
      socketRef.current?.close();
    };
  }, [token]);

  const sendMessage = (message) => {
    if (socketRef.current && socketRef.current.readyState === WebSocket.OPEN) {
      socketRef.current.send(message);
    } else {
      console.log("Socket not connected");
    }
  };

  return { isConnected, messages, sendMessage };
}
