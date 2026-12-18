#!/usr/bin/env python3
"""Harmonic Bars Desktop for Windows — lightweight web-player shell."""
import sys
import webbrowser
from pathlib import Path

APP_TITLE = "Harmonic Bars V1.0.7"
START_URL = "https://music.youtube.com"

def main():
    try:
        import webview
        icon_path = Path(__file__).parent / "harmonic-bars.ico"
        webview.create_window(
            APP_TITLE,
            START_URL,
            width=1280,
            height=800,
            min_size=(900, 600),
            background_color="#0A0A0C",
        )
        webview.start(icon=str(icon_path) if icon_path.exists() else None)
    except Exception:
        webbrowser.open(START_URL)
        sys.exit(0)

if __name__ == "__main__":
    main()
