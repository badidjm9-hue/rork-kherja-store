//
//  Theme.swift
//  KHERJA
//
//  KJ design language — Blue #075BFF, Burgundy #85003F, light lavender canvas.
//

import SwiftUI

enum KJ {
    static let blue = Color(hex: 0x075BFF)
    static let blueDeep = Color(hex: 0x0043C7)
    static let burgundy = Color(hex: 0x85003F)
    static let burgundyBright = Color(hex: 0xC4145A)
    static let ink = Color(hex: 0x0D1B4C)
    static let inkSoft = Color(hex: 0x3D4A73)
    static let muted = Color(hex: 0x7A8199)
    static let canvas = Color(hex: 0xF7F8FC)
    static let softBlue = Color(hex: 0xE9EEFB)
    static let softBlueMid = Color(hex: 0xDCE4F8)
    static let success = Color(hex: 0x12A150)
    static let successBg = Color(hex: 0xE3F6EB)
    static let danger = Color(hex: 0xE5484D)
    static let dangerBg = Color(hex: 0xFCE9EA)
    static let warning = Color(hex: 0xF0A52D)
    static let white = Color.white

    // Official design system: royal-blue actions are flat (no glossy gradient); burgundy is a
    // controlled accent. The names stay so every existing call site inherits the new look.
    static let buttonGradient = LinearGradient(colors: [blue, blue], startPoint: .top, endPoint: .bottom)
    static let burgundyGradient = LinearGradient(colors: [burgundy, burgundy], startPoint: .top, endPoint: .bottom)
    /// Very pale blue atmosphere fading into the light-gray canvas.
    static let canvasGradient = LinearGradient(
        colors: [Color(hex: 0xE9EFFD), Color(hex: 0xF3F6FD), canvas],
        startPoint: .top, endPoint: .bottom
    )

    // MARK: Tokens
    enum Radius {
        static let control: CGFloat = 14   // inputs, chips
        static let button: CGFloat = 16
        static let card: CGFloat = 18
        static let sheet: CGFloat = 24
    }
    enum Size {
        static let buttonHeight: CGFloat = 52
        static let inputHeight: CGFloat = 52
        static let icon: CGFloat = 20      // small, refined icons
        static let screenPadding: CGFloat = 20
    }
    enum Space {
        static let xs: CGFloat = 4
        static let sm: CGFloat = 8
        static let md: CGFloat = 12
        static let lg: CGFloat = 16
        static let xl: CGFloat = 24
    }
    enum Shadow {
        static let color = Color(hex: 0x0D1B4C).opacity(0.06)
        static let radius: CGFloat = 12
        static let y: CGFloat = 4
    }
}

extension Color {
    init(hex: UInt32) {
        self.init(
            .sRGB,
            red: Double((hex >> 16) & 0xFF) / 255,
            green: Double((hex >> 8) & 0xFF) / 255,
            blue: Double(hex & 0xFF) / 255,
            opacity: 1
        )
    }
}

// MARK: - Logo

struct KJLogo: View {
    var height: CGFloat = 88

    var body: some View {
        Image("kj_logo")
            .resizable()
            .scaledToFit()
            .frame(height: height)
            .accessibilityLabel("KHERJA")
    }
}

// MARK: - Atmosphere (replaces the saturated corner circles)

/// Soft pale-blue atmospheric wash at the top of a screen. Kept under the old `CornerBlobs`
/// name so existing call sites adopt the new direction without behaviour changes.
struct CornerBlobs: View {
    var showBurgundy = true

    var body: some View {
        LinearGradient(
            colors: [Color(hex: 0xDCE6FF).opacity(0.85), Color(hex: 0xEEF2FE).opacity(0.5), Color.white.opacity(0)],
            startPoint: .top, endPoint: .bottom
        )
        .allowsHitTesting(false)
        .ignoresSafeArea(edges: .top)
    }
}

// MARK: - Card + button styles

struct KJCard: ViewModifier {
    var padding: CGFloat = 16

    func body(content: Content) -> some View {
        content
            .padding(padding)
            .background(
                RoundedRectangle(cornerRadius: KJ.Radius.card, style: .continuous)
                    .fill(.white)
                    .shadow(color: KJ.Shadow.color, radius: KJ.Shadow.radius, x: 0, y: KJ.Shadow.y)
            )
    }
}

extension View {
    func kjCard(padding: CGFloat = 16) -> some View {
        modifier(KJCard(padding: padding))
    }
}

