# Review Affiliate MVP

쿠팡 파트너스 수익형 리뷰 페이지 MVP입니다.

## Stack

- Java 21
- Spring Boot 3.x
- Gradle
- PostgreSQL
- Thymeleaf
- Spring Data JPA

## Local Run

PostgreSQL 실행:

```powershell
docker compose up -d
```

IntelliJ에서 `ReviewAffiliateApplication`을 실행하거나:

```powershell
$env:JAVA_HOME='C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.4\jbr'
.\gradlew.bat bootRun
```

기본 관리자 계정:

```text
admin / admin1234
```

운영에서는 반드시 환경변수로 변경하세요.

```text
ADMIN_USERNAME
ADMIN_PASSWORD
DB_URL
DB_USERNAME
DB_PASSWORD
SITE_URL
```

## MVP Flow

1. 카테고리 생성
2. 상품 생성
3. 쿠팡 파트너스 링크 등록
4. 리뷰 작성
5. 리뷰 발행
6. `/reviews/{slug}` 페이지 확인
7. `/sitemap.xml` 제출

## Public Pages

```http
GET /
GET /categories/{slug}
GET /reviews/{slug}
GET /sitemap.xml
GET /robots.txt
GET /out/{affiliateLinkId}?articleId={reviewArticleId}
```

## Admin APIs

모든 `/admin/**` API는 Basic Auth가 필요합니다.

### Create Category

```http
POST /admin/categories
Authorization: Basic admin admin1234
Content-Type: application/json

{
  "name": "무선 이어폰",
  "slug": "wireless-earphones",
  "description": "무선 이어폰 리뷰 모음"
}
```

### Create Product

```http
POST /admin/products
Authorization: Basic admin admin1234
Content-Type: application/json

{
  "categoryId": 1,
  "name": "예시 무선 이어폰",
  "brand": "Example",
  "imageUrl": "https://example.com/product.jpg",
  "price": 39900,
  "coupangProductId": "123456789"
}
```

### Create Affiliate Link

```http
POST /admin/products/1/affiliate-links
Authorization: Basic admin admin1234
Content-Type: application/json

{
  "provider": "COUPANG",
  "originalUrl": "https://www.coupang.com/...",
  "trackingUrl": "https://link.coupang.com/...",
  "active": true
}
```

### Create Review

`content`는 HTML을 저장합니다. MVP에서는 빠른 발행을 위해 서버에서 그대로 렌더링합니다.

```http
POST /admin/reviews
Authorization: Basic admin admin1234
Content-Type: application/json

{
  "productId": 1,
  "categoryId": 1,
  "title": "예시 무선 이어폰 리뷰",
  "slug": "example-wireless-earphones-review",
  "summary": "가성비 좋은 무선 이어폰을 찾는 분께 적합한 제품입니다.",
  "content": "<h2>장점</h2><p>가격 대비 기본기가 좋습니다.</p><h2>단점</h2><p>고급 기능은 제한적입니다.</p>",
  "metaTitle": "예시 무선 이어폰 리뷰 - 장단점 정리",
  "metaDescription": "예시 무선 이어폰의 장점, 단점, 가격, 추천 대상을 정리했습니다.",
  "targetKeyword": "예시 무선 이어폰 리뷰",
  "status": "DRAFT"
}
```

### Publish Review

```http
PATCH /admin/reviews/1/publish
Authorization: Basic admin admin1234
```
