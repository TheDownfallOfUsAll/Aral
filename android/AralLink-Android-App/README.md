# AralLink for Numbers: Android app (Kotlin)

A learner app for Grade 1 pupils, built with Kotlin and Jetpack Compose. It talks to the **same AralLink website server**
(`server/` in the web project), so everything a pupil does in the app (practice answers, stars, lesson progress, badges)
is saved in the website's database and shows up for the teacher on the website. The app never opens the database
itself; it only calls the website's student API, the same one the website's student screens use.

| Screen | What it does | API it calls |
|---|---|---|
| Sign in | Classroom code + name + PIN. The session is kept on the phone. | `POST /api/student/login`, `GET /api/student/me`, `POST /api/student/logout` |
| Lessons | Lessons with progress; a lesson unlocks when the one before it is finished | `GET /api/student/lessons` |
| Practice | Dot picture of the sum, answer choices, instant feedback checked by the server | `POST /api/student/practice` |
| Progress | Stars, accuracy, practices, lessons done, badges | `GET /api/student/progress` |

## Open and run

1. Install **Android Studio** (any recent version) and open this folder (`File > Open`). Let Gradle sync.
   If Android Studio offers to upgrade the Android Gradle Plugin or Gradle, accept.
2. Start the website's server on your computer, from the web project folder: `npm install` then `npm run dev`
   (the API listens on port 3001).
3. In the web app, sign in as a teacher, add a student with a PIN, and note the **classroom code**.
4. Run the app on an **emulator**. Debug builds already point at `http://10.0.2.2:3001`, which is how the emulator
   reaches your computer. Sign in with the classroom code, the student's name and PIN.

### Using a real phone
- Start the API so the phone can reach it: set `HOST=0.0.0.0` before `npm run dev` (PowerShell:
  `$env:HOST="0.0.0.0"; npm run dev`). Allow port 3001 through your firewall.
- Put the phone on the same Wi-Fi. On the sign-in screen open **Server settings** and enter
  `http://YOUR-COMPUTER-IP:3001`.

### The deployed website
Set `DEFAULT_BASE_URL` for `release` in `app/build.gradle.kts` to your site (HTTPS), or type it in Server settings.
Release builds do not allow plain HTTP.

## Project layout
```
app/src/main/java/.../arallink/
  data/       Models (JSON), ApiClient (OkHttp), PersistentCookieJar (keeps the sign-in), SettingsStore
  domain/     Rules.kt: sign-in checks, lesson unlock rule, picture parsing (unit tested)
  viewmodel/  AuthViewModel (who is signed in), LearningViewModel (lessons, progress, practice)
  ui/         Compose screens: Login, Lessons, Practice, Progress, MainScreen (navigation)
app/src/test/  RulesTest.kt
```
Run the unit tests with `./gradlew test` or right-click `RulesTest` in Android Studio.

## Notes
- Application id: `com.it342g02.groupname.thedownfallofusall.arallink`.
- Minimum Android version: 8.0 (API 26).
- Stack: Kotlin 2.0, Compose (BOM 2024.12), Navigation Compose, ViewModel + StateFlow, OkHttp, kotlinx.serialization.