struct KJButtonStyle: ButtonStyle {
    var gradient: LinearGradient = KJ.buttonGradient
    var pressedScale: CGFloat = 0.97
    var shadowColor: Color = KJ.blue

    func makeBody(configuration: Configuration) -> some View {
        KJButtonBody(
            label: configuration.label
                .font(.system(size: 17, weight: .semibold))
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity)
                .frame(height: KJ.Size.buttonHeight)
                .background(RoundedRectangle(cornerRadius: KJ.Radius.button, style: .continuous).fill(gradient)),
            isPressed: configuration.isPressed,
            pressedScale: pressedScale,
            shadowColor: shadowColor,
            highlight: .white
        )
    }
}

struct GhostButtonStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        KJButtonBody(
            label: configuration.label
                .font(.system(size: 17, weight: .semibold))
                .foregroundStyle(KJ.blue)
                .frame(maxWidth: .infinity)
                .frame(height: KJ.Size.buttonHeight)
                .background(
                    RoundedRectangle(cornerRadius: KJ.Radius.button, style: .continuous)
                        .fill(.white)
                        .overlay(RoundedRectangle(cornerRadius: KJ.Radius.button, style: .continuous).strokeBorder(KJ.blue.opacity(0.30), lineWidth: 1))
                ),
            isPressed: configuration.isPressed,
            pressedScale: 0.97,
            shadowColor: .clear,
            highlight: KJ.blue
        )
    }
}

/// Shared interaction layer: scale, light highlight, disabled fade and a soft haptic on press.
private struct KJButtonBody<Label: View>: View {
    let label: Label
    let isPressed: Bool
    let pressedScale: CGFloat
    let shadowColor: Color
    let highlight: Color

    @Environment(\.isEnabled) private var isEnabled
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    var body: some View {
        label
            .overlay(RoundedRectangle(cornerRadius: KJ.Radius.button, style: .continuous).fill(highlight.opacity(isPressed ? 0.12 : 0)).allowsHitTesting(false))
            .shadow(color: shadowColor.opacity(isEnabled ? (isPressed ? 0.10 : 0.18) : 0), radius: isPressed ? 4 : 8, x: 0, y: isPressed ? 2 : 4)
            .opacity(isEnabled ? 1 : 0.55)
            .scaleEffect(isPressed && !reduceMotion ? pressedScale : 1)
            .animation(.spring(response: 0.3, dampingFraction: 0.7), value: isPressed)
            .animation(.easeInOut(duration: 0.22), value: isEnabled)
            .sensoryFeedback(.impact(weight: .light), trigger: isPressed) { _, pressed in pressed }
    }
}

// MARK: - Form field

extension View {
    /// Standard KJ text field: 52 pt high, control radius, hairline border.
    func kjField() -> some View {
        self
            .padding(.horizontal, KJ.Space.lg)
            .padding(.vertical, KJ.Space.md)
            .frame(minHeight: KJ.Size.inputHeight)
            .background(RoundedRectangle(cornerRadius: KJ.Radius.control, style: .continuous).fill(.white))
            .overlay(RoundedRectangle(cornerRadius: KJ.Radius.control, style: .continuous).strokeBorder(KJ.softBlueMid, lineWidth: 1))
    }
}

// MARK: - Formatting

enum KJFormat {
    static func dzd(_ amount: Int) -> String {
        return "\(group(amount)) DA"
    }

    static func group(_ n: Int) -> String {
        let s = String(abs(n))
        var out = ""
        for (i, ch) in s.enumerated() {
            if i > 0 && (s.count - i) % 3 == 0 { out += " " }
            out.append(ch)
        }
        return n < 0 ? "-" + out : out
    }
}


// MARK: - Empty state (shared; small refined icon in a soft circle)

struct KJEmptyState: View {
    let icon: String
    let title: String
    var hint: String? = nil

    var body: some View {
        VStack(spacing: 8) {
            Image(systemName: icon)
                .font(.system(size: 24, weight: .medium))
                .foregroundStyle(KJ.blue)
                .frame(width: 64, height: 64)
                .background(Circle().fill(KJ.softBlue))
            Text(title)
                .font(.system(size: 17, weight: .semibold))
                .foregroundStyle(KJ.ink)
            if let hint {
                Text(hint)
                    .font(.system(size: 14, weight: .regular))
                    .foregroundStyle(KJ.muted)
                    .multilineTextAlignment(.center)
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 40)
        .padding(.horizontal, 24)
        .accessibilityElement(children: .combine)
    }
}
