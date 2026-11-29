//
//  AddressPicker.swift
//  KHERJA
//
//  Pickup / destination chooser for the passenger home screen: saved places first, current location
//  (pickup only), then Apple Maps search. Not compiled in this environment.
//

import CoreLocation
import MapKit
import SwiftUI
import UIKit

struct AddressPickerSheet: View {
    @EnvironmentObject var store: AppState
    @Environment(\.dismiss) private var dismiss
    @ObservedObject private var location = LocationService.shared
    let title: String
    let allowCurrentLocation: Bool
    let onSelect: (_ label: String, _ coordinate: CLLocationCoordinate2D) -> Void

    @State private var query = ""
    @State private var results: [MKMapItem] = []
    @State private var saved: [SavedPlace] = []
    @State private var savedLoading = true
    @State private var savedError: String?
    @State private var searching = false
    @State private var errorText: String?
    @State private var searchTask: Task<Void, Never>?

    var body: some View {
        VStack(spacing: 0) {
            HStack {
                BackCircleButton { dismiss() }
                Text(title).font(.system(size: 22, weight: .bold)).foregroundStyle(KJ.ink)
                Spacer()
            }
            .padding(.horizontal, 20).padding(.top, 12)

            HStack(spacing: 8) {
                Image(systemName: "magnifyingglass").foregroundStyle(KJ.muted)
                TextField(store.l("search_address"), text: $query)
                    .submitLabel(.search)
                    .onChange(of: query) { _, _ in scheduleSearch() }
                if !query.isEmpty {
                    Button { query = ""; results = [] } label: { Image(systemName: "xmark.circle.fill").foregroundStyle(KJ.muted) }
                }
            }
            .padding(14)
            .background(RoundedRectangle(cornerRadius: KJ.Radius.button, style: .continuous).fill(.white))
            .padding(.horizontal, 20).padding(.vertical, 12)

            ScrollView {
                VStack(spacing: 0) {
                    if let errorText {
                        Text(errorText).font(.system(size: 13, weight: .bold)).foregroundStyle(KJ.danger).padding(.bottom, 8)
                    }
                    if allowCurrentLocation && (location.authorization == .denied || location.authorization == .restricted) {
                        VStack(alignment: .leading, spacing: 8) {
                            Text(store.language == .ar ? "إذن الموقع مرفوض. يمكنك اختيار العنوان يدوياً أو تفعيل الموقع من إعدادات الهاتف." : "L’accès à la localisation est refusé. Choisissez une adresse manuellement ou autorisez la localisation dans les réglages.")
                                .font(.system(size: 12, weight: .semibold)).foregroundStyle(KJ.danger)
                            Button {
                                if let url = URL(string: UIApplication.openSettingsURLString) { UIApplication.shared.open(url) }
                            } label: {
                                Label(store.language == .ar ? "فتح إعدادات الموقع" : "Ouvrir les réglages", systemImage: "gear")
                            }
                            .font(.system(size: 12, weight: .bold))
                        }
                        .padding(12).frame(maxWidth: .infinity, alignment: .leading)
                        .background(KJ.danger.opacity(0.07), in: RoundedRectangle(cornerRadius: 12))
                        .padding(.bottom, 10)
                    }
                    if savedLoading { ProgressView().tint(KJ.blue).padding(.bottom, 8) }
                    if let savedError { Text(savedError).font(.system(size: 12, weight: .semibold)).foregroundStyle(KJ.danger).padding(.bottom, 8) }
                    if allowCurrentLocation && query.trimmingCharacters(in: .whitespaces).count < 3 {
                        row(icon: "location.fill", title: store.l("use_my_location"), subtitle: nil) { Task { await useCurrentLocation() } }
                    }
                    if query.trimmingCharacters(in: .whitespaces).count < 3 {
                        ForEach(saved) { p in
                            row(icon: icon(p.kind), title: p.label, subtitle: p.address) {
                                onSelect(p.address, CLLocationCoordinate2D(latitude: p.lat, longitude: p.lng)); dismiss()
                            }
                        }
                    }
                    if searching { PulsingDots().padding(.top, 16) }
                    ForEach(results.indices, id: \.self) { i in
                        let item = results[i]
                        row(icon: "mappin.circle.fill", title: item.name ?? "", subtitle: item.placemark.title) {
                            let label = [item.name, item.placemark.locality].compactMap { $0 }.joined(separator: ", ")
                            onSelect(label, item.placemark.coordinate); dismiss()
                        }
                    }
                    if !searching && results.isEmpty && query.trimmingCharacters(in: .whitespaces).count >= 3 && errorText == nil {
                        Text(store.l("no_results")).font(.system(size: 14)).foregroundStyle(KJ.muted).padding(.top, 24)
                    }
                }
                .padding(.horizontal, 20)
            }
        }
        .background(KJ.canvasGradient.ignoresSafeArea())
        .task {
            savedLoading = true
            do {
                saved = try await SupabaseService.shared.savedPlaces()
                savedError = nil
            } catch {
                savedError = store.serverErrorMessage(error)
            }
            savedLoading = false
        }
    }

