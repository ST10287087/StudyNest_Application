# StudyNest

StudyNest is a comprehensive Android application designed to be a one-stop solution for students, helping them organise their study schedule, manage time effectively, store notes, and stay productive using smart tools like the Pomodoro timer and push notifications.

---

## Team Members

- Emilio Govender – ST10381731
- Deshalin Naicker – ST10287087
- Ethan Anthoo – ST10269386
- Denell Vandayar – ST10373357

---

## YouTube Demo

https://youtu.be/BOF4TWbasNg

## API GitHub

https://github.com/DenellVandayar/StudyNestApi.git

---

## Dependencies

To run the project you will need:
- Android Studio Iguana | 2023.2.1 or later
- Android device/emulator running API 26+
- Firebase Authentication
- Firebase Cloud Messaging
- Retrofit / RoomDB (for API + offline storage)

---

## Installation

```bash
git clone https://github.com/VCWVL/prog7314-poe-ST10381731.git
```
1. Open the project in Android Studio.

2. Sync the Gradle files by clicking the "Sync Now" button that appears in the top bar.

3. Run the app on your selected device or emulator (API minimum 26).

---

## Key Features

### User Authentication
<img width="250" height="500" alt="image" src="https://github.com/user-attachments/assets/336a2f28-c59c-4ec5-93ae-39662e50b956" />

- Secure sign-up and login via email and password
- Google SSO integration
- Biometric Authentication (Fingerprint) added for seamless quick login
- Powered by Firebase Authentication

### Pomodoro Timer
<img width="250" height="500" alt="image" src="https://github.com/user-attachments/assets/3fef0644-0a3c-49a3-add4-d8bbe3266374" />

- Three preset study modes:
  - Pomodoro (25 minutes)
  - Short Break (5 minutes)
  - Long Break (30 minutes)
- Start/Stop anytime
- Custom vibration and sound settings
- Helps improve productivity and focus

### Notes Management
<img width="250" height="500" alt="image" src="https://github.com/user-attachments/assets/302fc9b6-8a3a-49e7-b047-050237e33a90" />

Users can:
- Create notes
- View notes
- Edit notes
- Delete notes

All stored securely and synced across sessions.

### Study Planner
<img width="250" height="500" alt="image" src="https://github.com/user-attachments/assets/e5382fe7-4d7e-427f-9289-30e6c56f9af7" />

- A visual calendar at the top
- List of important study dates added by the user
- Easy date overview for exam planning and assignment tracking

### Customisable Themes
<img width="250" height="500" alt="image" src="https://github.com/user-attachments/assets/63c4c18b-287a-484d-8585-fefda9272b6e" />

- Users can pick their preferred theme color
- Light/dark style adjustments
- Timer vibration and sound toggles in settings

### Analytics
<img width="250" height="500" alt="image" src="https://github.com/user-attachments/assets/dc35d9ac-f084-4449-b77e-12a250bfbdcc" />

- Track most productive days during the week

---

## NEW Features Added

### 1. Biometric Authentication
<img width="250" height="500" alt="image" src="https://github.com/user-attachments/assets/0c9d1bb4-27a7-49f9-9ae0-c79376c63ec8" />

Integrated Biometric to allow:
- Fingerprint login

This provides faster and more secure app access.

### 2. Offline Sync Mode

Designed an offline-first data system allowing users to:
- Access and create notes
- Use the timer
- View/add calendar dates even when there is no internet connection
- View and monitor Analytics

When internet returns:  
- All offline data automatically syncs with the backend API

### 3. Push Notifications (Firebase Cloud Messaging)

Users receive real-time notifications for:  
- When approaching study session dates set by the user a important study reminder goes off usually 10 minutes before the time set

These reminders are received in real time.  
- Tracks Scheduled dates
- Integrated using Firebase Cloud Messaging (FCM)


### 5. Analytics
- Track most productive days during the week

---
