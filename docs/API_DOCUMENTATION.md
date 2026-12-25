# AgroMitra REST API Documentation

Base URL (local development): `http://localhost:8082`

All endpoints accept and return `application/json`.

---

## Security, Session & CSRF

### Authentication Model
- **Session-based authentication** backed by Spring Security (`AGROMITRA_SESSION` cookie).
- Session cookies are configured with `HttpOnly`, `SameSite=Lax` (dev) / `SameSite=Strict` (prod), and `Secure=true` in production (`application-prod.properties`).
- **Session fixation protection:** `SessionAuthenticationStrategy` (`ChangeSessionIdAuthenticationStrategy` + `CsrfAuthenticationStrategy`) rotates both the HTTP session ID and CSRF token upon login and password change.
- **Password hashing:** All stored admin passwords use **BCrypt** (`BCryptPasswordEncoder`).

### CSRF Protection
All state-changing requests (`POST`, `PUT`, `DELETE`, including `/api/auth/login`, `/api/auth/logout`, and `/api/auth/change-password`) enforce **double-submit cookie CSRF protection**:

1. Request `GET /api/auth/csrf` (or load any HTML page) to receive the `XSRF-TOKEN` cookie.
2. Read the `XSRF-TOKEN` cookie value and send it in the `X-XSRF-TOKEN` HTTP request header.
3. Missing or mismatched tokens are rejected with `403 Forbidden`.

### Error Response Format
All error responses share a consistent JSON structure:

```json
{
  "timestamp": "2026-12-25T10:00:00Z",
  "status": 400,
  "error": "Validation Failed",
  "message": "Please review the highlighted fields and try again.",
  "fieldErrors": {
    "name": "Fertilizer name is required"
  }
}
```

Common HTTP status codes: `200 OK`, `201 Created`, `204 No Content`, `400 Bad Request`, `401 Unauthorized`, `403 Forbidden`, `404 Not Found`, `409 Conflict`.

---

## 1. Authentication Endpoints (`/api/auth`)

| Method | Endpoint | Auth | CSRF | Description |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/auth/csrf` | Public | No | Emits `XSRF-TOKEN` cookie and returns header/cookie names. |
| `POST` | `/api/auth/login` | Public | Yes | Authenticates admin credentials, rotates session ID & CSRF token, creates session. |
| `POST` | `/api/auth/logout` | Public | Yes | Invalidates active session and clears security context. |
| `GET` | `/api/auth/me` | Authenticated | No | Returns current signed-in admin profile (`401` if unauthenticated). |
| `POST` | `/api/auth/change-password` | `ROLE_ADMIN` | Yes | Verifies current password, validates & BCrypt-hashes new password, rotates session. |

### `GET /api/auth/csrf`
Response `200 OK`:
```json
{
  "headerName": "X-XSRF-TOKEN",
  "cookieName": "XSRF-TOKEN"
}
```

### `POST /api/auth/login`
Request body:
```json
{
  "username": "your_admin_username",
  "password": "your_admin_password"
}
```
Response `200 OK`:
```json
{
  "id": 1,
  "username": "your_admin_username",
  "fullName": "AgroMitra Administrator",
  "role": "ADMIN"
}
```

### `POST /api/auth/change-password`
Request body (`newPassword` must be 10–120 characters, differ from `currentPassword` and `username`, and match `confirmPassword`):
```json
{
  "currentPassword": "old_strong_password",
  "newPassword": "new_strong_password",
  "confirmPassword": "new_strong_password"
}
```
Response `200 OK`:
```json
{
  "message": "Password updated successfully."
}
```

---

## 2. Dashboard & Unified Search Endpoints

| Method | Endpoint | Query Params | Auth | Description |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/dashboard/stats` | — | Public | Returns live record counts and featured entries across all 4 modules. |
| `GET` | `/api/search` | `q`, `type` (`all`, `fertilizer`, `pest`, `technique`, `crop`) | Public | Case-insensitive keyword search across selected module(s). |

### `GET /api/search?q=neem&type=all`
Response `200 OK`:
```json
{
  "query": "neem",
  "type": "all",
  "totalCount": 8,
  "fertilizers": [],
  "pestControls": [],
  "techniques": [],
  "crops": []
}
```

---

## 3. Organic Fertilizers (`/api/fertilizers`)

