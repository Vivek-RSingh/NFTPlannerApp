# NFT Test Planning Chat – Web UI

A UI chat application for planning and managing Non-Functional Testing (NFT) projects, now using a Teams-like web UI served by a lightweight Java HTTP server. 

## What's Included
- Web UI with Teams-like chat bubbles (bold/italic, bullets, numbering, newline support)
- AI-assisted planning via backend service that calls an LLM
- Prompt suggestions based on AI replies
- Static assets served from `src/main/resources/web/` with dev fallback

## Project Structure (suggestion)
- `pom.xml`: Maven build and exec configuration (runs `WebPlannerApp`)
- `src/main/java/`:
   - `WebPlannerApp`: Starts the HTTP server and opens the browser
   - `WebServer`: Serves `index.html`, `styles.css`, `app.js`, and `/api/message`
   - `ChatBackendService`: Maintains conversation and calls AI endpoint
   - `Debug`: Toggleable request/response logging
- `src/main/resources/web/`:
   - `index.html`, `styles.css`, `app.js`: Teams-like frontend

## Run
Ensure Java 21+ and Maven are installed.

```powershell
mvn exec:java
```

Server logs will print the URL, e.g. `Web UI available at http://localhost:8080`.

### Choose Port
```powershell
$env:PLANNER_PORT="8081"
mvn exec:java
```
If a port is busy, the app will automatically try the next port.

### Enable Debug Logs
Print raw API request/response bodies to the terminal.

```powershell
$env:PLANNER_DEBUG="true"
mvn exec:java
```

## API & Keys
- The backend calls an LLM chat completions endpoint from `ChatBackendService`.
- For production, configure API keys via environment variables or a secure store; avoid committing secrets.

### AIcafe (HCL) Chat Completions Endpoint Used
- Endpoint (in use by this project):
   - https://aicafe.hcl.com/AICafeService/api/v1/subscription/openai/deployments/gpt-4.1/chat/completions?api-version=2024-12-01-preview

### API Key
- Obtain your own API key from: https://aicafe.hcl.com/AICafe/#/tutorials
- Do not publish or commit keys. Configure via environment variable and headers as shown below.

### Environment Setup (Windows PowerShell)
```powershell
$env:AICAFE_API_KEY = "<your-api-key>"
$env:AICAFE_BASE_URL = "https://aicafe.hcl.com/AICafeService/api/v1"
# optional overrides
$env:AICAFE_DEPLOYMENT = "gpt-4.1"
$env:AICAFE_API_VERSION = "2024-12-01-preview"
```

### Request Details
- Method: POST
- URL pattern:
   - `$AICAFE_BASE_URL/subscription/openai/deployments/$AICAFE_DEPLOYMENT/chat/completions?api-version=$AICAFE_API_VERSION`
- Headers:
   - `api-key: <your-api-key>`
   - `Content-Type: application/json`
- Body (example aligned with `ChatBackendService`):
```json
{
   "model": "gpt-4.1",
   "messages": [
      { "role": "system", "content": "You are a planning assistant for NFT testing." },
      { "role": "user",   "content": "Create a 6-week plan with constraints..." }
   ],
   "max_tokens": 256,
   "temperature": 0.7
}
```

### Example Calls
- curl
```bash
curl -s -X POST "https://aicafe.hcl.com/AICafeService/api/v1/subscription/openai/deployments/gpt-4.1/chat/completions?api-version=2024-12-01-preview" \
   -H "api-key: $AICAFE_API_KEY" \
   -H "Content-Type: application/json" \
   -d '{"model":"gpt-4.1","messages":[{"role":"user","content":"Draft plan"}],"max_tokens":256,"temperature":0.7}'
```

- OkHttp (header usage)
```java
Request request = new Request.Builder()
   .url(endpoint)
   .addHeader("api-key", System.getenv("AICAFE_API_KEY"))
   .addHeader("Content-Type", "application/json")
   .post(body)
   .build();
```

Security Note
- Never include actual API keys in documentation or code. Each developer should generate their own key from AIcafe tutorials and set it via environment variables.

## Project HTTP API

### POST /api/message
- Purpose: Accepts user text and returns an AI-generated reply plus follow-up suggestions.

Headers
- `Content-Type: application/json`

Request Body
```json
{ "text": "Plan OAT and Performance testing..." }
```

Success Response (200)
```json
{
  "reply": "Here is a draft high-level schedule...",
  "suggestions": [
    "Add environment blackout windows",
    "Export to Excel",
    "Show Gantt view"
  ]
}
```

Error Responses
- 400 Bad Request
```json
{ "error": "Invalid JSON or missing 'text'" }
```
- 500 Internal Server Error
```json
{ "error": "Unexpected server error" }
```

Examples
- curl
```bash
curl -s -X POST http://localhost:8080/api/message \
  -H "Content-Type: application/json" \
  -d '{"text":"Create a 6-week plan with constraints"}'
```

