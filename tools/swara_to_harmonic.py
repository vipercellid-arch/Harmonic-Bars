#!/usr/bin/env python3
"""Inspector & JSON converter for Swara export archives (mochy-transfer v1 ZIP).

Usage:
    python3 swara_to_harmonic.py swara-export-2026-12-18.zip [output.json]
"""
import json
import os
import sqlite3
import sys
import tempfile
import zipfile


def convert_swara_zip(zip_path: str) -> dict:
    with zipfile.ZipFile(zip_path, "r") as zf:
        names = set(zf.namelist())
        if "manifest.json" not in names or "database/library.db" not in names:
            raise ValueError("Bukan file backup Swara (mochy-transfer v1) yang valid.")

        manifest = json.loads(zf.read("manifest.json").decode("utf-8"))
        if manifest.get("format") != "mochy-transfer":
            raise ValueError(f"Format tidak dikenal: {manifest.get('format')}")

        settings = {}
        if "settings/settings.json" in names:
            raw = json.loads(zf.read("settings/settings.json").decode("utf-8"))
            settings = {k: v.get("v") for k, v in raw.items() if isinstance(v, dict) and "v" in v}

        with tempfile.TemporaryDirectory() as td:
            db_path = os.path.join(td, "library.db")
            with open(db_path, "wb") as f:
                f.write(zf.read("database/library.db"))

            conn = sqlite3.connect(db_path)
            conn.row_factory = sqlite3.Row
            cur = conn.cursor()

            artists = {r["id"]: r["name"] for r in cur.execute("SELECT id, name FROM artist")}
            song_artists = {}
            for r in cur.execute("SELECT songId, artistId FROM song_artist_map ORDER BY position ASC"):
                name = artists.get(r["artistId"])
                if name:
                    song_artists.setdefault(r["songId"], []).append(name)

            songs = []
            for r in cur.execute("SELECT * FROM song"):
                songs.append({
                    "id": r["id"],
                    "title": r["title"],
                    "artists": song_artists.get(r["id"], []),
                    "album": r["albumName"],
                    "duration": r["duration"],
                    "thumbnailUrl": r["thumbnailUrl"],
                    "liked": bool(r["liked"]),
                    "totalPlayTime": r["totalPlayTime"],
                })

            playlists = []
            for p in cur.execute("SELECT * FROM playlist"):
                track_ids = [
                    tr["songId"]
                    for tr in cur.execute(
                        "SELECT songId FROM playlist_song_map WHERE playlistId=? ORDER BY position ASC",
                        (p["id"],),
                    )
                ]
                playlists.append({
                    "id": p["id"],
                    "name": p["name"],
                    "songIds": track_ids,
                })

            play_events = cur.execute("SELECT COUNT(*) FROM event").fetchone()[0]
            conn.close()

    return {
        "source": "swara",
        "format": manifest.get("format"),
        "appVersion": manifest.get("appVersion"),
        "username": settings.get("username"),
        "summary": {
            "songs": len(songs),
            "likedSongs": sum(1 for s in songs if s["liked"]),
            "playlists": len(playlists),
            "playEvents": play_events,
        },
        "songs": songs,
        "playlists": playlists,
    }


def main() -> None:
    if len(sys.argv) < 2:
        print("Usage: python3 swara_to_harmonic.py <swara-export.zip> [output.json]")
        sys.exit(1)

    result = convert_swara_zip(sys.argv[1])
    out_path = sys.argv[2] if len(sys.argv) >= 3 else "harmonic-import-from-swara.json"
    with open(out_path, "w", encoding="utf-8") as f:
        json.dump(result, f, ensure_ascii=False, indent=2)
    print(f"Converted Swara backup -> {out_path}")
    print(json.dumps(result["summary"], indent=2))


if __name__ == "__main__":
    main()
