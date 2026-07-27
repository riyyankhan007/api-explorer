# API Explorer

API Explorer is an OpenAPI-first workspace for parsing API specs, exploring endpoints and schemas, and testing requests with a built-in **Try It** flow.

## What it does

- Paste an OpenAPI spec and parse it instantly
- Browse endpoints, parameters, request bodies, responses, and schemas
- Open a macOS-style **Add Spec** window
- Execute requests against real APIs with **Try It**
- Validate required parameters and JSON request bodies before sending

## Tech stack

- React + TypeScript + Vite
- Spring Boot backend
- OpenAPI parser and HTTP execution service

## Current capabilities

- OpenAPI spec parsing
- Endpoint and schema rendering
- Server selection from the spec
- Request execution through the backend
- Path, query, and header parameters
- JSON request body support
- Response status, timing, and body display

## Getting started

1. Start the Spring Boot server
2. Start the React frontend
3. Open the app in your browser
4. Click **Add Spec** and paste an OpenAPI document

## Roadmap

- Authentication support
- Custom headers
- Environment variables
- Request history
- Saved projects
- Contract validation
- API health scoring

---

Built for developers who want a cleaner, smarter way to work with OpenAPI specs.
