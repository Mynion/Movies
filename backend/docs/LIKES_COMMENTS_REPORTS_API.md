# API – polubienia, komentarze i zgłoszenia recenzji

Base URL: `http://localhost:8080/api`

## 1. Polubienia recenzji

### Polubienie recenzji

`PUT /reviews/{id}/like`

Wymaga zalogowania. Bez request body.

### Cofnięcie polubienia

`DELETE /reviews/{id}/like`

Wymaga zalogowania. Bez request body.

### Pobranie informacji o polubieniach

`GET /reviews/{id}/likes`

Nie wymaga zalogowania.

**Response (200 OK) dla wszystkich trzech endpointów:**

```json
{
    "likesCount": 5,
    "likedByCurrentUser": true
}
```

- `likesCount` – liczba polubień recenzji.
- `likedByCurrentUser` – czy aktualnie zalogowany użytkownik polubił recenzję (dla gościa zawsze `false`).

Wielokrotne polubienie lub cofnięcie polubienia nie powoduje błędu. Polubienia działają wyłącznie dla publicznych recenzji.

## 2. Komentarze

### Pobranie komentarzy recenzji

`GET /reviews/{id}/comments`

Nie wymaga zalogowania. Komentarze zwracane są od najstarszego do najnowszego.

**Response (200 OK):**

```json
[
    {
        "id": 1,
        "reviewId": 5,
        "userId": 2,
        "username": "testuser",
        "content": "Bardzo dobra recenzja!",
        "createdAt": "2026-12-02T12:30:00Z"
    }
]
```

### Dodanie komentarza

`POST /reviews/{id}/comments`

Wymaga zalogowania.

**Request body:**

```json
{
    "content": "Bardzo dobra recenzja!"
}
```

**Response:** `201 Created` – obiekt utworzonego komentarza.

### Edycja komentarza

`PUT /comments/{id}`

Wymaga zalogowania. Tylko autor komentarza.

**Request body:**

```json
{
    "content": "Zmieniona treść komentarza."
}
```

**Response:** `200 OK` – obiekt zaktualizowanego komentarza.

### Usunięcie komentarza

`DELETE /comments/{id}`

Wymaga zalogowania. Tylko autor komentarza. Bez request body.

**Response:** `204 No Content`.

**Dodatkowe informacje:**

- Maksymalna długość komentarza: 2000 znaków.
- Treść nie może być pusta.
- Jeden użytkownik może dodać wiele komentarzy do jednej recenzji.
- Komentarze dostępne są wyłącznie dla publicznych recenzji.
- W endpointach edycji i usuwania `{id}` oznacza ID komentarza, a nie recenzji.

## 3. Zgłaszanie recenzji

`POST /reviews/{id}/report`

Wymaga zalogowania.

**Request body:**

```json
{
    "content": "Recenzja zawiera obraźliwe treści."
}
```

**Response (201 Created):**

```json
{
    "id": 1,
    "reviewId": 5,
    "userId": 2,
    "username": "testuser",
    "content": "Recenzja zawiera obraźliwe treści.",
    "status": "PENDING",
    "createdAt": "2026-12-02T12:30:00Z"
}
```

**Zasady:**

- Maksymalna długość powodu zgłoszenia: 1000 znaków.
- Podanie powodu jest obowiązkowe.
- Nie można zgłosić własnej recenzji.
- Jedną recenzję można zgłosić tylko raz z danego konta.
- Zgłaszać można wyłącznie publiczne recenzje.

**Statusy zgłoszeń:**

- `PENDING` – oczekujące.
- `ACCEPTED` – zaakceptowane.
- `REJECTED` – odrzucone.

Nowe zgłoszenie zawsze otrzymuje status `PENDING`. Obsługa zgłoszeń przez administratora zostanie dodana później.

## 4. Zmiany w istniejącym ReviewResponseDto

Do odpowiedzi zwracanych przez endpointy recenzji zostały dodane trzy pola:

```json
{
    "likesCount": 5,
    "likedByCurrentUser": true,
    "commentsCount": 3
}
```

Dzięki temu nie trzeba wykonywać dodatkowych zapytań w celu wyświetlenia liczby polubień i komentarzy przy każdej recenzji.

Dla prywatnych recenzji pola te przyjmują odpowiednio `0`, `false`, `0`.

## 5. Obsługa błędów

| Status HTTP | Znaczenie |
|---|---|
| 400 | Nieprawidłowe dane, np. pusta lub zbyt długa treść |
| 401 | Użytkownik niezalogowany |
| 403 | Próba edycji/usunięcia cudzego komentarza lub zgłoszenia własnej recenzji |
| 404 | Nieistniejąca recenzja, nieistniejący komentarz lub niedostępna prywatna recenzja |
| 409 | Recenzja została już zgłoszona przez użytkownika |

Przykładowa odpowiedź błędu aplikacyjnego:

```json
{
    "status": 409,
    "message": "Ta recenzja została już przez Ciebie zgłoszona."
}
```

## 6. Autoryzacja

Tak jak w dotychczasowych endpointach, uwierzytelnianie odbywa się za pomocą ciasteczka sesyjnego.

W zapytaniach `fetch` należy stosować `credentials: "include"`, a w Axios `withCredentials: true`. Dotyczy to również pobierania publicznych recenzji, aby backend mógł poprawnie ustalić wartość `likedByCurrentUser`.