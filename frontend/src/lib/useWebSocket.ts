import { useEffect, useRef, useState } from 'react';
import SockJS from 'sockjs-client';
import { Client, IMessage, StompSubscription } from '@stomp/stompjs';

/**
 * useWebSocket Hook
 * Manages WebSocket connection to scoring engine
 * Provides subscription to real-time score updates
 */
export function useWebSocket() {
  const [connected, setConnected] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const stompClientRef = useRef<Client | null>(null);
  const subscriptionsRef = useRef<Map<string, StompSubscription>>(new Map());

  useEffect(() => {
    connectWebSocket();

    return () => {
      if (stompClientRef.current) {
        stompClientRef.current.deactivate();
      }
    };
  }, []);

  const connectWebSocket = () => {
    try {
      const wsUrl = process.env.NEXT_PUBLIC_WS_URL || 'http://localhost:8002/api/ws';
      const stompClient = new Client({
        webSocketFactory: () => new SockJS(wsUrl),
        reconnectDelay: 3000,
        debug: process.env.NODE_ENV === 'development' ? message => console.debug(message) : undefined,
        onConnect: frame => {
          console.log('WebSocket connected:', frame);
          setConnected(true);
          setError(null);
        },
        onStompError: frame => {
          console.error('WebSocket broker error:', frame.headers.message);
          setError(frame.headers.message || 'WebSocket broker error');
          setConnected(false);
        },
        onWebSocketError: event => {
          console.error('WebSocket error:', event);
          setError('WebSocket connection failed');
          setConnected(false);
        },
        onWebSocketClose: () => {
          setConnected(false);
        },
      });

      stompClientRef.current = stompClient;
      stompClient.activate();
    } catch (err) {
      console.error('WebSocket connection error:', err);
      setError(err instanceof Error ? err.message : 'Connection failed');
      setConnected(false);
    }
  };

  const subscribe = (topic: string, callback: (message: any) => void) => {
    if (!stompClientRef.current || !stompClientRef.current.connected) {
      console.warn('WebSocket not connected. Cannot subscribe to', topic);
      return null;
    }

    const subscription = stompClientRef.current.subscribe(topic, (message: IMessage) => {
      try {
        const data = JSON.parse(message.body);
        callback(data);
      } catch (err) {
        console.error('Failed to parse WebSocket message:', err);
      }
    });

    subscriptionsRef.current.set(topic, subscription);
    console.log('Subscribed to', topic);

    return subscription;
  };

  const unsubscribe = (topic: string) => {
    const subscription = subscriptionsRef.current.get(topic);
    if (subscription) {
      subscription.unsubscribe();
      subscriptionsRef.current.delete(topic);
      console.log('Unsubscribed from', topic);
    }
  };

  const publish = (destination: string, message: any) => {
    if (!stompClientRef.current || !stompClientRef.current.connected) {
      console.warn('WebSocket not connected. Cannot publish to', destination);
      return;
    }

    stompClientRef.current.publish({
      destination,
      body: JSON.stringify(message),
    });
    console.log('Published to', destination);
  };

  return {
    connected,
    error,
    subscribe,
    unsubscribe,
    publish,
  };
}