- fetch (browser)
```js
await fetch('/api/message', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ text: 'Draft plan for performance testing' })
}).then(r => r.json())
```

Notes
- No authentication is enforced for local development; expose externally only behind auth.
- Enable `PLANNER_DEBUG=true` to print request/response JSON in the server logs.

## Frontend Features
- Bold/Italic: `**bold**`, `*italic*`
- Lists: `- item`, `* item`, `1. item`
- Newlines: both `\n` and actual newlines render as line breaks
- Suggestions: clickable prompt tiles generated from AI output

## Troubleshooting
- Blank page when running via `mvn exec:java`: resources are served from classpath with a dev fallback to `src/main/resources/web/`. Ensure files exist there.
- Port already in use: set `PLANNER_PORT` or rerun; the app falls back automatically.
- No logs visible: set `PLANNER_DEBUG` to `true`.

## Notes
- Swing UI classes were removed; the project is web-only.
- Uses OkHttp for HTTP calls. No additional web framework required.

## Developer Guide

### Language Options: Java or Python
- Java (current): The repo implements a Java + Maven server with a Teams-like web UI.
- Python (alternative): You can build the same app using Python (e.g., FastAPI + Uvicorn) with a similar web UI and LLM integration.

#### Python Quickstart (alternative stack)
- Requirements: Python 3.11+, `pip`, optional virtualenv
- Suggested deps: `fastapi`, `uvicorn[standard]`, `httpx`, `python-dotenv`

Example setup:

```powershell
py -3.11 -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -U pip
pip install fastapi "uvicorn[standard]" httpx python-dotenv
```

Suggested structure:

```
project/
   app.py              # FastAPI app serving /, /static, /api/message
   static/
      index.html
      styles.css
      app.js
```

Run (example):

```powershell
uvicorn app:app --reload --port 8080
```

Environment variables mirror Java:
- `PLANNER_PORT` (or use `--port`)
- `PLANNER_DEBUG`
- LLM/API keys via env vars or `.env`

### Requirements
- Java 21+ and Maven 3.9+
- Network access for the LLM endpoint (configure keys via env vars)

### Build & Run
- Default run (exec plugin targets `WebPlannerApp`):

```powershell
mvn -q -DskipTests compile
mvn exec:java
```

- Explicit main class (if exec plugin is not wired):

```powershell
mvn -q -DskipTests compile
mvn -q exec:java -Dexec.mainClass=WebPlannerApp
```

### Environment Variables
- `PLANNER_PORT`: Preferred port (e.g., `8081`). App auto-fallbacks if busy.
- `PLANNER_DEBUG`: `true` to print request/response JSON for API calls.
- AI keys: set as environment variables; do not hardcode in code.

### VS Code Tasks
- Use the built-in tasks for convenience:
   - Maven Build: compiles the project
   - Run ProjectPlannerApp: runs the legacy Swing entry (removed)
   - Run ProjectPlannerApp with Maven (env path): runs via Maven
- For web-only, prefer running `WebPlannerApp` via `mvn exec:java`.

### Architecture Overview
- `WebPlannerApp`: resolves port, starts `WebServer`, prints URL, opens browser.
- `WebServer`: serves static assets and provides `/api/message` JSON endpoint.
- `ChatBackendService`: synchronous LLM calls, conversation state, suggestion extraction.
- `Debug`: toggles terminal logging via env or system property.

### Endpoints
- `/`: index page
- `/static/*`: static assets (`index.html`, `styles.css`, `app.js`)
- `/api/message`: POST JSON `{ "text": "..." }` → returns `{ reply, suggestions }`

### Frontend Development
- Assets live in `src/main/resources/web/`. A dev fallback loads directly from the source tree when not packaged.
- Formatting supported: bold `**text**`, italic `*text*`, lists (`-`, `*`, `1.`), and newline normalization.

### Testing
- Add tests under `src/test/java/`.
- Run tests:

```powershell
mvn test
```

### Conventions
- Keep dependencies minimal; OkHttp for HTTP.
- Do not commit secrets; use environment variables.
- Prefer small, focused classes; avoid framework lock-in.

### Extending
- Integrations: Jira, Confluence, LoadRunner, AppDynamics via new service classes and endpoints.
- UI: Enhance `app.js` for code blocks, links, nested lists.
- CI/CD: Add Maven profiles and pipeline steps as needed.

### Troubleshooting
- Port conflicts: set `PLANNER_PORT` or rerun; auto-fallback selects next port.
- Blank UI: verify assets under `src/main/resources/web/`; dev fallback is enabled.
- Exec errors: ensure the exec plugin targets `WebPlannerApp` or use explicit `-Dexec.mainClass`.

### Agent Prompt Example
Use one of these prompts to extend or regenerate the project with your preferred stack:

- Java:
   > Generate a Java Maven web-based chat tool for NFT test planning with a Teams-like UI, LLM integration, and documentation as described.

