# H2 Console Connection Setup

## Correct Connection Settings

When connecting to the H2 Console, use these exact settings:

### Connection Settings

**JDBC URL:** 
```
jdbc:h2:mem:mmisdb
```

**User Name:** 
```
sa
```

**Password:** 
```
(leave empty - blank)
```

## Step-by-Step Instructions

1. **Open H2 Console:**
   - Go to: `http://localhost:8080/h2-console`

2. **Enter Connection Details:**
   - **JDBC URL:** `jdbc:h2:mem:mmisdb`
   - **User Name:** `sa`
   - **Password:** (leave empty/blank)

3. **Click "Connect"**

## Important Notes

⚠️ **The JDBC URL format is critical:**
- ✅ Correct: `jdbc:h2:mem:mmisdb` (in-memory database)
- ❌ Wrong: `jdbc:h2:file:/Users/hareshramasamy/test` (file-based database)
- ❌ Wrong: `jdbc:h2:~/test` (default saved connection)

### Why You Might See the Error

If you see `Database "/Users/hareshramasamy/test" not found`, it means:
- The H2 console is using a **saved connection** from a previous session
- Or you entered a **file-based database path** instead of the in-memory one
- Or the console has a **default/cached connection string**

### Solution

1. **Clear any saved connections** in the H2 console
2. **Enter the JDBC URL manually**: `jdbc:h2:mem:mmisdb`
3. Make sure you're connecting to the **mem:** (in-memory) database, not a file-based one

## Verification

After connecting successfully, you should be able to run SQL queries like:

```sql
SELECT * FROM ASSETS;
SELECT * FROM WORK_ORDERS;
SELECT * FROM MAINTENANCE_PLANS;
```

## Common Mistakes

1. ❌ Using `jdbc:h2:~/test` (default saved connection)
2. ❌ Using `jdbc:h2:file:/path/to/db` (file-based database)
3. ❌ Not clearing saved connections from previous sessions

## Why In-Memory Database?

Since we're using `create-drop` in `application.yml`, the database:
- **Starts fresh** every time the Spring Boot app starts
- **Lives only in memory** (RAM) - no files on disk
- **Gets destroyed** when the app stops
- Is perfect for development/testing

The JDBC URL `jdbc:h2:mem:mmisdb` tells H2 to use an in-memory database named `mmisdb`.
