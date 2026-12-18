#!/usr/bin/env bash
set -euo pipefail

# Menjalankan backend Listen Together (Dengar Bersama) di VPS TANPA DOMAIN
# Menggunakan Go backend bawaan repo + Cloudflare Tunnel gratis (HTTPS / wss://)
REPO_DIR="${1:-/root/harmonic-bars-rebrand}"
PORT="${PORT:-8080}"

if [ ! -d "$REPO_DIR/backend" ]; then
    echo "Folder $REPO_DIR/backend tidak ditemukan. Pastikan repo sudah di-clone dulu."
    exit 1
fi

echo "=== [1/3] Build & jalankan Go backend Listen Together di port $PORT ==="
cd "$REPO_DIR/backend"
if ! command -v go >/dev/null 2>&1; then
    echo "Install Go terlebih dahulu: apt-get update && apt-get install -y golang-go"
    exit 1
fi
go build -o /usr/local/bin/harmonic-party-server .
pkill -f harmonic-party-server || true
PORT="$PORT" nohup /usr/local/bin/harmonic-party-server > /var/log/harmonic-party.log 2>&1 &
echo "Backend aktif di http://127.0.0.1:$PORT (log: /var/log/harmonic-party.log)"

echo "=== [2/3] Cek / install Cloudflare Tunnel (cloudflared) untuk HTTPS gratis tanpa domain ==="
if ! command -v cloudflared >/dev/null 2>&1; then
    echo "Mengunduh cloudflared..."
    curl -fsSL https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64 -o /usr/local/bin/cloudflared
    chmod +x /usr/local/bin/cloudflared
fi

echo "=== [3/3] Menjalankan quick tunnel HTTPS (salin URL https://....trycloudflare.com ke Secret LISTEN_TOGETHER_SERVER) ==="
pkill -f "cloudflared tunnel" || true
nohup cloudflared tunnel --url "http://127.0.0.1:$PORT" > /var/log/harmonic-tunnel.log 2>&1 &
sleep 4
echo "Cek URL HTTPS publik kamu dengan perintah:"
echo "  grep -oE 'https://[a-zA-Z0-9.-]+\\.trycloudflare\\.com' /var/log/harmonic-tunnel.log | head -n 1"
