# EBENotes — Simple Notes App in Multi Arch

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-orange)]() [![Compose](https://img.shields.io/badge/Jetpack%20Compose-Yes-blue)]() [![Architecture](https://img.shields.io/badge/Architecture-Clean%20%7C%20Multi--Module-green)]()

> A small, well architected multi module Android CRUD notes app with a single image attachment.  
> Built to demonstrate clean architecture, modularization, Hilt DI, Room persistence, MVI ViewModel, and unit testing.

---
## Features

- Create, view, edit and delete notes.
- Attach a single image per note (camera or gallery).
- Images are copied to app's private storage and referenced by URI in the DB.
- Local persistence using Room.
- Clean multi module architecture and Hilt DI.
- Base MVI style BaseViewModel with StateFlow and one time event channel.
- Well typed validation and domain Exceptions.
- Unit tests for core logic abd usecases and viewmodels.

---
## Architecture

```
EBENotes/
├─ settings.gradle.kts
├─ build.gradle.kts
├─ gradle/libs.versions.toml
├─ app/                 // Application + Hilt entrypoint, packaging & signing
├─ presentation/        // Compose UI + ViewModels (feature modules)
├─ design/              // Theme, responsive dimens, composition locals
├─ data/                // Repository implementations, mappers, DI bindings, Room DB, DAOs, ImageStorageManager, Hilt modules
├─ domain/              // Pure Kotlin: use-cases, domain models, request bodies
├─ core/                // Pure Kotlin: IMapper, UseCase base, Resource, validators, exceptions
└─ core-android/        // Android glue: BaseViewModel, Android logger, SavedState helpers
```

---
## Screenshots
![Image](https://github.com/user-attachments/assets/62b8e7d1-4f78-428a-9506-ecb324bcdd28)
![Image](https://github.com/user-attachments/assets/fe5d3d01-88fd-44d3-af20-d8b979a2e89a)
![Image](https://github.com/user-attachments/assets/5e0ee66c-5d91-4f36-b216-eea294891333)
![Image](https://github.com/user-attachments/assets/95b1f562-2207-4697-a80f-f93a951a6d62)
![Image](https://github.com/user-attachments/assets/4a3db115-b1af-4e4b-8ac3-88969460dc8d)
![Image](https://github.com/user-attachments/assets/91d9caaf-a7d3-4bcb-aa94-6a2b0513bb5f)

---
## Demo — Quick install

**Signed APK (release):**  
https://drive.google.com/file/d/1T-lexqzlL-mcDqRytyoTkGqgkKUxye1V/view?usp=sharing

