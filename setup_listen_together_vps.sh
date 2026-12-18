#!/usr/bin/env bash
set -euo pipefail

# Server Dengar Bersama (Listen Together) Harmonic Bars di VPS tanpa domain
# Menggunakan backend Go yang sudah di-rebrand + Cloudflare Tunnel HTTPS gratis
REPO_DIR="${1:-/root/harmonic-bars-rebrand}"
PORT="${PORT:-3000}"

if [ ! -d "$REPO_DIR/backend" ]; then
    echo "Folder $REPO_DIR/backend tidak ditemukan. Pastikan repo sudah di-clone dulu."
    exit 1
fi

export PATH="/usr/local/go/bin:$PATH"
echo "=== [1/3] Build & jalankan Harmonic Bars Party Server di port $PORT ==="
cd "$REPO_DIR/backend"
if ! command -v go >/dev/null 2>&1; then
    echo "Go belum terpasang. Pasang Go terbaru dari https://go.dev/dl/"
    exit 1
fi
go version
go build -o /usr/local/bin/harmonic-party-server .
pkill -f harmonic-party-server || true
sleep 1
PORT="$PORT" nohup /usr/local/bin/harmonic-party-server > /var/log/harmonic-party.log 2>&1 &
echo "Backend Harmonic Bars aktif di http://127.0.0.1:$PORT (log: /var/log/harmonic-party.log)"

echo "=== [2/3] Cek / install Cloudflare Tunnel (cloudflared) ==="
if ! command -v cloudflared >/dev/null 2>&1; then
    echo "Mengunduh cloudflared..."
    curl -fsSL https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64 -o /usr/local/bin/cloudflared
    chmod +x /usr/local/bin/cloudflared
fi

echo "=== [3/3] Menjalankan quick tunnel HTTPS (port $PORT) ==="
pkill -f "cloudflared tunnel" || true
sleep 1
rm -f /var/log/harmonic-tunnel.log
nohup cloudflared tunnel --url "http://127.0.0.1:$PORT" > /var/log/harmonic-tunnel.log 2>&1 &
sleep 5
URL="$(grep -aoE 'https://[a-zA-Z0-9.-]+\.trycloudflare\.com' /var/log/harmonic-tunnel.log | tail -n 1 || true)"
if [ -n "$URL" ]; then
    echo "URL HTTPS publik Harmonic Bars Dengar Bersama: $URL"
    echo "Masukkan URL di atas ke GitHub Secret: LISTEN_TOGETHER_SERVER"
else
    echo "Tunnel sedang menyala. Cek URL dengan:"
    echo "  grep -aoE 'https://[a-zA-Z0-9.-]+\\.trycloudflare\\.com' /var/log/harmonic-tunnel.log | tail -n 1"
fi
