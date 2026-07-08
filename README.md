# Review Affiliate

Spring Boot application for running a Coupang Partners review workflow with Tistory export support.

The app has two roles:

- Public review site: category pages, review pages, affiliate redirect tracking, sitemap, robots.txt.
- Admin tool: products, categories, affiliate links, AI review drafts, Tistory HTML export, and CTR stats.

## Tech Stack

- Java 21+
- Spring Boot 3.3.x
- Gradle
- PostgreSQL
- Spring Data JPA
- Flyway
- Thymeleaf
- Spring Security Basic Auth
- Gemini or OpenAI for AI draft generation

## Local Run

Start PostgreSQL:

```powershell
docker compose up -d
```

Run the app:

```powershell
$env:JAVA_HOME='C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.4\jbr'
.\gradlew.bat bootRun
```

Open:

```text
Public site: http://localhost:8080/
Admin UI:    http://localhost:8080/admin/ui
```

Default local admin account:

```text
admin / admin1234
```

Do not use the default credentials in production.

## Environment Variables

Common variables:

```text
ADMIN_USERNAME
ADMIN_PASSWORD
DB_URL
DB_USERNAME
DB_PASSWORD
SITE_URL
GEMINI_API_KEY
OPENAI_API_KEY
AI_PROVIDER
TISTORY_BLOG_URL
TISTORY_WRITE_URL
```

Gemini is the default AI provider. To register a Gemini key on Windows:

```powershell
[Environment]::SetEnvironmentVariable("GEMINI_API_KEY", "your_api_key", "User")
```

## Workflow

1. Create categories.
2. Register products.
3. Add Coupang Partners tracking links.
4. Generate an AI draft or write a review manually.
5. Check publishing readiness.
6. Copy the generated Tistory HTML.
7. Publish the post in Tistory.
8. Save the published Tistory URL.
9. Track views, clicks, and CTR.

## Public Pages

```http
GET /
GET /categories/{slug}
GET /reviews/{slug}
GET /sitemap.xml
GET /robots.txt
GET /out/{affiliateLinkId}?articleId={reviewArticleId}
```

## Admin UI

All `/admin/**` routes require Basic Auth.

```http
GET /admin/ui
GET /admin/ui/categories
GET /admin/ui/products
GET /admin/ui/reviews
GET /admin/ui/stats
GET /admin/ui/ai/review-draft
```

## Tistory Export

The current Tistory integration is copy-based, not an automatic publishing API integration.

The export page checks:

- Coupang Partners disclosure text
- Active affiliate link
- Noindex setting for the local public review page
- Tistory tags
- Hero image URL
- Title length
- Meta description length

After publishing in Tistory, save the published URL in the admin page so it can be tracked with review stats.

## AI Draft Types

Supported content types:

- Recommendation
- Comparison
- Hands-on review
- Checklist
- Promotion

## Database

Schema changes are managed by Flyway.

- Migration path: `src/main/resources/db/migration`
- Hibernate runs with `ddl-auto=validate`
- Existing local databases are supported through Flyway baseline-on-migrate

For every future schema change, add a new migration file:

```text
V2__your_change_name.sql
V3__another_change.sql
```

## Production

Production deployment uses:

- `Dockerfile`
- `compose.prod.yml`
- `src/main/resources/application-prod.yml`

See [docs/deployment.md](docs/deployment.md).

Production safety rules:

- The `prod` profile rejects the default admin credentials.
- The `prod` profile rejects a localhost `SITE_URL`.
- PostgreSQL data must be backed up regularly.

## Build

```powershell
$env:JAVA_HOME='C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.4\jbr'
.\gradlew.bat build
```
