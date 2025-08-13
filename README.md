# Real‑Time Chat Application (Spring Boot, STOMP/WebSocket)

Production‑ready real‑time chat service with user authentication (JWT), group and private messaging, typing indicators, message history with pagination, and file uploads. The backend is built on Spring Boot with STOMP over WebSocket; data is persisted in MongoDB. A lightweight HTML client is provided for local testing and demos; production frontends can consume the same APIs and topics.

## Features

- User registration and login with JWT authentication
- Public rooms, join/leave, and role‑agnostic membership checks
- Real‑time messaging via STOMP topics per room
- Typing indicators per room
- Message history with pagination and user‑specific soft delete
- File upload and download endpoints
- Consistent error model with proper HTTP status codes
- CORS configuration suitable for production
- Docker and Docker Compose for local development
- Deployable to AWS (EC2 or Fargate with ALB)

## Tech Stack

- Backend: Spring Boot 3, Spring Security (JWT), Spring WebSocket (STOMP), Spring Data MongoDB
- Frontend (demo): Static HTML/JS with SockJS + STOMP client
- Database: MongoDB (Atlas recommended)
- Messaging: In‑process SimpleBroker (can be swapped for a dedicated broker)
- Infrastructure: Docker, Docker Compose, AWS ECR, ECS (Fargate), ALB, S3 static hosting

## API Overview

Authentication
- POST `/api/auth/register` → create user, returns `{ token, username, email }`
- POST `/api/auth/login` → returns `{ token, username, email }`

Rooms
- GET `/api/rooms` → list all rooms
- GET `/api/rooms/my-rooms` → rooms for current user
- POST `/api/rooms` → create room
- POST `/api/rooms/{roomId}/join` → join room
- POST `/api/rooms/{roomId}/leave` → leave room

Messages
- GET `/api/messages?roomId={id}&page={n}&size={m}&sortBy=timestamp&sortDir=asc|desc` → paginated history excluding user‑deleted messages
- DELETE `/api/messages/{messageId}/hide` → hide a message for current user (soft delete)

Files
- POST `/api/files/upload` → multipart upload; response contains URL and metadata
- GET `/api/files/download/{fileId}` → download file

WebSocket/STOMP
- SockJS endpoint: `GET/WS /ws-chat` (SockJS handshake/info under `/ws-chat/info`)
- Application destinations (client SEND): `/app/chat.sendMessage`, `/app/chat.typing`
- Broker topics (client SUBSCRIBE):
  - `/topic/messages/{roomId}` → new messages
  - `/topic/typing/{roomId}` → typing events
  - `/topic/rooms` → room list updates

Security
- JWT is required for all protected REST endpoints and is validated on STOMP connect via interceptor
- Provide `Authorization: Bearer <token>` for REST and STOMP CONNECT headers

## Local Development (Docker Compose)

Prerequisites: Docker Desktop

1) Configure environment variables (create `aws-env-vars.txt` or `.env` equivalent as needed)
   - `SPRING_DATA_MONGODB_URI` (e.g., your MongoDB Atlas SRV URI)
   - `SPRING_DATA_MONGODB_DATABASE=chatdb`
   - `JWT_SECRET=<long-random-string>`
   - Optional: `SERVER_PORT=8081`, `LOG_LEVEL=INFO`

2) Start services
```bash
docker-compose up --build
```

3) Verify
- Health: `GET http://localhost:8081/ping`
- Auth: register/login
- WebSocket: connect the included `chat-test.html` via a simple static server (e.g., `npx serve`)