| Method | Endpoint | Query Params | Auth | CSRF | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/fertilizers` | `q`, `category` | Public | No | List/filter organic fertilizers (`Compost`, `Liquid`, `Biofertilizer`, `Green Manure`, `Mineral`). |
| `GET` | `/api/fertilizers/{id}` | — | Public | No | Retrieve single fertilizer guide (`404` if missing). |
| `POST` | `/api/fertilizers` | — | `ROLE_ADMIN` | Yes | Create new fertilizer (`201 Created`, `409` if duplicate name). |
| `PUT` | `/api/fertilizers/{id}` | — | `ROLE_ADMIN` | Yes | Update existing fertilizer (`200 OK`). |
| `DELETE` | `/api/fertilizers/{id}` | — | `ROLE_ADMIN` | Yes | Delete fertilizer and safely unlink references in `crop_guidance` (`204 No Content`). |

Request body (`POST` / `PUT`):
```json
{
  "name": "Vermicompost",
  "category": "Compost",
  "description": "Nutrient-rich organic manure produced by earthworms.",
  "ingredients": "Decomposed cow dung, dry leaves, red wigglers.",
  "preparationMethod": "Layer waste in a shaded pit and keep moist for 45-60 days.",
  "applicationRate": "2-3 tonnes per acre",
  "benefits": "Improves soil structure and microbial activity.",
  "bestForCrops": "Vegetables, Tomato, Rice",
  "imageUrl": "/assets/images/fertilizer.svg"
}
```

---

## 4. Natural Pest Controls (`/api/pest-controls`)

| Method | Endpoint | Query Params | Auth | CSRF | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/pest-controls` | `q`, `category` | Public | No | List/filter pest controls (`Botanical`, `Biological`, `Cultural`, `Physical Trap`). |
| `GET` | `/api/pest-controls/{id}` | — | Public | No | Retrieve single pest control guide. |
| `POST` | `/api/pest-controls` | — | `ROLE_ADMIN` | Yes | Create pest control guide (`201 Created`, `409` if duplicate name). |
| `PUT` | `/api/pest-controls/{id}` | — | `ROLE_ADMIN` | Yes | Update pest control guide (`200 OK`). |
| `DELETE` | `/api/pest-controls/{id}` | — | `ROLE_ADMIN` | Yes | Delete pest control guide and safely unlink references in `crop_guidance` (`204 No Content`). |

Request body (`POST` / `PUT`):
```json
{
  "name": "Neem Oil Spray",
  "pestTarget": "Aphids, whiteflies, thrips",
  "category": "Botanical",
  "description": "Broad-spectrum botanical anti-feedant spray.",
  "ingredients": "Cold-pressed neem oil, mild liquid soap, water.",
  "preparationMethod": "Emulsify oil with soap in lukewarm water, then dilute.",
  "applicationMethod": "Spray leaf undersides early morning or late evening.",
  "precautions": "Avoid midday sun and open blossoms during bee activity.",
  "effectivenessNotes": "Controls soft-bodied sucking pests within 48-72 hours.",
  "imageUrl": "/assets/images/pest-control.svg"
}
```

---

## 5. Sustainable Techniques (`/api/techniques`)

| Method | Endpoint | Query Params | Auth | CSRF | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/techniques` | `q`, `category` | Public | No | List/filter techniques (`Soil Health`, `Water Management`, `Cropping System`, `Biodiversity`, `Waste Recycling`). |
| `GET` | `/api/techniques/{id}` | — | Public | No | Retrieve single technique guide. |
| `POST` | `/api/techniques` | — | `ROLE_ADMIN` | Yes | Create technique (`201 Created`, `409` if duplicate title). |
| `PUT` | `/api/techniques/{id}` | — | `ROLE_ADMIN` | Yes | Update technique (`200 OK`). |
| `DELETE` | `/api/techniques/{id}` | — | `ROLE_ADMIN` | Yes | Delete technique (`204 No Content`). |

Request body (`POST` / `PUT`):
```json
{
  "title": "Drip Irrigation",
  "category": "Water Management",
  "summary": "Precision irrigation delivering water directly to crop roots.",
  "detailedSteps": "1. Map rows. 2. Install filter and main line. 3. Lay drip laterals.",
  "benefits": "Saves 40-60% water and reduces weeds.",
  "resourceRequirements": "Tank/pump, screen filter, PVC pipes, drip laterals.",
  "seasonApplicability": "Year-Round",
  "imageUrl": "/assets/images/technique.svg"
}
```

---

## 6. Crop Guidance (`/api/crops`)

| Method | Endpoint | Query Params | Auth | CSRF | Description |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/crops` | `q`, `cropType`, `season` | Public | No | List/filter crop guides (`Kharif`, `Rabi`, `Zaid`, `Year-Round`). |
| `GET` | `/api/crops/{id}` | — | Public | No | Retrieve single crop guide including linked fertilizer/pest control names. |
| `POST` | `/api/crops` | — | `ROLE_ADMIN` | Yes | Create crop guide (`201 Created`, `409` if duplicate crop name). |
| `PUT` | `/api/crops/{id}` | — | `ROLE_ADMIN` | Yes | Update crop guide (`200 OK`). |
| `DELETE` | `/api/crops/{id}` | — | `ROLE_ADMIN` | Yes | Delete crop guide (`204 No Content`). |

Request body (`POST` / `PUT`):
```json
{
  "cropName": "Tomato",
  "cropType": "Vegetable",
  "season": "Year-Round",
  "soilType": "Well-drained sandy loam (pH 6.0-6.8)",
  "waterRequirement": "Moderate drip irrigation",
  "spacing": "60 x 45 cm",
  "durationDays": 95,
  "organicNutrientPlan": "Apply vermicompost and neem cake; fertigate with Jeevamrut.",
  "pestManagementTips": "Use marigold border crops and yellow sticky traps.",
  "harvestNotes": "Pick at breaker stage for market or deep red for fresh use.",
  "recommendedFertilizerId": 2,
  "recommendedPestControlId": 5,
  "imageUrl": "/assets/images/crop.svg"
}
```
