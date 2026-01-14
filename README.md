# Dynamic Approval App

A simple Spring Boot WebFlux application demonstrating a multi-stage approval workflow system.

## Tech Stack

- **Spring Boot 4.0.1** with WebFlux (reactive)
- **MariaDB** with R2DBC (reactive database driver)
- **Docker Compose** for database
- **Swagger UI** (springdoc-openapi 3.x) for API testing

---

## Quick Start

### 1. Start MariaDB

```bash
docker-compose up -d
```

### 2. Run the Application

```bash
./gradlew bootRun
```

### 3. Access Swagger UI

Open: http://localhost:8081/swagger-ui.html

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/approval/templates` | List all approval templates |
| GET | `/api/approval/templates/{id}` | Get template by ID |
| GET | `/api/approval/templates/{id}/stages` | Get stages for a template |
| POST | `/api/approval/templates` | Create new template |
| POST | `/api/approval/requests` | Submit approval request |
| GET | `/api/approval/requests/pending` | List pending requests |
| GET | `/api/approval/requests/user/{requesterId}` | Get requests by user |
| GET | `/api/approval/requests/{id}/status` | Get request status with history |
| POST | `/api/approval/requests/{id}/action` | Approve or reject a request |

---

## Testing Flow

### Pre-seeded Data

The application comes with sample templates:

| Template ID | Name | Stages |
|-------------|------|--------|
| 1 | Equipment Usage Request | 2 (TEAM_LEADER → DEPARTMENT_HEAD) |
| 2 | User Registration | 3 (TEAM_LEADER → DEPARTMENT_HEAD → ADMIN) |

---

### Flow 1: Successful Approval (2 Stages)

#### Step 1: View Available Templates

```bash
curl http://localhost:8081/api/approval/templates
```

**Response:**
```json
[
  {"id": 1, "name": "Equipment Usage Request", "requestType": "EQUIPMENT_USAGE", "totalStages": 2},
  {"id": 2, "name": "User Registration", "requestType": "USER_REGISTRATION", "totalStages": 3}
]
```

#### Step 2: Submit a Request

```bash
curl -X POST http://localhost:8081/api/approval/requests \
  -H "Content-Type: application/json" \
  -d '{
    "templateId": 1,
    "requesterId": "user001",
    "title": "Request for new laptop"
  }'
```

**Response:**
```json
{
  "id": 1,
  "templateId": 1,
  "requesterId": "user001",
  "title": "Request for new laptop",
  "currentStage": 1,
  "status": "PENDING"
}
```

#### Step 3: Check Request Status

```bash
curl http://localhost:8081/api/approval/requests/1/status
```

**Response:**
```json
{
  "request": {
    "id": 1,
    "currentStage": 1,
    "status": "PENDING"
  },
  "currentStageInfo": {
    "stageOrder": 1,
    "approverRole": "TEAM_LEADER"
  },
  "totalStages": 2,
  "actionHistory": []
}
```

#### Step 4: Team Leader Approves (Stage 1)

```bash
curl -X POST http://localhost:8081/api/approval/requests/1/action \
  -H "Content-Type: application/json" \
  -d '{
    "approverId": "leader001",
    "action": "APPROVE",
    "comment": "Approved by team leader"
  }'
```

**Response:** `currentStage` moves to `2`

```json
{
  "id": 1,
  "currentStage": 2,
  "status": "PENDING"
}
```

#### Step 5: Department Head Approves (Stage 2 - Final)

```bash
curl -X POST http://localhost:8081/api/approval/requests/1/action \
  -H "Content-Type: application/json" \
  -d '{
    "approverId": "manager001",
    "action": "APPROVE",
    "comment": "Final approval granted"
  }'
```

**Response:** Status becomes `APPROVED`

```json
{
  "id": 1,
  "currentStage": 2,
  "status": "APPROVED"
}
```

#### Step 6: Verify Final Status

```bash
curl http://localhost:8081/api/approval/requests/1/status
```

**Response:**
```json
{
  "request": {
    "id": 1,
    "status": "APPROVED"
  },
  "actionHistory": [
    {"stageOrder": 1, "approverId": "leader001", "action": "APPROVE"},
    {"stageOrder": 2, "approverId": "manager001", "action": "APPROVE"}
  ]
}
```

---

### Flow 2: Rejection at Any Stage

#### Step 1: Submit a New Request

```bash
curl -X POST http://localhost:8081/api/approval/requests \
  -H "Content-Type: application/json" \
  -d '{
    "templateId": 1,
    "requesterId": "user002",
    "title": "Request for expensive equipment"
  }'
```

#### Step 2: Team Leader Rejects

```bash
curl -X POST http://localhost:8081/api/approval/requests/2/action \
  -H "Content-Type: application/json" \
  -d '{
    "approverId": "leader001",
    "action": "REJECT",
    "comment": "Budget not available"
  }'
```

**Response:** Status becomes `REJECTED` immediately

```json
{
  "id": 2,
  "currentStage": 1,
  "status": "REJECTED"
}
```

---

### Flow 3: Create Custom Template

```bash
curl -X POST http://localhost:8081/api/approval/templates \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Vacation Request",
    "requestType": "VACATION",
    "approverRoles": ["TEAM_LEADER", "HR_MANAGER"]
  }'
```

**Response:**
```json
{
  "id": 3,
  "name": "Vacation Request",
  "requestType": "VACATION",
  "totalStages": 2
}
```

---

## Approval Flow Diagram

```
┌──────────────────────────────────────────────────────────────┐
│                    User Submits Request                      │
│                  (status: PENDING, stage: 1)                 │
└─────────────────────────┬────────────────────────────────────┘
                          │
                          ▼
              ┌───────────────────────┐
              │      Stage 1          │
              │    (TEAM_LEADER)      │
              └───────────┬───────────┘
                          │
            ┌─────────────┴─────────────┐
            │                           │
         APPROVE                      REJECT
            │                           │
            ▼                           ▼
┌───────────────────────┐    ┌───────────────────────┐
│      Stage 2          │    │      REJECTED         │
│  (DEPARTMENT_HEAD)    │    │    (Final State)      │
└───────────┬───────────┘    └───────────────────────┘
            │
  ┌─────────┴─────────┐
  │                   │
APPROVE             REJECT
  │                   │
  ▼                   ▼
┌─────────────┐    ┌───────────────────────┐
│  APPROVED   │    │      REJECTED         │
│(Final State)│    │    (Final State)      │
└─────────────┘    └───────────────────────┘
```

---

## Database Schema

```
approval_template (1) ──── (N) approval_stage
        │
        │
        └──── (N) approval_request ──── (N) approval_action
```

| Table | Description |
|-------|-------------|
| `approval_template` | Defines workflow (name, type, total stages) |
| `approval_stage` | Each step in the workflow (order, approver role) |
| `approval_request` | Actual requests submitted by users |
| `approval_action` | Audit log of approve/reject actions |

---

## Troubleshooting

### Database Connection Error

Make sure MariaDB is running:
```bash
docker-compose ps
docker-compose logs mariadb
```

### Port Already in Use

Change port in `application.yml`:
```yaml
server:
  port: 8082
```

### Swagger Not Loading

Ensure you're using `springdoc-openapi-starter-webflux-ui:3.0.1` (Spring Boot 4.x compatible).

---

## License

MIT
