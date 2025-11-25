# Fix: PostgreSQL Environment Variables Overriding H2 Configuration

## Problem
Spring Boot is trying to connect to PostgreSQL instead of H2 because environment variables are overriding the `application.yml` configuration.

## Solution

You have PostgreSQL environment variables set in your shell. You need to unset them for this application.

### Quick Fix (Current Terminal Session)

Run these commands in your terminal **before starting the Spring Boot app**:

```bash
unset SPRING_DATASOURCE_URL
unset SPRING_DATASOURCE_USERNAME
unset SPRING_DATASOURCE_PASSWORD
```

Then start the app:
```bash
cd mmis-mini/backend
mvn spring-boot:run
```

### Permanent Fix (Optional)

If these environment variables are set in your shell profile (`.zshrc`, `.bashrc`, etc.), you can:

1. **Comment them out** in your shell profile:
   ```bash
   # SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/postgres
   # SPRING_DATASOURCE_USERNAME=hareshramasamy
   # SPRING_DATASOURCE_PASSWORD=postgres
   ```

2. **Or create an alias** to unset them when working on this project:
   ```bash
   alias mmis-env='unset SPRING_DATASOURCE_URL SPRING_DATASOURCE_USERNAME SPRING_DATASOURCE_PASSWORD'
   ```

3. **Or use a startup script** (see below)

### Alternative: Startup Script

Create a file `start-backend.sh` in the `backend` directory:

```bash
#!/bin/bash
unset SPRING_DATASOURCE_URL
unset SPRING_DATASOURCE_USERNAME
unset SPRING_DATASOURCE_PASSWORD
mvn spring-boot:run
```

Make it executable:
```bash
chmod +x start-backend.sh
```

Then run:
```bash
./start-backend.sh
```

### Verify Environment Variables Are Unset

Before starting, verify:
```bash
env | grep -i SPRING_DATASOURCE
```

Should return nothing (no output).

## Why This Happens

Spring Boot uses this precedence order for configuration:
1. Environment variables (highest priority)
2. application.yml / application.properties
3. Default values (lowest priority)

Since `SPRING_DATASOURCE_URL` is set as an environment variable, it overrides the H2 URL in `application.yml`.
