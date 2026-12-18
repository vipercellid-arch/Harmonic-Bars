#!/usr/bin/env python3
"""Harmonic Bars Desktop Launcher for Windows (.exe).

Wraps YouTube Music in a native Edge WebView2 window styled for Harmonic Bars.
"""
import sys
import webbrowser

APP_TITLE = "Harmonic Bars"
APP_URL = "https://music.youtube.com"
BG_COLOR = "#151413"


def main() -> None:
    try:
        import webview  # type: ignore

        webview.create_window(
            title=APP_TITLE,
            url=APP_URL,
            width=1280,
            height=800,
            min_size=(900, 600),
            background_color=BG_COLOR,
            text_select=True,
        )
        webview.start(private_mode=False)
    except Exception:
        webbrowser.open(APP_URL)
        sys.exit(0)


if __name__ == "__main__":
    main()
