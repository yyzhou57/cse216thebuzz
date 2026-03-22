# The Buzz — CSE 216 Team 14 (Skibidi Hawks)

A full-stack social platform built as a semester-long project for CSE 216 at Lehigh University (Spring 2025). The app allows users to create posts, leave comments, and interact with a social feed — similar to a simple Reddit/Twitter-style board.

> **Note:** The original database was hosted on Lehigh's course infrastructure (Dokku) and is no longer available. The backend will not connect without a valid `DATABASE_URL` pointing to a running PostgreSQL instance.

---

## Tech Stack

| Layer | Technologies |
|---|---|
| Backend | Java, Javalin 6, PostgreSQL (`pg`), Maven |
| Web Frontend | React 19, TypeScript, Vite, Axios |
| Mobile | Flutter (Dart) |
| Deployment | Dokku (Lehigh CSE servers) |

---

## Team

| Role | Name | Email |
|---|---|---|
| Project Manager | Marina Falzone | mjf326@lehigh.edu |
| Admin | Enas Salloum | ens227@lehigh.edu |
| Frontend | Kerrick Truong | ket327@lehigh.edu |
| Backend | Zachary Treichler | zdt227@lehigh.edu |
| Mobile | Yuwei Zhou | yuz327@lehigh.edu |

---

## Project Info

- **Semester:** Spring 2025
- **Team Number:** 14
- **Jira Board:** [View Sprint Tracking](https://lehigh-csb.atlassian.net/jira/software/projects/TUT/boards/1)
- **Original Bitbucket Repo:** https://bitbucket.org/ews2111/cse216_sp25_team_14

---

## Design Artifacts

1. [System Diagram](https://lucid.app/lucidchart/685e0c46-472a-4fb8-8a43-f21414bc337a/edit?viewport_loc=-467%2C-826%2C3226%2C1735%2C0_0&invitationId=inv_38619527-3145-4f23-960a-a4133d62054f)
2. [ERD](https://lucid.app/lucidchart/7c5f44a2-db4a-4e9a-9c30-784e45f2e72d/edit?viewport_loc=465%2C-580%2C1189%2C1089%2C0_0&invitationId=inv_68c3fdee-13aa-4d98-b382-13f604f98d85)
3. [Team Stories](https://docs.google.com/document/d/1yF_8Cfk0QbMs-cUOvpbAgR_AHGD74DKsaj2MNxTBcKY/edit?usp=sharing)
4. [API Routes](https://docs.google.com/document/d/16vrsO_6xbChtmP418iDLYhhWMG0P06BavxvhY7IdMdo/edit?usp=sharing)
5. [Mock Web UI (Figma)](https://www.figma.com/design/yVzeVzo3jMW3d15pBF8IDw/Untitled?node-id=0-1&p=f&t=estA75clhKB7WpOj-0)
6. [Mock Mobile UI](https://drive.google.com/file/d/1hSeFMZazqtxIN7AxK3wPaZIVb7if2aqm/view?usp=sharing)
7. [Unit Testing Descriptions](https://docs.google.com/document/d/1DWLbnMRXpsPYL09nkJ40Wfdk2sBw4DKma5qdGGoVC5U/edit?usp=sharing)
8. [State Machine Diagram](https://lucid.app/lucidchart/8d0d1edd-3bdc-4bd9-9fc9-af619b0b65ce/edit?beaconFlowId=D914957590EF7BA7&invitationId=inv_cf02673c-94c4-4974-8a23-968d9a0cc06f&page=0_0#)
9. [Idea State Diagram](https://lucid.app/lucidchart/20896084-1b61-4b0f-afe0-5ba378a7de88/edit?viewport_loc=-11%2C-11%2C2057%2C1095%2C0_0&invitationId=inv_f3c62889-d00e-47b3-ac52-3cd5a2ed09ca)

---

## Running Locally

### Prerequisites
- Java (JDK)
- Maven
- Node.js
- Flutter SDK (for mobile only)

### Backend

```bash
# From the repo root
mvn package -DskipTests
mvn exec:java
```

Requires a `DATABASE_URL` environment variable pointing to a PostgreSQL instance. The original school DB is no longer available — set up a local Postgres and set:

```bash
export DATABASE_URL=postgresql://localhost:5432/thebuzz
```

### Web Frontend

```bash
cd web
npm install
npm run dev
```

Runs on `http://localhost:5173`. Requires the backend to be running for API calls to work.

### Mobile (Flutter)

```bash
cd flutter_application_1
flutter pub get
flutter run
```

---

## Documentation

**JSDoc (Web):**
```bash
cd web
npm run docs
# then open web/docs/index.html
```

**Javadoc (Backend):**
Open `apidocs/index.html` in a browser.

---

## Deployment (Dokku)

```bash
git push dokku-skibidihawks main
```

Requires Dokku configured with `DATABASE_URL` and `PORT` env vars set on the server.