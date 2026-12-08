# Seekhna: Construction Site Assistant (Android, Java + XML)

A mobile app for site engineers. This assignment covers the common app screens with simulated (hardcoded) authentication.

## Features
- Splash screen with app name, then automatic navigation to Login
- Login with validation, plus Register and Forgot Password links
- Registration with name, email, password and confirm-password validation
- Forgot Password (simulated recovery) and Reset Password
- Dashboard grid with 6 modules (icon and text)
- Profile screen showing user info, with Logout
- Day and night (dark mode) colors, shared styles, strings in strings.xml

## Navigation Flow
Splash -> Login
Login -> Register / Forgot Password / Dashboard
Register -> back to Login
Forgot Password -> Reset Password -> Login
Dashboard -> Profile -> Logout -> Login

## Layouts Used
- LinearLayout: Login, Register, Forgot, Reset, Splash
- GridLayout: Dashboard
- ConstraintLayout: Profile

## Demo Login
Email: ali@site.com
Password: 123456

## Tech
Java, XML, Android Studio, explicit Intents, alternative resources (values-night)