# Architecture

```text
Android app (Kotlin + Compose)
  ├── UI: authentication, home, explore, reels, profile, messages, settings
  ├── ViewModel/state layer (to be expanded per feature)
  ├── Repositories
  │    ├── Room local cache / local prototype account store
  │    └── Future Retrofit/Ktor API client
  └── Android platform: media picker, notifications, secure storage

Backend (not included in this client starter)
  ├── Auth & sessions
  ├── Users / follows / feed / comments / likes
  ├── Messaging & realtime gateway
  ├── Media metadata & object storage
  ├── Moderation / reporting / rate limits
  └── PostgreSQL + cache + push provider
```

Never ship private server credentials in the APK. The mobile client must treat the server as the authority for identity, permissions, and social data.
