# Changelog

## 0.15.0
- Reworked the native home screen around a clear card-battle hero, three playable modes, a prominent play action, catalog access, and a fixed bottom navigation bar.
- Added an explicit selected home tab; server controls remain discoverable from the local-status chip instead of duplicating navigation.
- Unified the Android and browser UI with an ink-and-felt palette, lime action color, calmer surfaces, clearer focus states, and reduced ornamental gradients.
- Refreshed the guest join flow, room panels, battle table, card frames, collection, seasons, packs, deck builder, dialogs, and mobile navigation without changing game rules or network behavior.

## 0.14.0
- Added automatic **landscape** orientation during active duels and pass-and-play matches on Android (`MainActivity` + `duelora-orientation` bridge), returning to **portrait** in menus, lobby, collection, gallery, decks, packs, and on exit.
- Added a compact fullscreen/landscape toggle (`⛶`) in the combat header for browser players with graceful fallback when unsupported (e.g. iOS Safari).
- Redesigned the landscape combat layout: wider 5-card fan with larger artwork, right-side action dock, visible opponent card backs, larger side-by-side revealed cards, landscape-friendly pass-and-play and full-card viewer, and left/right safe-area insets.
- Added power keyword badges inside hand cards, distinct turn-handoff backgrounds in pass-and-play, slimmer Android top bar in landscape (`38dp`), and a subtle ready-to-throw glow on the Launch button.

## 0.13.1
- Separated **Al azar · amistoso** (pass-and-play on one phone or Wi-Fi) with zero points, coins, XP, cards, or profile stat changes; allows drawing from saved decks or the full catalog (honoring the chosen season).
- Added hidden/visible turn sequence, in-session friendly tally, luck bonus breakdown for `azar` cards, Escape close, and offline feedback in the shared table.
- Fixed match-level tracking (`matchScores`, `matchWins`, and true `winnerId`) across `ttt`, `rps`, `cards-deck`, `cards-crowns`, and `cards`.
- Awarded coins, XP, and `matches`/`wins` once per completed match (with reduced training rewards against Nova) instead of every round.
- Locked equipped decks and profile imports during active matches, removed stale `selectedDecks` entries after profile import, and clamped negative imported `matches` before `wins`.
- Fixed RPS round notice overwrite (now shows player and rival choices), end-of-match notices across modes, immediate `deckSize` progress updates, and deck-builder limit messages.

## 0.12.0
- Redesigned the in-match hand as a larger poker-style fan of five cards with flat, non-glazed art.
- Added visible ATK/DEF text on hand cards and larger opponent card backs that stay hidden until both players play.
- Kept tap-to-select for individual cards from the hand/deck, swipe-up launch animations, and launch of any selected mazo card.
- Added an in-match battle log for selections, throws, and round results.
- Added tactile feedback for card selection and throws on supported devices.
- Added Escape handling for the expanded card viewer and preserved keyboard/button controls.
- Updated release metadata and combat polishing for Android, Safari, and Chrome.

## 0.3.0
- Added a persistent local collection, rewards, coin packs, crafting, deck building, deck battles, and profile backup/import.
- Added the verified, text-only ARK creature pack and merged 493 cards into the offline host catalog.
- Kept unverified ARK creature pages out of the catalog and omitted all ARK artwork.

## 0.2.0
- Added a server-authoritative simultaneous character-card duel and text-first offline franchise packs.
- Added local pack import/export/update/removal, deduplication, browser IndexedDB downloads, and a Wikidata metadata importer.
- Kept unverified supplied art clearly marked; imported Wikidata cards contain no character images.

## 0.1.4
- Added a standalone Android APK build script for local and GitHub Actions builds.

## 0.1.3
- Restrict fallback interface selection to private IPv4 addresses.

## 0.1.2
- Bind the room server only to the selected private local IPv4 interface.

## 0.1.1
- Added automated guest-client behavior and offline-resource checks.
- Added GitHub Actions packaging and stable-key release configuration.

## 0.1.0
- Added a native Android room host with a local HTTP/WebSocket server.
- Added the self-contained mobile web guest client and server-authoritative Tic-tac-toe.
- Added local score tracking, reconnect recovery, a room invitation key, and offline-network guidance.
