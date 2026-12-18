import { useEffect, useRef } from "react";
import { Client } from "@stomp/stompjs";
import useAuth from "./useAuth";

const websocketUrl = () => {
  const base = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";
  const url = new URL(base);
  url.protocol = url.protocol === "https:" ? "wss:" : "ws:";
  url.pathname = "/ws";
  url.search = "";
  return url.toString();
};

export default function useRealtimeEvents(onEvent) {
  const { isAuthenticated, token } = useAuth();
  const callback = useRef(onEvent);

  useEffect(() => {
    callback.current = onEvent;
  }, [onEvent]);

  useEffect(() => {
    if (!isAuthenticated || !token) return undefined;
    const client = new Client({
      brokerURL: websocketUrl(),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      debug: () => {},
      onConnect: () => client.subscribe("/user/queue/jugaadly.events", (frame) => {
        try { callback.current?.(JSON.parse(frame.body)); } catch { /* Ignore malformed event frames. */ }
      }),
    });
    client.activate();
    return () => { void client.deactivate(); };
  }, [isAuthenticated, token]);
}
