JUKI Game — PWA starter package (based on JUKI V59)

Included:
- index.html: JUKI V59 game with PWA metadata and service-worker registration
- manifest.webmanifest: app name, landscape orientation and icons
- sw.js: basic offline cache for the game shell
- icons/: 192px and 512px app icons

NEXT STEPS (Android phone):
1. Upload the contents of this folder to a public HTTPS static host (for example, a GitHub Pages repository). Keep the file/folder structure unchanged.
2. Open the hosted HTTPS website on your Android phone in Chrome and test the game. Use Chrome menu > Install app / Add to Home screen to test installation.
3. Open https://www.pwabuilder.com/ and enter the hosted website URL. Use its Android package flow to create an Android App Bundle (AAB) suitable for Play Console.
4. Before Play Store submission, verify the generated package, signing, target API, privacy/data-safety declarations, content rating, screenshots, and Play Console testing requirements.

Important: This ZIP is a PWA source package, NOT a signed APK/AAB and is not yet published. Hosting and PWABuilder packaging are still required.
