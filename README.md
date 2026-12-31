# AI Email Reply Generator

Generate professional email replies in one click, from a Gmail extension or a web app, using Google Gemini.

**Live demo:** https://bejewelled-pastelito-a2b067.netlify.app
(Backend runs on a free server, so the first reply can take up to a minute.)

## Features
- Chrome extension adds an **AI Reply** button inside Gmail compose and reply boxes
- React web app: paste an email, choose a tone, generate and copy the reply
- Spring Boot REST API that keeps the AI logic separate from the clients

## Tech Stack
- **Backend:** Java, Spring Boot, WebClient, Google Gemini API
- **Frontend:** React, Vite, Material UI
- **Extension:** JavaScript, Chrome Extension (Manifest V3)
- **Deployment:** Render (Docker) for the backend, Netlify for the web app

## API
`POST /api/email/generate`

    {"emailContent": "Can we move the meeting to Friday?", "tone": "formal"}

## Run locally
1. Backend: set `GEMINI_URL` (ending in `?key=`) and `GEMINI_KEY`, then run `./mvnw spring-boot:run` inside `Email-Generator-sb/Email-Generator-sb`
2. Web app: `cd email-writer-react && npm install && npm run dev`
3. Extension: open `chrome://extensions`, enable Developer mode, click **Load unpacked**, and choose the `Email writer extension` folder

## Folder structure
- `Email-Generator-sb/Email-Generator-sb` - Spring Boot backend
- `email-writer-react` - React web app
- `Email writer extension` - Gmail Chrome extension
- `postman` - API test collection
