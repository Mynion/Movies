# API panelu administratora

## Informacje ogólne

Base URL: `http://localhost:8080/api`. Dane JSON, uwierzytelnianie sesją HTTP (`JSESSIONID`). Wszystkie endpointy `/admin/**` wymagają roli `ADMIN`. Frontend musi przekazywać cookies: Fetch `credentials: "include"`, Axios `withCredentials: true`.

## Endpointy

| Metoda | Ścieżka | Funkcja |
|---|---|---|
| GET | `/auth/me` | Aktualny użytkownik i rola |
| GET | `/admin/reports` | Lista zgłoszeń |
| GET | `/admin/reports/{id}` | Szczegóły zgłoszenia |
| PATCH | `/admin/reports/{id}/status` | Rozpatrzenie zgłoszenia |
| GET | `/admin/reviews` | Lista publicznych recenzji |
| DELETE | `/admin/reviews/{id}` | Usunięcie recenzji |
| GET | `/reviews/{id}/comments` | Komentarze recenzji |
| DELETE | `/admin/comments/{id}` | Usunięcie komentarza |
| GET | `/admin/users` | Lista użytkowników |
| GET | `/admin/users/{id}` | Szczegóły użytkownika |
| POST | `/admin/users/{id}/ban` | Nałożenie blokady |
| DELETE | `/admin/users/{id}/ban` | Zdjęcie blokady |
| GET | `/admin/users/{id}/bans` | Historia blokad |

## 1. Rola użytkownika

### GET `/auth/me`

200 OK:
```json
{"username":"admin","role":"ADMIN"}
```
Role: `USER`, `ADMIN`. Brak zalogowania: 401. Na podstawie roli można wyświetlić przycisk panelu administratora.

## 2. Zgłoszenia

### GET `/admin/reports`

Lista od najnowszych. Opcjonalny parametr `status`: `PENDING`, `ACCEPTED`, `REJECTED`, np. `/admin/reports?status=PENDING`.

200 OK:
```json
[
  {
    "id": 1,
    "userId": 5,
    "username": "user1",
    "content": "Obraźliwa treść.",
    "status": "PENDING",
    "createdAt": "2026-12-01T12:00:00Z",
    "reviewId": 12,
    "reviewTitle": "Moja opinia",
    "reviewContent": "Treść recenzji.",
    "reviewAuthorId": 7,
    "reviewAuthorUsername": "user2",
    "mediaItemId": 15,
    "mediaTitle": "Interstellar"
  }
]
```
`userId` i `username` dotyczą zgłaszającego, `reviewAuthorId` i `reviewAuthorUsername` autora recenzji.

### GET `/admin/reports/{id}`

200: pojedynczy obiekt o strukturze elementu powyższej listy. 404: brak zgłoszenia.

### PATCH `/admin/reports/{id}/status`

Body:
```json
{"status":"ACCEPTED"}
```
Alternatywnie `REJECTED`. 200: zaktualizowany obiekt zgłoszenia. 400: nieprawidłowy status lub `PENDING`; 404: brak zgłoszenia; 409: zgłoszenie już rozpatrzone.

Rozpatrywać można tylko zgłoszenia `PENDING`. Akceptacja nie usuwa automatycznie recenzji ani nie blokuje autora. Usunięcie recenzji usuwa również jej zgłoszenia.

## 3. Recenzje

### GET `/admin/reviews`

Lista publicznych recenzji od najnowszych. Opcjonalny `query` wyszukuje po treści bez rozróżniania wielkości liter, np. `/admin/reviews?query=film`.

200 OK:
```json
[
  {
    "id": 12,
    "userId": 7,
    "username": "user2",
    "mediaItemId": 15,
    "tmdbId": 157336,
    "mediaType": "MOVIE",
    "seasonNumber": null,
    "episodeNumber": null,
    "title": "Moja opinia",
    "content": "Bardzo dobry film.",
    "visibility": "PUBLIC",
    "createdAt": "2026-12-01T12:00:00Z",
    "likesCount": 5,
    "likedByCurrentUser": false,
    "commentsCount": 2
  }
]
```
`mediaType`: `MOVIE`, `TV_SERIES`, `SEASON`, `EPISODE`.

### DELETE `/admin/reviews/{id}`

Bez body. 204: usunięto; 404: recenzja nie istnieje lub jest prywatna. Usuwa również komentarze, polubienia i zgłoszenia, ale nie ocenę filmu.

## 4. Komentarze

### GET `/reviews/{id}/comments`

Istniejący endpoint publiczny. `id` oznacza ID recenzji.

200 OK:
```json
[
  {
    "id": 3,
    "reviewId": 12,
    "userId": 5,
    "username": "user1",
    "content": "Zgadzam się z recenzją.",
    "createdAt": "2026-12-01T14:00:00Z"
  }
]
```

### DELETE `/admin/comments/{id}`

