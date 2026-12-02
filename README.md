# VinylVault

**A vinyl record collection tracker for Android, built with Kotlin and Jetpack Compose.**

Catalogue the records you own, set a goal for each genre, snap a photo of every sleeve, and unlock achievements as your collection grows. Your collection is stored online, so it follows you to a new phone.

<p align="center">
  <img src="screenshots/home.png" alt="VinylVault home screen" width="240">
</p>

---

## Features

| | |
|---|---|
| **Accounts** | Register and log in with an email and password (Firebase Authentication). |
| **Categories and goals** | Create categories such as Jazz or Rock and set how many records you want to own in each. |
| **Add records** | Artist, album title, category, description (pressing and condition) and date of acquisition. |
| **Photos** | Take a photo of each record with the camera. The photo is shown in the list and on the detail page. |
| **QR and barcode scan** | Scan a barcode and the artist and title are filled in from the MusicBrainz database. A QR code written as `Artist\|Title` fills in the form directly. |
| **Collection view** | A searchable list with category filter chips. Tap a record to see, edit or delete it. |
| **Progress** | An animated ring for your overall progress, plus a bar for every category. Bars turn green when a goal is reached. |
| **Achievements** | Starter, Collector, Packrat, Curator and Archivist unlock automatically, with confetti when you earn one. |
| **Online storage** | Everything is saved to Cloud Firestore under your account and is restored when you log in on a new device. |
| **Offline friendly** | The app works without internet and sends changes to the cloud when you are back online. |

### Achievements

| Achievement | How to unlock it |
|---|---|
| Starter | Add your first record |
| Collector | Add 3 records |
| Packrat | Add 10 records |
| Curator | Complete a category goal |
| Archivist | Add 50 records |

## Screenshots

<table>
  <tr>
    <td align="center"><img src="screenshots/login.png" width="200"><br><sub>Login</sub></td>
    <td align="center"><img src="screenshots/home.png" width="200"><br><sub>Home</sub></td>
    <td align="center"><img src="screenshots/collection.png" width="200"><br><sub>Collection</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="screenshots/detail.png" width="200"><br><sub>Record detail</sub></td>
    <td align="center"><img src="screenshots/progress.png" width="200"><br><sub>Progress</sub></td>
    <td align="center"><img src="screenshots/awards.png" width="200"><br><sub>Awards</sub></td>
  </tr>
</table>

## Built with

- **Kotlin** and **Jetpack Compose** (Material 3) for the interface
- **Room** for the local database on the phone
- **Firebase Authentication** for login
- **Cloud Firestore** for the online database
- **Google code scanner (ML Kit)** for QR codes and barcodes
- **MusicBrainz API** for looking up albums by barcode
- **Coroutines and Flow** for background work and live updates
- **KSP** for the Room compiler

## How it works

VinylVault uses a single activity and a simple MVVM structure.

```
 Compose screens  <-->  VinylViewModel  <-->  Room (copy on the phone)
                                          \
                                           -->  CloudSync  <-->  Cloud Firestore
```

- The screens read live data from the ViewModel and never talk to the database directly.
- **Room** is the fast local copy, so the app opens instantly and works offline.
- **Cloud Firestore** is the online copy. Every add, edit and delete is also written to the cloud, under the logged-in user's own node: `users/{userId}/categories`, `records` and `photos`.
- **On login**, the app loads the collection from the cloud into Room. If a new account has no cloud data yet, whatever is on the phone is uploaded.
- **On logout**, the local copy is cleared so the next person who logs in does not see your records.
- **Security rules** make sure each user can only read and write their own data.

### Photos

Cloud Storage for Firebase now needs a paid billing plan, so VinylVault keeps the project free by shrinking each photo (about 1000 px, around 450 KB or less) and saving it in Firestore as text. The photo is turned back into a file when you log in on a new device.

## Project structure

```
app/src/main/java/com/example/vinylvault/
├── MainActivity.kt          Navigation, bottom bar, sync on start
├── auth/
│   └── AuthRepository.kt    Login, register, logout (Firebase Auth)
├── data/
│   ├── Category.kt, VinylRecord.kt, CategoryWithCount.kt
│   ├── CategoryDao.kt, RecordDao.kt, AppDatabase.kt    Room database
│   ├── CloudSync.kt         Saves to and loads from Firestore
│   └── PhotoCodec.kt        Shrinks photos for online storage
└── ui/
    ├── VinylViewModel.kt    Data and logic shared by all screens
    ├── AuthScreens.kt       Login and register
    ├── HomeScreen.kt, CollectionScreen.kt, RecordDetailScreen.kt
    ├── AddRecordScreen.kt, CategoriesScreen.kt
    ├── ProgressScreen.kt, AchievementsScreen.kt, Celebration.kt
    ├── PhotoUtils.kt, ScanUtils.kt, SpinningVinyl.kt, Components.kt
    └── theme/               Colours, typography and shapes
```

## Getting started

You need **Android Studio** and a free **Firebase** account.

### 1. Clone the project

```bash
git clone https://github.com/matthewkutumela/VinylVault.git
```

Open the folder in Android Studio and let Gradle sync.

### 2. Create a Firebase project

1. Go to the [Firebase console](https://console.firebase.google.com) and create a project.
2. Add an **Android app** with the package name `com.example.vinylvault`.
3. Download **`google-services.json`** and put it in the **`app/`** folder. The file is listed in `.gitignore`, so it is never uploaded to GitHub.
4. Open **Build > Authentication > Sign-in method** and enable **Email/Password**.
5. Open **Build > Firestore Database**, click **Create database**, choose **Production mode**, then open the **Rules** tab and publish:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

### 3. Run the app

Choose an emulator with a **Google Play** system image (or a real phone) and press **Run**. The emulator needs internet access, and its clock must be set automatically.

> The barcode scanner needs Google Play services. A real phone is the easiest way to test scanning.

## Known limitations

- Barcode lookups use the first MusicBrainz match, which can be a different pressing of the same album. Check the details before saving.
- Unlocked achievements are remembered on the device. On a new device they are worked out again from your collection.
- The scanner and barcode lookup need an internet connection.

## About

VinylVault started as a college project for a Mobile Application Development course, where I wrote the design document first and then built the app in stages: local prototype, online database, and final polish. This repository is my rebuild of it.

Built by **Matthew** · [GitHub](https://github.com/matthewkutumela)
