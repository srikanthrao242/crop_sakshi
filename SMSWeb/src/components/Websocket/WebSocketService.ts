// src/services/WebSocketService.ts
class WebSocketService {
  private socket: WebSocket | null = null;
  private listeners: Array<(message: string) => void> = [];

  constructor() {
    this.socket = null;
  }

  // Connect to the WebSocket server
  connect = (url: string) => {
    this.socket = new WebSocket(url);

    this.socket.onopen = () => {
      console.log("WebSocket connected");
    };

    this.socket.onmessage = (event: MessageEvent) => {
      const message = event.data;
      this.listeners.forEach((listener) => listener(message));
    };

    this.socket.onclose = () => {
      console.log("WebSocket disconnected");
    };

    this.socket.onerror = (error: Event) => {
      console.error("WebSocket error:", error);
    };
  };

  // Send a message to the WebSocket server
  sendMessage = (message: string) => {
    if (this.socket && this.socket.readyState === WebSocket.OPEN) {
      this.socket.send(message);
    } else {
      console.error("WebSocket is not open. Unable to send message.");
    }
  };

  // Subscribe to messages from the WebSocket server
  addListener = (listener: (message: string) => void) => {
    this.listeners.push(listener);
  };

  // Disconnect the WebSocket
  disconnect = () => {
    if (this.socket) {
      this.socket.close();
      this.socket = null;
    }
  };
}

const webSocketService = new WebSocketService();
export default webSocketService;
