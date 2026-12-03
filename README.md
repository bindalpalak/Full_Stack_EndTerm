# 🎮 Live Quiz Arena — Real-Time Classroom Quiz Platform

> **PS04 | Full Stack End-Term Project**  
> Create quizzes, join a live game with a PIN, answer questions, and compete on a live leaderboard.

---

## 👥 Team Members & Responsibilities

| Team Member | Role | Responsibilities |
|---|---|---|
| **Team Leader - Palak Bindal** | GitHub & Integration Lead | Maintains the GitHub repository, creates/reviews Pull Requests, merges feature branches, resolves integration issues, and verifies the final build |
| **Member 1 - Aryan Kumar** | Quiz Management Developer | Quiz and question management: quiz creation, saved quizzes, question creation, question types, options, and correct-answer configuration |
| **Member 2 - Suraj Kumar** | Live Game Developer | Game session creation, unique PIN generation, game lifecycle, question progression, server-side deadlines, and WebSocket event broadcasting |
| **Member 3 - Abhyuday Singh** | Player & Results Developer | Player registration, answer submission, answer validation/scoring, leaderboard data, and CSV results export |

> Update the role labels with the actual names of all four team members before the final submission. Do not claim a person contributed code they did not write.

---

## 📌 Project Overview

**Live Quiz Arena** is a browser-based classroom quiz platform designed to make classroom assessments more interactive. A host creates a quiz, starts a live game, and shares a six-digit PIN with participants. Players join the lobby using the PIN and a display name. During the game, the host controls the quiz while connected clients receive game events through WebSocket messaging. Participants submit answers and can view leaderboard results.

The project uses a **React** frontend and a **Java Spring Boot** backend, with **MySQL** for persistent storage.

### Project Goals

- Make classroom quizzes interactive and competitive.
- Let a host create and manage quizzes and questions.
- Allow players to join a game using a short PIN.
- Broadcast live game-state and question events.
- Record answers and calculate scores.
- Display a leaderboard and allow results to be downloaded as CSV.
- Demonstrate modular development using Git branches and Pull Requests.

---

## ✨ Features

### 1. Host Studio — Quiz Management

- Create a quiz with a title and description.
- Retrieve and select saved quizzes.
- Add questions to a selected quiz.
- Support question categories represented in the application:
  - Multiple Choice (MCQ)
  - True/False
  - Text
  - Poll
- Configure answer options, correct answer, and points for a question.
- Create a live game from a saved quiz.

### 2. Live Game Engine

- Create a game session for a selected quiz.
- Generate a six-digit game PIN.
- Maintain game status, including lobby, running, and finished states.
- Start a game and move to the next question using host controls.
- Store a server-side deadline for the active question.
- Broadcast game events to the topic `/topic/games/{pin}` using STOMP over WebSocket with SockJS support.

### 3. Player Zone

- Join a game using its PIN and a display name while the game is in the lobby.
- Receive game events through the WebSocket subscription.
- Submit an answer for the active question.
- Prevent a second answer from the same participant for the same question.
- Award configured points for correct automatically graded answers.

### 4. Projector View

- Show the current question and its options.
- Display game information for a classroom/projector screen.
- Show leaderboard information.

### 5. Results & Reporting

- Retrieve leaderboard rows for a game.
- Display participant names and scores.
- Download the available leaderboard report as a CSV file.

---

## 🧰 Technology Stack

| Layer | Technology |
|---|---|
| Frontend | React 18 |
| Frontend tooling | Vite |
| Routing | React Router |
| Styling | CSS |
| Backend | Java 11, Spring Boot 2.7.18 |
| REST APIs | Spring Web |
| Persistence | Spring Data JPA / Hibernate |
| Database | MySQL |
| Real-time communication | Spring WebSocket, STOMP, SockJS |
| PDF library | Apache PDFBox dependency (PDF workflow must be verified before claiming it as a completed feature) |
| Build tool | Maven |
| Version control | Git and GitHub |

---

## 🏗️ System Architecture

```text
                         ┌───────────────────────────┐
                         │       React + Vite        │
                         │                           │
                         │  Host Studio              │
                         │  Player Zone              │
                         │  Projector View           │
                         └─────────────┬─────────────┘
                                       │
                         REST API      │      WebSocket / STOMP
                                       │
                 ┌─────────────────────┴─────────────────────┐
                 │              Spring Boot                  │
                 │                                            │
                 │  Quiz Management                           │
                 │  Live Game Management                      │
                 │  Player & Answer Management                │
                 │  Leaderboard & CSV Reporting              │
                 │  WebSocket Configuration                   │
                 └─────────────────────┬─────────────────────┘
                                       │
                               Spring Data JPA
                                       │
                              ┌────────┴────────┐
                              │      MySQL      │
                              │                 │
                              │ Quiz            │
                              │ Question        │
                              │ Game Session    │
                              │ Participant     │
                              │ Answer          │
                              └─────────────────┘
```

### Communication Flow

1. The host creates a quiz through the React application.
2. The frontend sends a REST request to the Spring Boot backend.
3. Spring Boot validates and stores quiz data in MySQL.
4. The host creates a game session; the backend generates a PIN.
5. A player enters the PIN and display name to join the lobby.
6. The host starts the game and advances questions.
7. Spring Boot broadcasts game events to `/topic/games/{pin}`.
8. The frontend receives events and updates the relevant game view.
9. The player submits an answer through a REST endpoint.
10. The backend validates the submission, records the answer, and updates the participant score.
11. The frontend retrieves leaderboard data and can download the CSV report.

---

## 📁 Project Structure

```text
Full_Stack_EndTerm/
│
├── backend/
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/
│           │   └
