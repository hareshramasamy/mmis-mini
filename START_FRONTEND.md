# How to Start the Frontend (React UI)

## Prerequisites
- Backend must be running on `http://localhost:8080`
- Node.js 18+ and npm installed

## Quick Start (3 Steps)

### Step 1: Navigate to Frontend Directory
```bash
cd mmis-mini/frontend
```

### Step 2: Install Dependencies (First Time Only)
```bash
npm install
```

**Note:** This only needs to be run once. It downloads all required packages.

### Step 3: Start Development Server
```bash
npm run dev
```

## What to Expect

After running `npm run dev`, you should see:
```
  VITE v5.0.8  ready in XXX ms

  ➜  Local:   http://localhost:5173/
  ➜  Network: use --host to expose
```

## Open in Browser

Navigate to: **http://localhost:5173**

## Full Terminal Commands

Open a **NEW terminal window** and run:

```bash
cd /Users/hareshramasamy/Workspace/Projects/MMIS-app/mmis-mini/frontend
npm install
npm run dev
```

## Troubleshooting

### If `npm install` fails:
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
```

### If port 5173 is already in use:
- Vite will automatically try the next available port (5174, 5175, etc.)
- Check the terminal output for the actual URL

### If you see CORS errors:
- Make sure backend is running on `http://localhost:8080`
- Check browser console (F12) for specific errors

### If no data shows:
- Verify backend is running and accessible: `curl http://localhost:8080/api/assets`
- Check browser developer console (F12 → Console tab)
- Check Network tab to see if API calls are failing

## Stopping the Frontend

Press `Ctrl+C` in the terminal where `npm run dev` is running.

## What You'll See

Once the UI loads, you'll see:
- **Dashboard** - Overview metrics (Total Assets, Open Work Orders, Overdue Maintenance)
- **Assets** - Table with all assets, create/edit/delete buttons, CSV upload
- **Work Orders** - Table with work orders, filtering options
- **Maintenance** - Table with maintenance plans, overdue highlighting

## Both Servers Running

You should now have:
- ✅ **Backend**: Running on `http://localhost:8080` (Spring Boot)
- ✅ **Frontend**: Running on `http://localhost:5173` (React/Vite)

Open `http://localhost:5173` in your browser to use the application!
