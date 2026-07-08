# Deployment

This document describes a simple production deployment using Docker Compose.

## Required Environment Variables

Set these values before starting the production stack:

```bash
export DB_PASSWORD='change-me'
export ADMIN_USERNAME='admin-owner'
export ADMIN_PASSWORD='strong-password'
export SITE_URL='https://your-domain.com'
export GEMINI_API_KEY='optional-gemini-key'
export TISTORY_BLOG_URL='https://your-blog.tistory.com'
export TISTORY_WRITE_URL='https://your-blog.tistory.com/manage/newpost/'
```

The `prod` profile will fail startup if:

- `ADMIN_USERNAME=admin`
- `ADMIN_PASSWORD=admin1234`
- `SITE_URL` contains `localhost`

## Start

```bash
docker compose -f compose.prod.yml up -d --build
```

## Stop

```bash
docker compose -f compose.prod.yml down
```

## Logs

```bash
docker compose -f compose.prod.yml logs -f app
```

## HTTPS

Run the app behind a reverse proxy such as Caddy, Nginx, Cloudflare Tunnel, or a platform-managed HTTPS endpoint.

Make sure `SITE_URL` uses the public HTTPS URL.

## Backup

Create a PostgreSQL dump:

```bash
docker exec review-affiliate-postgres-prod pg_dump -U "$DB_USERNAME" review_affiliate > backup.sql
```

If `DB_USERNAME` is not set, the compose file defaults to `postgres`:

```bash
docker exec review-affiliate-postgres-prod pg_dump -U postgres review_affiliate > backup.sql
```

Restore:

```bash
cat backup.sql | docker exec -i review-affiliate-postgres-prod psql -U postgres review_affiliate
```

## Schema Changes

Do not modify the production schema manually.

Add a new Flyway migration under:

```text
src/main/resources/db/migration
```

Example:

```text
V2__add_example_column.sql
```

Then rebuild and redeploy.
