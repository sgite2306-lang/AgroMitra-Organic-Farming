# Screenshots Guide

Store application screenshots in this folder (`docs/screenshots/`) using clean, descriptive filenames so `README.md` renders them reliably on GitHub.

## Current Screenshots
- `mobile-home.png` — Responsive mobile view (`390px`) of the AgroMitra Home Page.

## Recommended Additional Screenshots to Capture
Run the app locally (`mvn spring-boot:run`) and capture:
1. `home-desktop.png` — Desktop Home Page showing hero search, live stats, and featured guides.
2. `fertilizers.png` — Organic Fertilizers grid with category filter bar.
3. `pest-control-modal.png` — Natural Pest Control detail modal showing the Safety Precautions callout.
4. `crops.png` — Crop Guidance page filtered by season.
5. `search.png` — Global Search results across multiple modules (e.g., searching `"Neem"`).
6. `admin-login.png` — Admin Login screen.
7. `admin-dashboard.png` — Admin Dashboard with KPI counters and CRUD table.

## Tips for Clean Screenshots
- Capture at `1280×800` or `1440×900` for desktop views (`390×844` for mobile).
- Never capture real passwords, MySQL credentials, or `.env` files.
- Optimize PNGs before committing to keep the repository lightweight.
