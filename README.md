# CineMatch

Tinder for movies. Swipe through films alone or with a group of friends, and CineMatch finds the movie everyone actually wants to watch.

Built by a team of four for COM S 3090 (Software Development Practices) at Iowa State University, Fall 2025.

## What it does

- **Group swiping:** create a lobby, invite friends, and swipe on the same set of movies in real time. Votes sync over WebSockets and the app surfaces the matches.
- **Solo swiping:** like or pass on movies to build a personal liked list.
- **Friends:** send, accept, and manage friend requests.
- **Chat and notifications:** group chat and live notifications over WebSockets.
- **Reviews:** rate movies with stars and leave comments.
- **Profiles:** accounts, avatars, and favorite movies.

## Tech stack

| Layer | Tools |
|---|---|
| Android app | Java, Android SDK, Volley, WebSockets |
| Backend | Java 17, Spring Boot 3, Spring Data JPA, Spring WebSocket |
| Database | MariaDB |
| Docs and testing | Springdoc OpenAPI (Swagger), JUnit, REST Assured, JaCoCo, Javadoc |
| CI | GitLab CI |

## Repo layout

```
Backend/       Spring Boot REST + WebSocket server (cinematch package)
Frontend/      Android app (AndroidExample/app)
Documents/     Generated Javadocs and test coverage reports
Experiments/   Each member's early prototypes and tutorials
```

## My role

I worked on the Android frontend: the swiping screen and its WebSocket connection to group sessions, login and welcome flow, movie list and add-movie screens, the lobby and group creation screens, avatar selection, and the shared API config.

## Team

- Christian Lapnow, frontend
- Henry McMahan
- Akshat Valse
- Trevor Braico

Advised by Md Rasel Khondokar.

## Running it

The backend was deployed to an Iowa State class server that is no longer available. To run it locally, point `Backend/src/main/resources/application.properties` at your own MariaDB instance, then:

```
cd Backend
mvn spring-boot:run
```

Open `Frontend/AndroidExample` in Android Studio, set the server URL in `ApiConfig.java`, and run on an emulator.

*Originally hosted on Iowa State's GitLab and mirrored here.*
