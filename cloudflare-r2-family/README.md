# Ora Live — Family R2 folders

Upload these folders/files to Cloudflare R2 bucket `ora-live-media` (same bucket used by ora-live-worker).

## Folders (R2 keys)
- `family/background/`  -> Family profile header/banner background image (jpg/png/webp)
- `family/frame/`       -> Family photo/logo frame overlay (png/webp/svga)
- `family/logo/`        -> Family logo/avatar options (png/webp)
- `family/badge/`       -> Family badge icons (png/webp/svg)
- `family/profile_card/`-> Family profile card assets

## How it works
- Worker catalog now includes `family_background`, `family_frame`, `family_logo`, `family_badge`, `family_profile_card`.
- App reads them via `FamilyCatalog`:
  - `family/background/` first item is used as Family screen header background.
  - `family/frame/` first item is used as frame overlay on family logo/photo.
- To change photo/background/frame: upload/replace file in the matching R2 folder, then refresh app catalog.

## Notes
- Deploy the updated `workers/ora-live-worker/worker.js` to Cloudflare so `/catalog` lists these folders.
- Worker `/upload` now also allows keys starting with `family/`.
