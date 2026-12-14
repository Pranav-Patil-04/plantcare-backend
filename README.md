# PlantCare (Java / Spring Boot)

The whole PlantCare website in Java: the original pages (same HTML, CSS and `scan.js`, now Thymeleaf templates)
plus a JSON API. Same MongoDB collections (`users`, `products`, `orders`), so old data and bcrypt passwords keep working.

**Stack:** Java 17+, Spring Boot 3.5, Thymeleaf, Spring Security (login, CSRF), Spring Data MongoDB.

## Website pages (same URLs as the old Express app)

Run it and open **http://localhost:8080**

| Page | URL |
|---|---|
| Home / About / Scan | `/`, `/about`, `/scan` |
| Shop + search | `/shop`, `/shop?q=urea` |
| Cart | `/cart` (add: `POST /cart/add/{id}`, update: `POST /cart/update/{id}`) |
| Login / Signup / Logout | `/login`, `/signup`, `POST /logout` |
| Checkout (login needed) | `/checkout`, `POST /order`, `/order-success/{id}` |
| My orders (login needed) | `/my-orders` |

Templates are in `src/main/resources/templates`, CSS/JS/images in `src/main/resources/static`.
(Restart the app after editing a template.) The old `/results` page was hard-coded demo data and is not included;
the scan page already shows the result inline.

## Run

```bash
# 1. MongoDB (local or Atlas) -> set MONGO_URL
export MONGO_URL=mongodb://localhost:27017/plantcare
mvn spring-boot:run          # 15 fertilizers are seeded automatically if products is empty
```
Or `docker compose up --build` (starts MongoDB + the API). Health check: `GET /actuator/health`.

Settings are in `.env.example`. `SESSION_SECRET` from the old app is not needed (sessions are server side).

## JSON API (optional, for a separate frontend or mobile app)

| Old route | New endpoint | Auth |
|---|---|---|
| GET `/shop?q=` | GET `/api/products?q=` , GET `/api/products/{id}` | public |
| POST `/signup` | POST `/api/auth/signup` `{name,email,password}` | public |
| POST `/login` | POST `/api/auth/login` `{email,password}` | public |
| GET `/logout` | POST `/api/auth/logout` | session |
| (new) | GET `/api/auth/me` | login |
| GET `/cart` | GET `/api/cart` | public (guest cart) |
| POST `/cart/add/:id` | POST `/api/cart/items` `{productId, qty?}` | public |
| POST `/cart/update/:id` | PATCH `/api/cart/items/{productId}` `{action: inc\|dec\|remove}` | public |
| (new) | DELETE `/api/cart/items/{productId}`, DELETE `/api/cart` | public |
| POST `/order` | POST `/api/orders` (checkout form fields) | login |
| GET `/my-orders` | GET `/api/orders` | login |
| GET `/order-success/:id` | GET `/api/orders/{id}` | login (own orders only) |
| `/api/scan` (missing in old app) | POST `/api/scan` multipart field `photo` | public, rate limited |
| (new) | GET `/api/csrf` | public |

Errors are JSON: `{"timestamp":..., "status":400, "message":"Validation failed", "errors":{"phone":"..."}}`.

### Notes for using the API from another frontend
* Send requests with cookies (`fetch(..., {credentials: "include"})`).
* CSRF is on: call `GET /api/csrf` once, then send the returned token in the `X-XSRF-TOKEN` header on every POST/PATCH/DELETE (including login and logout).
* Guest cart survives login (same session).

### Quick test with curl
```bash
J=/tmp/pc.jar; H=http://localhost:8080
T=$(curl -s -c $J $H/api/csrf | sed -E 's/.*"token":"([^"]+)".*/\1/')
curl -s -b $J -c $J -H "X-XSRF-TOKEN: $T" -H 'Content-Type: application/json' \
  -d '{"name":"Test","email":"test@example.com","password":"password123"}' $H/api/auth/signup
curl -s -b $J -c $J -H "X-XSRF-TOKEN: $T" -H 'Content-Type: application/json' \
  -d '{"email":"test@example.com","password":"password123"}' $H/api/auth/login
curl -s $H/api/products?q=urea
curl -s -b $J -c $J -H "X-XSRF-TOKEN: $T" -H 'Content-Type: application/json' \
  -d '{"productId":"<id from products>","qty":2}' $H/api/cart/items
curl -s -b $J -c $J -H "X-XSRF-TOKEN: $T" -F photo=@leaf.jpg $H/api/scan
```
(For quick Postman tests you can run with `CSRF_ENABLED=false`.)

## Plant scan
`POST /api/scan` returns `{plant, scientificName, health, fertilizer, product, demo}` (`plant`, `health`, `fertilizer` are what `scan.js` already reads).
* No `ANTHROPIC_API_KEY`: returns the same demo tomato result with `"demo": true`.
* With a key: the photo goes to the Anthropic Messages API (vision). The model must choose a fertilizer from your product list; the server matches it to a real product (`product`), so "Add to cart" can use its id.
* Limits: JPG/PNG/WEBP/GIF, max 5 MB, 20 scans per IP per hour (`SCAN_MAX_PER_HOUR`).

## What changed vs. the Node app
* Prices at checkout are re-read from the database (the old app trusted the price stored in the session).
* Login errors no longer reveal whether the email exists; passwords must be 8+ characters.
* Orders can only be read by their owner. Phone / PIN / state / payment method are validated on the server.
* Old bugs not carried over: `POST /login` and `/signup` were registered *inside* the GET handlers, `/cart/update/:id` had no handler, and `/results` was hard-coded.
* Seeding only inserts when `products` is empty (old `seed.js` deleted all products first).

## Production checklist
Serve over HTTPS and set `COOKIE_SECURE=true`; set `CORS_ORIGINS` to your real site; set `FORWARD_HEADERS=native` only behind a trusted proxy (keeps rate limiting per real client IP); for several app instances add Spring Session (MongoDB/Redis) so carts and logins are shared.

## Not included yet
Payment gateway (checkout is COD / demo like before), admin endpoints for products, order status updates, email notifications.
