# GameVault

Backend за библиотека/launcher на игри. Spring Boot 4.1, Java 21, MySQL, вход с Google и собствен JWT.

## Модел на данните (5 таблици)

| Таблица | Описание | Връзки |
|---|---|---|
| `users` | акаунт (email, display_name, google_id, role) | 1:1 `user_profiles`, 1:N `library_entries` |
| `user_profiles` | bio, avatar, държава, рождена дата | 1:1 с `users` (уникален FK `user_id`) |
| `developers` | студио (име, държава, сайт, година) | 1:N `games` |
| `games` | заглавие, жанр, цена, дата на издаване | N:1 `developers`, 1:N `library_entries` |
| `library_entries` | игра, притежавана от потребител + playtime, last played, favorite | N:1 `users`, N:1 `games`, уникално (user_id, game_id) |

`library_entries` реализира M:N между потребители и игри с допълнителни данни.

## Стартиране

1. **MySQL** трябва да работи на `localhost:3306`. Базата `gamevault` се създава автоматично, таблиците — от Hibernate (`ddl-auto: update`).
2. **`.env`** в корена на проекта съдържа тайните (паролата за базата, Google, JWT ключ). Файлът е в `.gitignore`; за нов компютър копирай `.env.example` като `.env`.
3. **Google OAuth клиент** (еднократно):
   - [Google Cloud Console](https://console.cloud.google.com/) → нов проект → *APIs & Services* → *OAuth consent screen* → External, добави своя имейл като test user.
   - *Credentials* → *Create credentials* → *OAuth client ID* → *Web application*.
   - *Authorized redirect URIs*: `http://localhost:8080/login/oauth2/code/google`
   - Копирай Client ID и Client secret в `.env` (`GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`).
4. Пусни `GamevaultApplication` от IntelliJ. При празна база се добавят 4 студиа и 6 игри.

## Вход и токен

1. В браузъра отвори `http://localhost:8080/oauth2/authorization/google` и влез с Google.
2. Получаваш JSON с `accessToken` (валиден 120 мин.).
3. Postman: импортирай `postman/GameVault.postman_collection.json` → *Variables* → `token` → постави токена.

Имейлите в `ADMIN_EMAILS` получават роля **ADMIN** при вход.

## API

| Метод | Път | Достъп |
|---|---|---|
| GET | `/api/games`, `/api/games/{id}` (филтри `?genre=&developerId=&title=`) | публичен |
| POST/PUT/DELETE | `/api/games/**` | ADMIN |
| GET | `/api/developers`, `/{id}`, `/{id}/games` | публичен |
| POST/PUT/DELETE | `/api/developers/**` | ADMIN (студио с игри не може да се изтрие → 409) |
| GET | `/api/auth/me` | логнат |
| GET/POST | `/api/library` | собствената библиотека |
| GET/PUT/DELETE | `/api/library/{entryId}` | собственик или ADMIN |
| POST | `/api/library/{entryId}/play` `{"minutes": 90}` | собственик или ADMIN |
| GET, POST | `/api/users` | ADMIN |
| GET/PUT/DELETE | `/api/users/{id}` | самият потребител или ADMIN |
| PUT | `/api/users/{id}/role` | ADMIN |
| GET | `/api/users/{id}/profile` | логнат |
| POST/PUT/DELETE | `/api/users/{id}/profile` | самият потребител или ADMIN |
| GET | `/api/users/{id}/library` | самият потребител или ADMIN |

Грешките се връщат като JSON (RFC 9457 problem detail): 400 с полета при невалидни данни, 401 без/с невалиден токен, 403 при чужди данни, 404, 409 при дубликат или конфликт.

## Сигурност

Две вериги филтри (`SecurityConfig`):
- **`/api/**`** — stateless, OAuth2 Resource Server; проверява нашия JWT (HS256, `JwtConfig`). Ролята е в claim `roles`.
- **всичко останало** — OAuth2 Login с Google. След успешен вход `OAuth2LoginSuccessHandler` записва/обновява потребителя и издава JWT (`JwtService`).

## Тестове

`mvnw test` — интеграционни тестове с H2 в паметта (не изискват MySQL или `.env`):
- `ApiIntegrationTest` — CRUD, роли, валидация, каскадно изтриване, 1:1 профил
- `OAuth2LoginSuccessHandlerTest` — регистрация при първи вход, ADMIN по имейл, свързване с предварително създаден акаунт
