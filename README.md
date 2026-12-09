# Construction Site Assistant (Android, Java + XML)

A mobile app for site engineers. Assignment 2 added the common screens; Assignment 3 adds data display, menus, tabs and a navigation drawer.

## Assignment 2 Features
- Splash, Login, Register, Forgot Password, Reset Password, Dashboard (grid), Profile with Logout
- Input validation, simulated (hardcoded) authentication, day and night colors

## Assignment 3 Features
- **Data source:** SQLite database (`site.db`, table `materials`) through `DbHelper`, with add, edit and delete
- **Adapters:** custom `MaterialAdapter` (ListView) and default `ArrayAdapter` (Projects and Expenses tabs)
- **Options menu:** Add material, Profile, Logout
- **Context menu:** long-press a material to Edit or Delete
- **Popup menu:** three-dots on each row for View details or Share
- **Tabs:** Materials, Projects, Expenses (TabLayout + ViewPager2)
- **Navigation drawer:** Dashboard, Materials, Projects, Expenses, Profile, Logout

## Navigation Flow
Splash -> Login -> (Register / Forgot Password -> Reset Password / Dashboard)
Dashboard -> Price List screen (tabs + drawer) -> Profile / Logout

## Demo Login
Email: ali@site.com
Password: 123456

## Tech
Java, XML, Android Studio, SQLite, Fragments, ViewPager2, NavigationView