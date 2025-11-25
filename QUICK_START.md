# Quick Start Guide - MMIS Application

## Prerequisites Check

Before starting, ensure you have the following installed:

1. **Java 17 or higher**
   ```bash
   java -version
   ```
   Should show version 17 or higher

2. **Maven 3.6+**
   ```bash
   mvn -version
   ```

3. **Node.js 18+ and npm**
   ```bash
   node -v
   npm -v
   ```

## Step-by-Step Instructions

### Step 1: Start the Backend Server

Open a terminal and run:

```bash
cd mmis-mini/backend
mvn spring-boot:run
```

**What to expect:**
- Maven will download dependencies (first time only - takes a few minutes)
- Spring Boot will start on `http://localhost:8080`
- You'll see sample data being seeded in the console
- Look for: "Started MmisApplication in X.XXX seconds"

**Backend is ready when you see:**
```
Started MmisApplication in X.XXX seconds
```

### Step 2: Start the Frontend Server

Open a **NEW terminal window** (keep backend running) and run:

```bash
cd mmis-mini/frontend
npm install
npm run dev
```

**What to expect:**
- First time: `npm install` downloads dependencies (takes 1-2 minutes)
- Vite dev server starts on `http://localhost:5173`
- You'll see a local URL in the terminal

**Frontend is ready when you see:**
```
  VITE v5.0.8  ready in XXX ms

  ➜  Local:   http://localhost:5173/
```

### Step 3: Open the Application

Open your browser and navigate to:
```
http://localhost:5173
```

You should see the MMIS Dashboard with sample data already loaded!

---

## Testing Guide

### Test 1: Dashboard Overview

1. **Navigate to Dashboard** (home page)
2. **Verify metrics display:**
   - Total Assets: Should show 4 (from sample data)
   - Open Work Orders: Should show 2
   - Overdue Maintenance: Should show 2

### Test 2: Asset Management

**View Assets:**
1. Click "Assets" in the navigation
2. You should see a table with 4 sample assets:
   - TRN-001, TRN-002, COMP-001, COMP-002

**Create New Asset:**
1. Click "Add Asset" button
2. Fill in the form:
   - Asset Code: `TRN-003`
   - Name: `Test Train`
   - Location: `Platform 3`
   - Status: `ACTIVE`
3. Click "Create"
4. Verify the new asset appears in the table

**Edit Asset:**
1. Click "Edit" on any asset
2. Change the location or name
3. Click "Update"
4. Verify changes are reflected

**Delete Asset:**
1. Click "Delete" on an asset
2. Confirm deletion
3. Verify asset is removed from the table

**CSV Upload:**
1. Scroll to the "Upload Assets from CSV" section
2. Click "Choose File" and select `sample-assets.csv` (in root `mmis-mini/` folder)
3. Click "Upload CSV"
4. Verify success message showing records created
5. Refresh the table to see new assets

### Test 3: Work Orders

**View Work Orders:**
1. Click "Work Orders" in navigation
2. You should see 4 sample work orders

**Filter by Status:**
1. Use the "Filter by Status" dropdown
2. Select "OPEN"
3. Verify only open work orders are shown
4. Try other statuses: "IN_PROGRESS", "CLOSED", "All"

**Create Work Order:**
1. Click "Create Work Order"
2. Fill in:
   - Asset: Select from dropdown (e.g., TRN-001)
   - Description: `Test work order description`
   - Status: `OPEN`
   - Severity: `MEDIUM`
3. Click "Create"
4. Verify new work order appears in the table

**Close Work Order:**
1. Find an "OPEN" work order
2. Click "Close" button
3. Verify status changes to "CLOSED" and Closed Date is set

**Update Work Order:**
1. Click "Edit" on any work order
2. Change description or status
3. Click "Update"
4. Verify changes are saved

### Test 4: Maintenance Plans

**View Maintenance Plans:**
1. Click "Maintenance" in navigation
2. You should see 3 maintenance plans
3. Notice some rows are highlighted in yellow (overdue)

**Filter Overdue Plans:**
1. Check the "Show only overdue plans" checkbox
2. Verify only overdue plans are displayed
3. Uncheck to see all plans again

**Observe Overdue Highlighting:**
- Rows with `nextDueDate` in the past are highlighted
- Look for "(OVERDUE)" text next to due dates

---

## Testing API Endpoints Directly

You can also test the backend API directly using `curl` or a tool like Postman:

### Test Backend Health
```bash
curl http://localhost:8080/api/assets
```

Should return JSON array of assets.

### Test Metrics Endpoint
```bash
curl http://localhost:8080/api/metrics
```

Should return:
```json
{
  "totalAssets": 4,
  "openWorkOrders": 2,
  "overdueMaintenance": 2
}
```

### Access H2 Database Console

1. Open browser: `http://localhost:8080/h2-console`
2. Connection settings:
   - JDBC URL: `jdbc:h2:mem:mmisdb`
   - Username: `sa`
   - Password: (leave empty)
3. Click "Connect"
4. You can now run SQL queries to inspect the database

---

## Common Issues & Troubleshooting

### Backend won't start

**Issue: Port 8080 already in use**
```bash
# Find process using port 8080
lsof -ti:8080

# Kill the process (replace PID)
kill -9 <PID>
```

**Issue: Java version mismatch**
- Ensure Java 17+ is installed
- Check JAVA_HOME environment variable

**Issue: Maven dependencies failing**
```bash
# Clean and rebuild
cd backend
mvn clean install
mvn spring-boot:run
```

### Frontend won't start

**Issue: Port 5173 already in use**
- Vite will automatically try the next available port
- Or kill the process: `lsof -ti:5173 | xargs kill -9`

**Issue: npm install fails**
```bash
# Delete node_modules and reinstall
cd frontend
rm -rf node_modules package-lock.json
npm install
```

### CORS errors in browser console

**Symptoms:** Network requests fail with CORS errors

**Solution:**
- Verify backend is running on port 8080
- Verify frontend is running on port 5173
- Check browser console for exact error
- Ensure backend CORS config allows `http://localhost:5173`

### Data not showing

**Symptoms:** Empty tables or "Loading..." forever

**Check:**
1. Backend is running (check terminal)
2. Backend accessible: `curl http://localhost:8080/api/assets`
3. Browser console for errors (F12 → Console tab)
4. Network tab for failed requests

**Reset sample data:**
- Restart the backend (Ctrl+C then `mvn spring-boot:run`)
- Sample data is seeded on every startup

### CSV upload not working

**Check:**
1. File format is correct (assetCode,name,location,status)
2. File is a .csv file
3. Browser console for error messages
4. Backend terminal for error logs

---

## Sample CSV Format for Testing

Create a file `test-assets.csv`:

```csv
assetCode,name,location,status
TRN-100,Test Train 100,Platform 10,ACTIVE
COMP-100,Test Component 100,Workshop C,ACTIVE
TRN-101,Test Train 101,Platform 11,INACTIVE
```

Then upload via the Assets page.

---

## Stopping the Application

1. **Stop Frontend:** In the frontend terminal, press `Ctrl+C`
2. **Stop Backend:** In the backend terminal, press `Ctrl+C`

---

## Next Steps

Once everything is working:

1. **Explore the code** - Check out the clean architecture:
   - Backend: Entity → Repository → Service → Controller
   - Frontend: Components → API Client → Types

2. **Modify features** - Try adding:
   - Search functionality
   - Pagination for large tables
   - Export to CSV
   - Additional filters

3. **Database inspection** - Use H2 Console to:
   - Run SQL queries
   - Inspect relationships
   - Understand the data model

Enjoy exploring the MMIS application! 🚀
