import { Injectable } from '@angular/core';
import { Client, Message, Stomp } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { Subject, Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class RealtimeTrackingService {
  private stompClient!: Client;
  private statusSubject = new Subject<any>();

  constructor() {}

  connect(sessionId: number) {
    const socket = new SockJS('http://localhost:8080/ws');
    this.stompClient = new Client({
        webSocketFactory: () => socket,
        debug: (str) => console.log(str),
        reconnectDelay: 5000,
        heartbeatIncoming: 4000,
        heartbeatOutgoing: 4000
    });

    this.stompClient.onConnect = (frame) => {
        console.log('Connected to WS');
        this.stompClient.subscribe(`/topic/tracking/${sessionId}`, (message: Message) => {
            if (message.body) {
                this.statusSubject.next(JSON.parse(message.body));
            }
        });
    };

    this.stompClient.activate();
  }

  getStatusUpdates(): Observable<any> {
    return this.statusSubject.asObservable();
  }

  disconnect() {
    if (this.stompClient) {
        this.stompClient.deactivate();
    }
  }
}