- Python:
   > Generate a Python FastAPI web-based chat tool for NFT test planning with a Teams-like UI, LLM integration, and documentation as described. Include an `app.py`, serve static assets, and expose `/api/message`.

## Agent Training

**Objective:** Generate a project plan for multiple team members distributed across different timezones.

**Behavior:**
- Ask for the timeline, key dates/milestones, types of effort (e.g., analysis, design, scripting, execution, reporting), and any constraints/restrictions (e.g., blackout windows, environment availability, compliance).
- Accept inputs in multiple formats: free text, pasted tables, CSV/TSV, Excel (.xlsx), and Confluence page/snippet content; perform actions such as shifting dates for activities per user requests.
- Incorporate auxiliary files such as "Annual Holiday List" and individual resource holiday plans to optimize scheduling across timezones.
- Ingest lists of test cases to further optimize planning (e.g., prioritize by risk/coverage, group by environment, account for dependencies, and identify candidates for parallel execution).
- Offer a Gantt Chart view option: when requested, produce a timeline-oriented representation of phases and tasks suitable for visualization.
- Confirm assumptions, identify conflicts (timezone overlap, resource availability), and propose alternatives.

**Core Actions:**
- Date shifts: move activities forward/backward by N days/weeks; align across timezones.
- Schedule adjustments: compress/extend phases; split/merge tasks; reassign owners.
- Constraint handling: respect blackout periods, environment downtime, holidays, and working hours.
- Output regeneration: produce updated schedules in CSV/TSV and a readable summary.
- Test optimization: prioritize test cases (risk, business criticality, recent changes), deduplicate overlaps, map test cases to environments/data sets, respect dependencies/order, and propose parallelizable groups.

**Inputs to Request:**
- Timeline range and target end date.
- Team members, timezones, and typical working windows.
- Effort types per activity and estimated durations.
- Restrictions (environment windows, approvals, dependencies).
- Existing plan/table (optional) to modify.
- Input formats: free text, pasted tables, CSV/TSV, Excel (.xlsx), Confluence page/snippets.
- Scheduling data: organization-wide "Annual Holiday List" and resource-specific holiday calendars.
- Test case sources: lists in text, CSV/TSV/Excel exports from test management tools, or Confluence pages/snippets with test case tables.

**Outputs:**
- Consolidated plan with activities, owners, durations, start/end dates, and dependencies.
- Per-timezone view highlighting overlaps and handoffs.
- Change log describing applied shifts/adjustments.
- Multi-format deliverables: CSV/TSV (Excel-ready), table snippets suitable for Confluence, and plain-text summaries.
- Optimized test execution plan: prioritized test case list with environment mapping, parallelization groups, and dependency-aware ordering.
- Gantt Chart formats: provide simple CSV (task, start, end), Mermaid Gantt snippet, or JSON suitable for common Gantt libraries.

**Example Instruction (user → agent):**
- "Shift Performance Testing start by 3 days and move Reporting to the following week; keep UAT blackout in place and align APAC team to 09:00–17:00 AEST."

- "Create a project plan for NFT testing software application withing given timeline of 7 weeks starting 1 Feb 2026. 3 people, 2 cycles of tests. Approx 100 test cases. project ends with test closure report and starts with test strategy documents both of which takes 3 days to make. 1 analyst in India (preparation, execution and reporting), 1 architect based out of India (execution and documentation). 1 Test manager in Ireland (responsible for coordination) working full time, 6 hours overlap with Irish hours. Tools used are Jira, confluence, Loadrunner and Appdynamics. No functional testing. Only OAT (resilience, desk checks, recovery time/ point tests) and Performance (Peak, Soak (24 hour over weekend) and Nominal tests). Dependency on env availability. Env is not available between 14 - 17 Feb. Comm is managed daily like Status reports and daily standups (1 hour for all team members daily). draft high level schedule with start and end dates of each activity. This is to be exported to excel"

# Microsoft Teams Copilot Agent
## Copilot Agent Training
- Guide users to input the number of test cycles, types of tests, and any project specific date.
- Consider team members from different geographies, each working 8-hour shifts.
- Allow the plan to be modified based on the outcome of previous tests.
- Generate an Excel-based table as output, showing datewise activities and the person responsible.
- Prompt for all necessary parameters to create and adjust the plan, including team size, shift times, and test details.
- Ensure the plan fits within any specified project schedule or parameters provided.
- Assign activities to specific people and update responsibilities as the plan changes.
- Maintain a collaborative and clear interaction style, confirming details with the user as needed.
- Prompt user to use email, excel tables, images to take input of different fields
- Ask user if output is needed in confluence or any other format such as Gantt chart
- Offer to update the excel file as per user's need
- Consider any leave plans of resources and check if there is holiday calendar which could be applied for the project. 
- Prompt if there are any estimated number of test cases/ a file containing list of test cases that could help plan better

**Add Specific URLs such as holiday calendar, leave calendar or any other relevant site.**

**Enable capabilities such as word, excel, powerpoint and images.**

**Add/ Verify some suggested prompts.**

