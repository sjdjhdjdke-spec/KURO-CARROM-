# KURO Aim Guide

Android companion app for a manually controlled Carrom Pool session.

## Current scaffold
- Android Java app (min SDK 23; compile SDK 35).
- User-approved MediaProjection screen capture.
- User-approved floating overlay permission.
- Foreground capture service and GitHub Actions debug APK workflow.
- No automatic taps, shots, or gameplay control.

## Important status
This is the first build scaffold, not a completed computer-vision aim tracker. The current capture callback only confirms frames are arriving; it does not yet detect the board, pockets, striker, coins, or a valid aim vector. The overlay intentionally stays blank rather than displaying a fake/static line. Those CV stages require calibration against real Carrom Pool screenshots and device testing.

## Build
GitHub Actions builds `app-debug.apk` on pushes to `main` or via manual workflow dispatch.
