import SwiftUI

struct ContentView: View {
    @State private var isDark = true
    @State private var isGlass = true

    private var canvas: Color {
        isDark ? Color(red: 10/255, green: 10/255, blue: 12/255)
               : Color(red: 246/255, green: 245/255, blue: 242/255)
    }
    private var surface1: Color {
        isDark ? Color(red: 20/255, green: 20/255, blue: 22/255) : Color.white
    }
    private var textPrimary: Color {
        isDark ? Color(red: 242/255, green: 239/255, blue: 233/255)
               : Color(red: 20/255, green: 20/255, blue: 19/255)
    }
    private var textSecondary: Color {
        isDark ? Color(red: 156/255, green: 163/255, blue: 175/255)
               : Color(red: 87/255, green: 91/255, blue: 100/255)
    }
    private var accent: Color {
        isDark ? Color(red: 212/255, green: 163/255, blue: 89/255)
               : Color(red: 166/255, green: 117/255, blue: 39/255)
    }

    var body: some View {
        ZStack {
            canvas.ignoresSafeArea()
            VStack(alignment: .leading, spacing: 20) {
                HStack(spacing: 4) {
                    Capsule().fill(textPrimary).frame(width: 6, height: 16)
                    Capsule().fill(accent).frame(width: 6, height: 32)
                    Capsule().fill(textPrimary).frame(width: 6, height: 24)
                    Capsule().fill(textPrimary).frame(width: 6, height: 16)
                }
                Text("Harmonic Bars")
                    .font(.system(size: 26, weight: .medium))
                    .foregroundColor(textPrimary)
                Text("v0.2.0 • Mode \(isGlass ? "Glass" : "Classic") • Tema \(isDark ? "Gelap" : "Terang")")
                    .font(.system(size: 14))
                    .foregroundColor(textSecondary)
                HStack(spacing: 12) {
                    Button(isDark ? "Ganti Terang" : "Ganti Gelap") { isDark.toggle() }
                        .foregroundColor(accent)
                    Button(isGlass ? "Ganti Classic" : "Ganti Glass") { isGlass.toggle() }
                        .foregroundColor(textPrimary)
                }
                RoundedRectangle(cornerRadius: 16)
                    .fill(isGlass ? surface1.opacity(0.75) : surface1)
                    .frame(height: 120)
                    .overlay(
                        VStack(alignment: .leading, spacing: 6) {
                            Text("Harmonic Replay")
                                .font(.system(size: 15, weight: .medium))
                                .foregroundColor(textPrimary)
                            Text("Statistik lokal, streak harian, dan kartu bagikan siap disambungkan ke KMP core.")
                                .font(.system(size: 13))
                                .foregroundColor(textSecondary)
                        }
                        .padding(20),
                        alignment: .leading
                    )
                Spacer()
            }
            .padding(24)
        }
    }
}
