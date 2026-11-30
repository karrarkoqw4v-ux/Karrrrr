# Local database

Room database `karii_voi.db` currently contains:

- `users`: id, displayName, username, email, passwordHash, createdAt

The client database is a prototype-only local store. The production source of truth should be a server PostgreSQL database. A production schema should add users, sessions, devices, posts, media_assets, follows, likes, comments, conversations, conversation_members, messages, notifications, reports, and moderation_actions, with appropriate indexes, foreign keys, retention rules, and authorization checks.
