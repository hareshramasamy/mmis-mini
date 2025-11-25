# MMIS - Maintenance Management Information System

A full-stack mini web application for managing assets, maintenance plans, and work orders. This project demonstrates enterprise-level software development practices suitable for portfolio projects.

## Tech Stack

### Backend
- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Web** - REST API endpoints
- **Spring Data JPA** - Database persistence
- **H2 Database** - In-memory database for development
- **Lombok** - Reduces boilerplate code
- **Spring Validation** - Request validation
- **Maven** - Dependency management

### Frontend
- **React 18** - UI library
- **TypeScript** - Type safety
- **Vite** - Build tool and dev server
- **React Router** - Client-side routing
- **Axios** - HTTP client
- **CSS** - Custom styling (no framework)

## Features

1. **Asset Management**
   - Create, read, update, delete assets
   - Bulk upload assets via CSV
   - Asset status tracking (ACTIVE/INACTIVE)

2. **Work Order Management**
   - Create and manage work orders
   - Filter by status (OPEN, IN_PROGRESS, CLOSED)
   - Quick close functionality
   - Severity levels (LOW, MEDIUM, HIGH)

3. **Maintenance Planning**
   - Schedule maintenance plans for assets
   - Automatic calculation of next due dates
   - Identify overdue maintenance
   - Filter to show only overdue plans

4. **Dashboard**
   - Overview metrics:
     - Total assets
     - Open work orders
     - Overdue maintenance plans

## Project Structure

```
mmis-mini/
├── backend/                    # Spring Boot application
│   ├── src/main/java/com/example/mmis/
│   │   ├── entity/            # JPA entities
│   │   ├── repository/        # Data repositories
│   │   ├── dto/               # Data transfer objects
│   │   ├── service/           # Business logic
│   │   ├── controller/        # REST controllers
│   │   ├── config/            # Configuration (CORS, data seeding)
│   │   └── exception/         # Exception handling
│   ├── src/main/resources/
│   │   └── application.yml    # Application configuration
│   └── pom.xml                # Maven dependencies
│
├── frontend/                   # React application
│   ├── src/
│   │   ├── api/               # API client
│   │   ├── pages/             # Page components
│   │   ├── types.ts           # TypeScript types
│   │   ├── App.tsx            # Main app component
│   │   ├── App.css            # Global styles
│   │   └── main.tsx           # Entry point
│   ├── package.json           # NPM dependencies
│   └── vite.config.ts         # Vite configuration
│
└── README.md                   # This file
```

## Getting Started

### Prerequisites

- **Java 17** or higher
- **Maven 3.6+**
- **Node.js 18+** and **npm**

### Backend Setup

1. Navigate to the backend directory:
   ```bash
   cd backend
   ```

2. Build and run the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```

   The backend will start on `http://localhost:8080`

3. Access H2 Console (optional):
   - URL: `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:mem:mmisdb`
   - Username: `sa`
   - Password: (leave empty)

### Frontend Setup

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Start the development server:
   ```bash
   npm run dev
   ```

   The frontend will start on `http://localhost:5173`

### Using the Application

1. Start both backend and frontend servers (in separate terminals).

2. Open your browser and navigate to `http://localhost:5173`

3. The application comes pre-loaded with sample data:
   - 4 sample assets (trains and components)
   - 3 maintenance plans (some overdue)
   - 4 work orders (various statuses)

## API Endpoints

### Assets
- `GET /api/assets` - Get all assets
- `GET /api/assets/{id}` - Get asset by ID
- `POST /api/assets` - Create new asset
- `PUT /api/assets/{id}` - Update asset
- `DELETE /api/assets/{id}` - Delete asset
- `POST /api/assets/upload-csv` - Bulk upload assets from CSV

### Work Orders
- `GET /api/workorders` - Get all work orders (optional query params: `status`, `assetId`)
- `GET /api/workorders/{id}` - Get work order by ID
- `POST /api/workorders` - Create new work order
- `PUT /api/workorders/{id}` - Update work order
- `PATCH /api/workorders/{id}/close` - Close work order
- `DELETE /api/workorders/{id}` - Delete work order

### Maintenance Plans
- `GET /api/maintenance/plans` - Get all maintenance plans
- `POST /api/maintenance/plans` - Create new maintenance plan
- `PUT /api/maintenance/plans/{id}` - Update maintenance plan
- `DELETE /api/maintenance/plans/{id}` - Delete maintenance plan
- `GET /api/maintenance/overdue` - Get overdue maintenance plans

### Metrics
- `GET /api/metrics` - Get dashboard metrics

## CSV Upload Format

When uploading assets via CSV, use the following format:

```csv
assetCode,name,location,status
TRN-003,Train Engine Gamma,Platform 3,ACTIVE
COMP-003,Generator Unit 1,Workshop B,ACTIVE
COMP-004,Cooling System,Station Building,INACTIVE
```

**Required columns:**
- `assetCode` (must be unique)
- `name`

**Optional columns:**
- `location`
- `status` (defaults to ACTIVE if not provided)

## Key Features Explained

### Automatic Next Due Date Calculation
When creating or updating a maintenance plan, if `nextDueDate` is not provided but `lastPerformedDate` is, the system automatically calculates:
```
nextDueDate = lastPerformedDate + frequencyDays
```

### Overdue Maintenance Detection
A maintenance plan is considered overdue if:
```
nextDueDate < today
```

### Work Order Status Flow
- **OPEN** → **IN_PROGRESS** → **CLOSED**
- When a work order is closed, `closedDate` is automatically set to the current date

## Database Schema

### Asset
- `id` (Long, Primary Key)
- `assetCode` (String, Unique, Not Null)
- `name` (String, Not Null)
- `location` (String)
- `status` (String: ACTIVE | INACTIVE)

### MaintenancePlan
- `id` (Long, Primary Key)
- `asset_id` (Foreign Key to Asset)
- `frequencyDays` (Integer)
- `lastPerformedDate` (LocalDate)
- `nextDueDate` (LocalDate)

### WorkOrder
- `id` (Long, Primary Key)
- `asset_id` (Foreign Key to Asset)
- `description` (String)
- `status` (String: OPEN | IN_PROGRESS | CLOSED)
- `openedDate` (LocalDate)
- `closedDate` (LocalDate, Nullable)
- `severity` (String: LOW | MEDIUM | HIGH)

## Development Notes

- The H2 database is in-memory and resets when the backend restarts
- CORS is configured to allow requests from `http://localhost:5173`
- Sample data is automatically seeded on application startup
- The frontend uses React Router for client-side navigation

## Troubleshooting

### Backend won't start
- Ensure Java 17+ is installed: `java -version`
- Ensure port 8080 is not in use
- Check Maven is installed: `mvn -version`

### Frontend won't start
- Ensure Node.js 18+ is installed: `node -v`
- Delete `node_modules` and `package-lock.json`, then run `npm install` again

### CORS errors
- Verify backend is running on `http://localhost:8080`
- Verify frontend is running on `http://localhost:5173`
- Check browser console for specific error messages

### Data not showing
- Check browser console for API errors
- Verify backend is running and accessible at `http://localhost:8080/api/assets`
- Check network tab in browser dev tools

## License

This project is created as a portfolio demonstration project.
