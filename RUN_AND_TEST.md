# How to Run and Test the MMIS Application

## Quick Start (3 Simple Steps)

### Step 1: Start Backend

Open Terminal 1:
```bash
cd mmis-mini/backend
mvn spring-boot:run
```

✅ **Wait for:** `Started MmisApplication in X.XXX seconds`
✅ **Backend runs on:** `http://localhost:8080`

### Step 2: Start Frontend

Open Terminal 2 (new terminal window):
```bash
cd mmis-mini/frontend
npm install
npm run dev
```

✅ **Wait for:** `Local: http://localhost:5173/`
✅ **Frontend runs on:** `http://localhost:5173`

### Step 3: Open Browser

Navigate to: **http://localhost:5173**

---

## Complete Testing Checklist

### ✅ Test 1: Dashboard
- [ ] Open http://localhost:5173
- [ ] Dashboard shows 3 metric cards
- [ ] Total Assets: 4
- [ ] Open Work Orders: 2
- [ ] Overdue Maintenance: 2

### ✅ Test 2: Assets Page

**View Assets:**
- [ ] Click "Assets" in navigation
- [ ] See table with 4 sample assets

**Create Asset:**
- [ ] Click "Add Asset" button
- [ ] Fill form: Code=`TEST-001`, Name=`Test Asset`, Location=`Test Location`
- [ ] Click "Create"
- [ ] New asset appears in table

**Edit Asset:**
- [ ] Click "Edit" on any asset
- [ ] Change name or location
- [ ] Click "Update"
- [ ] Changes reflected in table

**Delete Asset:**
- [ ] Click "Delete" on an asset
- [ ] Confirm deletion
- [ ] Asset removed from table

**CSV Upload:**
- [ ] Scroll to "Upload Assets from CSV"
- [ ] Click "Choose File"
- [ ] Select `sample-assets.csv` from `mmis-mini/` folder
- [ ] Click "Upload CSV"
- [ ] See success message with records created
- [ ] New assets appear in table

### ✅ Test 3: Work Orders Page

**View Work Orders:**
- [ ] Click "Work Orders" in navigation
- [ ] See table with 4 sample work orders

**Filter by Status:**
- [ ] Use dropdown: Select "OPEN"
- [ ] Only open work orders shown
- [ ] Try "IN_PROGRESS", "CLOSED", "All"

**Create Work Order:**
- [ ] Click "Create Work Order"
- [ ] Select asset from dropdown
- [ ] Enter description
- [ ] Select status and severity
- [ ] Click "Create"
- [ ] New work order appears

**Close Work Order:**
- [ ] Find an "OPEN" work order
- [ ] Click "Close" button
- [ ] Status changes to "CLOSED"
- [ ] Closed Date is set

**Update Work Order:**
- [ ] Click "Edit" on any work order
- [ ] Modify description or status
- [ ] Click "Update"
- [ ] Changes saved

### ✅ Test 4: Maintenance Page

**View Maintenance Plans:**
- [ ] Click "Maintenance" in navigation
- [ ] See table with 3 maintenance plans
- [ ] Some rows highlighted in yellow (overdue)

**Filter Overdue:**
- [ ] Check "Show only overdue plans"
- [ ] Only overdue plans displayed (2 items)
- [ ] Uncheck to see all plans

**Verify Overdue Highlighting:**
- [ ] Rows with past due dates are yellow
- [ ] "(OVERDUE)" text shown next to due dates

---

## API Testing (Optional)

### Test Backend API Directly

**Using curl:**

```bash
# Get all assets
curl http://localhost:8080/api/assets

# Get metrics
curl http://localhost:8080/api/metrics

# Get all work orders
curl http://localhost:8080/api/workorders

# Get overdue maintenance
curl http://localhost:8080/api/maintenance/overdue
```

**Using the test script:**
```bash
cd mmis-mini
./test-api.sh
```

### Access H2 Database Console

1. Open: `http://localhost:8080/h2-console`
2. Enter:
   - JDBC URL: `jdbc:h2:mem:mmisdb`
   - Username: `sa`
   - Password: (empty)
3. Click "Connect"
4. Run SQL: `SELECT * FROM ASSETS;`

---

## Troubleshooting

### Backend Issues

**Problem: Port 8080 in use**
```bash
# Find and kill process
lsof -ti:8080 | xargs kill -9
```

**Problem: Java version wrong**
```bash
java -version  # Should be 17+
```

**Problem: Maven build fails**
```bash
cd backend
mvn clean install
```

### Frontend Issues

**Problem: Port 5173 in use**
- Vite will auto-use next port (check terminal output)

**Problem: npm install fails**
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
```

### Application Issues

**Problem: CORS errors in browser**
- Ensure backend running on :8080
- Ensure frontend running on :5173
- Check browser console (F12)

**Problem: Empty tables / no data**
- Check backend terminal for errors
- Verify: `curl http://localhost:8080/api/assets`
- Restart backend (Ctrl+C, then `mvn spring-boot:run`)

**Problem: CSV upload fails**
- Check file format matches: `assetCode,name,location,status`
- Check browser console for errors
- Verify file is .csv format

---

## Sample Data

The application comes pre-loaded with:

- **4 Assets:**
  - TRN-001: Train Engine Alpha
  - TRN-002: Train Engine Beta
  - COMP-001: Brake System A
  - COMP-002: HVAC Unit 1

- **3 Maintenance Plans:**
  - 2 overdue (nextDueDate in past)
  - 1 not overdue

- **4 Work Orders:**
  - 2 OPEN
  - 1 IN_PROGRESS
  - 1 CLOSED

---

## Stopping the Application

1. **Stop Frontend:** Press `Ctrl+C` in Terminal 2
2. **Stop Backend:** Press `Ctrl+C` in Terminal 1

---

## Next Steps

1. ✅ Verify all checklist items work
2. ✅ Explore the code structure
3. ✅ Modify features (add search, filters, etc.)
4. ✅ Use H2 Console to inspect database
5. ✅ Try adding new endpoints or features

**You're all set! Happy testing! 🚀**
