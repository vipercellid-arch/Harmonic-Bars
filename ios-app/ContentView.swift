import SwiftUI

struct ContentView: View {
    private let oledBase = Color(red: 10/255, green: 10/255, blue: 12/255)
    private let slate1 = Color(red: 25/255, green: 27/255, blue: 31/255)
    private let warmIvory = Color(red: 242/255, green: 239/255, blue: 233/255)
    private let mutedAsh = Color(red: 156/255, green: 163/255, blue: 175/255)
    private let studioAmber = Color(red: 212/255, green: 163/255, blue: 89/255)

    var body: some View {
        ZStack {
            oledBase.ignoresSafeArea()
            VStack(alignment: .leading, spacing: 20) {
                HStack(spacing: 4) {
                    Capsule().fill(warmIvory).frame(width: 6, height: 16)
                    Capsule().fill(studioAmber).frame(width: 6, height: 32)
                    Capsule().fill(warmIvory).frame(width: 6, height: 24)
                    Capsule().fill(warmIvory).frame(width: 6, height: 16)
                }
                VStack(alignment: .leading, spacing: 6) {
                    Text("Harmonic Bars")
                        .font(.system(size: 26, weight: .medium))
                        .foregroundColor(warmIvory)
                    Text("iOS shell v0.1.0 siap dihubungkan ke KMP core dan AVAudioEngine.")
                        .font(.system(size: 14))
                        .foregroundColor(mutedAsh)
                }
                RoundedRectangle(cornerRadius: 14)
                    .fill(slate1)
                    .frame(height: 112)
                    .overlay(
                        VStack(alignment: .leading, spacing: 6) {
                            Text("Status Adapter")
                                .font(.system(size: 15, weight: .medium))
                                .foregroundColor(warmIvory)
                            Text("AVAudioSession & Dynamic Island disiapkan untuk tahap v0.2.0.")
                                .font(.system(size: 13))
                                .foregroundColor(mutedAsh)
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
