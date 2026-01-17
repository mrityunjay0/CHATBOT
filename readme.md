# Chatbot Platform – Backend Service

A production-style **Chatbot Platform backend** built using **Spring Boot**, **JWT-based authentication**, and **OpenRouter LLM APIs**.  
The system allows authenticated users to create projects (agents), attach system prompts, chat with an AI model, and maintain chat history securely.

This project demonstrates real-world backend engineering concepts such as authentication, authorization, data modeling, exception handling, and third‑party API integration.

---

## Table of Contents

- Overview
- Core Concepts
- Architecture
- Authentication & Security
- API Design
- Chat Flow
- Database Design
- Error Handling
- Configuration
- How to Run
- Limitations
- Future Improvements

---

## Overview

The Chatbot Platform backend provides:

- Secure user authentication using JWT
- Multi-project (agent) support per user
- System prompt management per project
- AI chat integration using OpenRouter
- Persistent chat history
- Clean REST API design with proper HTTP status codes

The backend is stateless, secure, and extensible.

---

## Core Concepts

### User
- Represents a registered account
- Identified by email and password
- Authenticated using JWT

### Project (Agent)
- Owned by a user
- Acts as an independent chatbot
- Has its own prompts and chat history

### Prompt
- System-level instruction
- Attached to a project
- Always sent to the AI before user messages

### Chat Message
- Stores user and assistant messages
- Linked to user and project
- Used for chat history and conversation continuity

---

## Architecture

Client → JWT Filter → Controllers → Services → Repositories → Database

Design choices:
- Stateless authentication
- Layered architecture
- Centralized exception handling
- Strict authorization checks

---

## Project Structure

CHATBOT
├── .idea
├── .mvn
├── src
│   └── main
│       ├── java
│       │   └── chatbot
│       │       ├── auth
│       │       │   ├── AuthResponse
│       │       │   ├── LoginRequest
│       │       │   └── RegisterRequest
│       │       ├── controller
│       │       │   ├── AuthController
│       │       │   ├── ChatController
│       │       │   ├── ChatHistoryController
│       │       │   ├── HealthController
│       │       │   ├── MeController
│       │       │   ├── ProjectController
│       │       │   └── PromptController
│       │       ├── entity
│       │       │   ├── ChatMessage
│       │       │   ├── Project
│       │       │   ├── Prompt
│       │       │   └── User
│       │       ├── exception
│       │       │   ├── ConflictException
│       │       │   ├── GlobalExceptionHandler
│       │       │   └── UnauthorizedException
│       │       ├── repository
│       │       │   ├── ChatMessageRepository
│       │       │   ├── ProjectRepository
│       │       │   ├── PromptRepository
│       │       │   └── UserRepository
│       │       ├── security
│       │       │   ├── JwtAuthFilter
│       │       │   ├── OpenRouterClientConfig
│       │       │   └── SecurityConfig
│       │       ├── service
│       │       │   ├── AuthService
│       │       │   ├── ChatService
│       │       │   ├── JwtService
│       │       │   ├── ProjectService
│       │       │   └── PromptService
│       │       └── ChatbotApplication
│       └── resources
│           ├── static
│           ├── templates
│           └── application.properties
├── test
├── target
├── .gitattributes
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── readme.md

---

## Authentication & Security

- JWT-based authentication
- Stateless session management
- Protected endpoints require Authorization header
- Unauthorized requests return:
```json
{ "error": "Login first" }
```

---

## API Design

### Authentication

**Register**
POST `/auth/register`

**Login**
POST `/auth/login`

---

### Projects

**Create Project**
POST `/projects/create`

**Get All Projects**
GET `/projects/getAll`

---

### Prompts

**Create Prompt**
POST `/projects/{projectId}/prompts/create`

**Get All Prompts**
GET `/projects/{projectId}/prompts/getAll`

---

### Chat

**Send Message**
POST `/projects/{projectId}/chat`

**Get Chat History**
GET `/projects/{projectId}/history`

**Clear Chat History**
DELETE `/projects/{projectId}/delete`

---

## Chat Flow

1. Authenticate user
2. Validate project ownership
3. Load prompts
4. Load chat history
5. Send request to OpenRouter
6. Store messages
7. Return AI response

---

## Database Design

Tables:
- users
- projects
- prompts
- chat_messages

Relationships:
- User → Projects
- Project → Prompts
- Project → Chat Messages

---

## Error Handling

Centralized using `@RestControllerAdvice`.

Example:
```json
{
  "timestamp": "2026-01-17T12:00:00Z",
  "error": "Project not found"
}
```

---

## Configuration

Important properties:
- JWT secret and expiry
- OpenRouter API key
- Model name
- Database configuration

---

## How to Run

1. Configure `application.properties`
2. Run:
```
mvn spring-boot:run
```
3. Server starts at `http://localhost:8080`

---

## Limitations

- In-memory database
- No refresh tokens
- No role-based access

---

## Future Improvements

- Persistent database
- Refresh tokens
- Rate limiting
- Pagination
- Deployment profiles

---

## Author

Mrityunjay Kumar  
Backend Engineer (Spring Boot, REST APIs, JWT, AI Integration)