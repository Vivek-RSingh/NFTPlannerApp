## Copilot Regeneration Instruction

Use these instructions to regenerate or extend the project with an AI agent or Copilot.

1. **Project Purpose**
   - Build a Java-based chat application for planning and managing NFT (Non-Functional Testing) projects: scheduling, reporting, and collaboration.
   - Support multiple roles and integrate with Jira, Confluence, LoadRunner, and AppDynamics.
   - Provide a Teams-like web UI for chat-based interaction, test scheduling, and document/report generation.

2. **Workspace Structure**
   - Maven for build and dependency management (`pom.xml`).
   - Java sources in `src/main/java/`.
   - Static web assets in `src/main/resources/web/` (index.html, styles.css, app.js).
   - README for usage and setup.

3. **Key Features**
   - Web chat UI (Teams-like): resizable bubbles, auto-scroll, bold/italic, bullets/numbering, newline handling.
   - LLM integration to assist in test planning/management; prompt suggestions extracted from AI replies.
   - API connectivity with configurable keys (do not hardcode in code; use env vars).
   - Daily status and standup support, environment availability constraint handling.

4. **Build & Run**
   - Build: `mvn compile`
   - Run (web app): `mvn exec:java` (exec plugin is configured to run `WebPlannerApp`).
   - Debug logs: set `PLANNER_DEBUG=true` (prints request/response JSON).
   - Port selection: set `PLANNER_PORT=8081` (app auto-fallbacks if the port is busy).

5. **Customization**
   - Adapt team roles, test cycles, and tool integrations per organization needs.
   - Extend frontend formatting (code blocks, links) or backend endpoints as required.

6. **Agent Prompt Example**
   - "Generate a Java Maven web-based chat tool for NFT test planning with a Teams-like UI, LLM integration, and documentation as described."

---

## Copilot Instructions for Test Planning Chat Project

### Project Overview
A Java+Maven project with a lightweight HTTP server serving a Teams-like web UI. The backend calls an LLM to assist planning; Swing UI has been removed.

### Key Files & Structure
- `pom.xml`: Maven build and exec configuration (runs `WebPlannerApp`).
- `src/main/java/`: `WebPlannerApp`, `WebServer`, `ChatBackendService`, `Debug`.
- `src/main/resources/web/`: `index.html`, `styles.css`, `app.js`.
- `README.md`: Project documentation.

### Developer Workflow
1. **Build:**
   - `mvn compile`
2. **Run Web App:**
   - `mvn exec:java`
   - Optional: `PLANNER_PORT=8081` to choose port; `PLANNER_DEBUG=true` for API logs.
3. **Add Code:**
   - Place Java classes in `src/main/java/` and web assets in `src/main/resources/web/`.
4. **Testing:**
   - Add tests in `src/test/java/`; run with `mvn test` (if tests exist).

### Patterns & Conventions
- Use Maven for dependency management/builds.
- Keep secrets in environment variables; avoid committing API keys.
- Aim for minimal dependencies (OkHttp for HTTP calls).

### Integration Points
- Add dependencies in `pom.xml` under `<dependencies>`.
- Configure external endpoints and keys via env vars or system properties.

### Troubleshooting
- Ensure Java 21+ and Maven are installed and on PATH.
- If `mvn exec:java` fails, confirm `exec-maven-plugin` is configured and `WebPlannerApp` exists.
- Blank UI: verify assets under `src/main/resources/web/`; dev fallback reads from the source tree.

---
Keep instructions concise and focused on the web-only Java/Maven workflow.