    private func icon(_ kind: String) -> String {
        switch kind { case "home": return "house.fill"; case "work": return "briefcase.fill"; default: return "star.fill" }
    }

    private func row(icon: String, title: String, subtitle: String?, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 12) {
                Image(systemName: icon).foregroundStyle(KJ.blue).frame(width: 38, height: 38).background(Circle().fill(KJ.softBlue))
                VStack(alignment: .leading, spacing: 2) {
                    Text(title).font(.system(size: 15, weight: .bold)).foregroundStyle(KJ.ink)
                    if let subtitle, !subtitle.isEmpty {
                        Text(subtitle).font(.system(size: 12)).foregroundStyle(KJ.muted).lineLimit(1)
                    }
                }
                Spacer()
            }
            .padding(.vertical, 8).contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }

    private func scheduleSearch() {
        searchTask?.cancel()
        let q = query.trimmingCharacters(in: .whitespacesAndNewlines)
        guard q.count >= 3 else { results = []; searching = false; return }
        searchTask = Task {
            try? await Task.sleep(nanoseconds: 350_000_000)
            if Task.isCancelled { return }
            await search(q)
        }
    }

    private func search(_ q: String) async {
        searching = true; errorText = nil
        let req = MKLocalSearch.Request()
        req.naturalLanguageQuery = q
        let center = location.location?.coordinate ?? CLLocationCoordinate2D(latitude: 36.7538, longitude: 3.0588)
        req.region = MKCoordinateRegion(center: center, span: MKCoordinateSpan(latitudeDelta: 0.6, longitudeDelta: 0.6))
        do {
            let resp = try await MKLocalSearch(request: req).start()
            if Task.isCancelled { return }
            results = Array(resp.mapItems.prefix(8))
        } catch {
            if !Task.isCancelled { errorText = store.l("error_generic"); results = [] }
        }
        searching = false
    }

    private func useCurrentLocation() async {
        errorText = nil
        if location.authorization == .denied || location.authorization == .restricted {
            errorText = store.language == .ar ? "إذن الموقع مرفوض. فعّله من إعدادات الهاتف أو اختر العنوان يدوياً." : "Localisation refusée. Autorisez-la dans les réglages ou choisissez l’adresse manuellement."
            return
        }
        location.requestPermission()
        location.refreshOnce()
        for _ in 0..<20 where location.location == nil { try? await Task.sleep(nanoseconds: 250_000_000) }
        guard let loc = location.location else { errorText = store.l("location_unavailable"); return }
        let label = await Geo.reverseGeocode(loc.coordinate)
        onSelect(label.isEmpty ? store.l("my_position") : label, loc.coordinate)
        dismiss()
    }
}
