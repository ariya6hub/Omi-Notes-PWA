# Omi Notes PWA

A tiny, installable, offline-capable notes app with one-tap copy. No framework, build step, account, or backend.

## Features
- Add, edit and delete notes
- Copy an individual note or all notes
- Search notes and filter by category
- Local device storage using browser localStorage
- Export and import JSON backups
- Install as a Progressive Web App (PWA)
- Offline app-shell caching through a service worker
- Mobile-first dark interface

## Publish with GitHub Pages
1. Open **Settings → Pages**.
2. Under **Build and deployment**, select **GitHub Actions**.
3. The included workflow in .github/workflows/pages.yml will publish the static site.
4. Open the Pages URL shown in repository Settings → Pages.
5. On Android Chrome, open the site and choose **Install app** or **Add to Home screen**.

GitHub Pages availability for a private repository depends on your GitHub plan and repository settings. If Pages is unavailable for this private repository, make it public or use another static HTTPS host.

## Data and privacy
Notes are stored only in this browser on this device. They are not synced to GitHub or a server. Clearing browser/site data can erase notes, so use **Export backup** regularly and keep the JSON file safe. Import merges backup notes with existing notes.

## Run locally
Serve this folder from localhost or HTTPS. Service workers and PWA installation require a secure origin; opening index.html directly supports basic note-taking but not offline installation.

## Files
- index.html — app structure
- style.css — responsive dark UI
- app.js — notes, search, clipboard and backup logic
- manifest.json — PWA install metadata
- sw.js — offline app-shell cache
- icon.svg — app icon
- .github/workflows/pages.yml — GitHub Pages deployment workflow

## License
MIT
