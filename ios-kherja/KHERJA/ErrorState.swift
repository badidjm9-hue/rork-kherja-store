//
//  ErrorState.swift
//  KHERJA
//
//  Cause-specific error keys and the shared failure / recovery views.
//

import Foundation
import SwiftUI

enum KJErrorKeys {
    /// Connectivity failures raised by URLSession (directly or wrapped).
    static func transport(_ error: Error) -> String? {
        if let auth = error as? AuthServiceError, auth == .network { return "err_network" }
        let ns = error as NSError
        guard ns.domain == NSURLErrorDomain else {
            if let inner = ns.userInfo[NSUnderlyingErrorKey] as? Error { return transport(inner) }
            return nil
        }
        switch URLError.Code(rawValue: ns.code) {
        case .timedOut: return "err_timeout"
        case .cancelled: return nil
        default: return "err_network"
        }
    }

    /// `businessKey` is the key matched from the server message; it wins unless generic.
    static func classify(_ error: Error, businessKey: String) -> String {
        if let key = transport(error) { return key }
        let text = "\(error)".lowercased()
        if text.contains("jwt expired") { return "err_session" }
        if businessKey != "error_generic" { return businessKey }
        if text.contains("payload too large") { return "err_upload_too_large" }
        return businessKey
    }
}

/// Full-area failure state: what happened and how to recover.
struct KJErrorState: View {
    let title: String
    let message: String
    let retryLabel: String
    let onRetry: () -> Void

    var body: some View {
        VStack(spacing: 8) {
            Image(systemName: "exclamationmark.triangle")
                .font(.system(size: 24, weight: .medium))
                .foregroundStyle(KJ.danger)
                .frame(width: 64, height: 64)
                .background(Circle().fill(KJ.dangerBg))
                .accessibilityHidden(true)
            Text(title)
                .font(.system(size: 17, weight: .semibold))
                .foregroundStyle(KJ.ink)
            Text(message)
                .font(.system(size: 14))
                .foregroundStyle(KJ.muted)
                .multilineTextAlignment(.center)
            Button(retryLabel, action: onRetry)
                .buttonStyle(GhostButtonStyle())
                .padding(.top, 8)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 32)
        .padding(.horizontal, 24)
    }
}

/// Inline failure banner for screens that still have content to show.
struct KJErrorBanner: View {
    let message: String
    var retryLabel: String? = nil
    var onRetry: (() -> Void)? = nil

    var body: some View {
        HStack(spacing: 8) {
            Image(systemName: "exclamationmark.circle")
                .foregroundStyle(KJ.danger)
                .accessibilityHidden(true)
            Text(message)
                .font(.system(size: 14, weight: .semibold))
                .foregroundStyle(KJ.danger)
                .frame(maxWidth: .infinity, alignment: .leading)
            if let retryLabel, let onRetry {
                Button(retryLabel, action: onRetry)
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(KJ.blue)
                    .frame(minHeight: 44)
            }
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 4)
        .frame(minHeight: 44)
        .background(RoundedRectangle(cornerRadius: KJ.Radius.control, style: .continuous).fill(KJ.dangerBg))
    }
}
