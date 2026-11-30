# API contract — planned client/server integration

The Android app is not connected to this API yet. Planned versioned routes:

- `POST /v1/auth/register` — create an account after server-side validation and email verification workflow.
- `POST /v1/auth/login` — authenticate and issue short-lived access plus rotating refresh credentials.
- `POST /v1/auth/refresh` — rotate a refresh credential.
- `POST /v1/auth/logout` — revoke the current session.
- `GET /v1/me` — return the authenticated profile.
- `GET /v1/feed?cursor=...` — paginated feed.
- `POST /v1/posts` — create post metadata and start media upload.
- `POST /v1/users/{id}/follow` — follow a user.
- `POST /v1/posts/{id}/likes` — like a post.
- `GET /v1/conversations` — list conversations.

All routes except health must require authentication where appropriate, validate ownership and visibility on the server, and use pagination/rate limits. Media bytes should go to private object storage using short-lived signed upload URLs rather than through the application database.