`id` oznacza ID komentarza. Bez body. 204: usunięto; 404: komentarz nie istnieje lub należy do prywatnej recenzji.

## 5. Użytkownicy

### GET `/admin/users`

Lista od najnowszych kont. Opcjonalne parametry:
- `query` – wyszukiwanie po nazwie bez rozróżniania wielkości liter.
- `role` – `USER` lub `ADMIN`.

Można łączyć, np. `/admin/users?query=test&role=USER`.

200 OK:
```json
[
  {
    "id": 7,
    "username": "testuser",
    "email": "test@example.com",
    "role": "USER",
    "createdAt": "2026-11-20T10:00:00Z",
    "banned": false
  }
]
```
`banned` oznacza aktualnie aktywną blokadę.

### GET `/admin/users/{id}`

200: pojedynczy obiekt o strukturze elementu powyższej listy. 404: brak użytkownika.

## 6. Blokady użytkowników

### POST `/admin/users/{id}/ban`

`reason` – wymagany, niepusty, maks. 1000 znaków. `expiresAt` – opcjonalna przyszła data ISO 8601 lub null dla blokady permanentnej.

Blokada permanentna:
```json
{"reason":"Naruszenie regulaminu.","expiresAt":null}
```
Blokada czasowa:
```json
{"reason":"Obraźliwe komentarze.","expiresAt":"2027-01-01T12:00:00Z"}
```
Przykład generowania daty dla 7 dni:
```javascript
const expiresAt = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000).toISOString();
```
201 Created:
```json
{
  "id": 1,
  "userId": 7,
  "adminId": 8,
  "adminUsername": "admin",
  "reason": "Obraźliwe komentarze.",
  "createdAt": "2026-12-04T12:00:00Z",
  "expiresAt": "2027-01-01T12:00:00Z",
  "revokedAt": null,
  "revokedById": null,
  "active": true
}
```
Błędy: 400 – nieprawidłowy powód lub data; 403 – próba blokowania administratora; 404 – brak użytkownika; 409 – istnieje aktywna blokada.

### DELETE `/admin/users/{id}/ban`

Zdejmuje aktywną blokadę. Bez body. 204: sukces; 404: brak użytkownika; 409: brak aktywnej blokady. Historia pozostaje w bazie.

### GET `/admin/users/{id}/bans`

200: tablica obiektów o strukturze odpowiedzi POST, od najnowszych. Pusta tablica `[]`, jeśli brak historii. 404: brak użytkownika.

| Warunek | Status |
|---|---|
| `active == true`, `expiresAt == null` | Aktywna permanentna |
| `active == true`, `expiresAt != null` | Aktywna czasowa |
| `active == false`, `revokedAt != null` | Zdjęta ręcznie |
| `active == false`, `revokedAt == null` | Wygasła |

Blokady czasowe wygasają automatycznie. Nie można blokować administratorów ani nakładać drugiej aktywnej blokady. Blokada nie usuwa danych użytkownika.

## 7. Obsługa blokady na frontendzie

Próba logowania zablokowanego użytkownika (`POST /auth/login`) zwraca 403:
```json
{"status":403,"message":"Twoje konto zostało zablokowane."}
```
Jeśli użytkownik ma już sesję, kolejne żądanie przechodzące przez filtr podczas aktywnej blokady zwróci ten sam błąd i unieważni sesję. Następne chronione żądania zwrócą 401. Frontend powinien wyczyścić stan zalogowanego użytkownika i wyświetlić komunikat. Nie należy wylogowywać przy każdym 403, ponieważ może oznaczać zwykły brak uprawnień.

## 8. Błędy

Standardowy format:
```json
{"status":404,"message":"Użytkownik nie istnieje."}
```
| Kod | Znaczenie |
|---|---|
| 200 | Sukces |
| 201 | Utworzono zasób |
| 204 | Sukces, brak body (nie wywoływać `response.json()`) |
| 400 | Nieprawidłowe dane |
| 401 | Wymagane zalogowanie |
| 403 | Brak uprawnień lub blokada |
| 404 | Brak lub niedostępność zasobu |
| 409 | Konflikt ze stanem zasobu |

## 9. Proponowany układ panelu

- **Zgłoszenia:** lista, filtry, szczegóły, akceptowanie i odrzucanie.
- **Recenzje:** lista, wyszukiwanie, usuwanie, podgląd i usuwanie komentarzy.
- **Użytkownicy:** lista, wyszukiwanie, filtrowanie ról, blokowanie, odblokowywanie, historia.

## 10. Ograniczenia

Brak paginacji, zmiany ról, usuwania kont i zarządzania katalogiem filmów. Moderacja recenzji i komentarzy dotyczy treści publicznych. Usunięcie recenzji usuwa jej zgłoszenia. Sesja niewykorzystana podczas aktywnej blokady może pozostać ważna po jej wygaśnięciu lub zdjęciu. Wszystkie przykładowe identyfikatory, daty i dane są poglądowe.
