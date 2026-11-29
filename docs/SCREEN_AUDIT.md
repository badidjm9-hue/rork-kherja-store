# Screen audit — phase 3

No screen is confirmed as matching the visual reference: the reference images are not in the repository, and nothing was rendered.
"Not individually reviewed" means the screen still needs that review.
Screen lists come from source declarations; sub-views declared inside a screen (driver active ride on Android, status gates, dialogs) are not listed separately.

## iOS (36)

| Screen | File | This phase |
|---|---|---|
| SplashView | SplashIntro | unchanged (approved) |
| WelcomeView | WelcomeView | unchanged (approved) |
| RootView | RootView | session-expiry notice |
| LanguageSelectView | OnboardingViews | file touched by automated style pass or unchanged; not individually reviewed |
| RoleSelectView | OnboardingViews | file touched by automated style pass or unchanged; not individually reviewed |
| PhoneEntryView | OnboardingViews | file touched by automated style pass or unchanged; not individually reviewed |
| OtpVerifyView | OnboardingViews | file touched by automated style pass or unchanged; not individually reviewed |
| AuthView | AuthViews | file touched by automated style pass or unchanged; not individually reviewed |
| ForgotPasswordView | AuthViews | file touched by automated style pass or unchanged; not individually reviewed |
| LinkPhoneView | AuthViews | file touched by automated style pass or unchanged; not individually reviewed |
| CompleteProfileView | RootView | file touched by automated style pass or unchanged; not individually reviewed |
| PassengerMainView | PassengerMainView | file touched by automated style pass or unchanged; not individually reviewed |
| PassengerHomeView | PassengerHomeView | file touched by automated style pass or unchanged; not individually reviewed |
| AddressPickerSheet | AddressPicker | file touched by automated style pass or unchanged; not individually reviewed |
| NegotiationView | NegotiationView | error / recovery states changed |
| RideTrackingView | RideTrackingView | error / recovery states changed |
| RatingSheet | RideTrackingView | error / recovery states changed |
| DeliveryView | DeliveryView | error / recovery states changed, form fields, currency |
| HistoryView | HistoryView | error / recovery states changed |
| RideDetailView | HistoryView | file touched by automated style pass or unchanged; not individually reviewed |
| WalletView | WalletView | error / recovery states changed |
| DriverMainView | DriverViews | file touched by automated style pass or unchanged; not individually reviewed |
| DriverStatusView | DriverViews | file touched by automated style pass or unchanged; not individually reviewed |
| DriverHomeView | DriverViews | error / recovery states changed |
| DriverOfferSheet | DriverViews | file touched by automated style pass or unchanged; not individually reviewed |
| DriverActiveRideView | DriverViews | file touched by automated style pass or unchanged; not individually reviewed |
| DriverRidesView | DriverViews | file touched by automated style pass or unchanged; not individually reviewed |
| DriverProfileView | DriverViews | file touched by automated style pass or unchanged; not individually reviewed |
| SettingsView | SettingsView | file touched by automated style pass or unchanged; not individually reviewed |
| SettingsInfoView | SettingsView | file touched by automated style pass or unchanged; not individually reviewed |
| SavedPlacesView | ExtrasViews | error / recovery states changed |
| AddPlaceView | ExtrasViews | file touched by automated style pass or unchanged; not individually reviewed |
| NotificationsView | ExtrasViews | error / recovery states changed |
| VehiclesView | ExtrasViews | error / recovery states changed |
| ReceiptView | ExtrasViews | file touched by automated style pass or unchanged; not individually reviewed |
| SupportView | ExtrasViews | file touched by automated style pass or unchanged; not individually reviewed |

## Android (29)

| Screen | File | This phase |
|---|---|---|
| SplashScreen | SplashIntro | unchanged (approved) |
| WelcomeScreen | Welcome | unchanged (approved) |
| OnboardingFlow | Onboarding | file touched by automated style pass or unchanged; not individually reviewed |
| LanguageStep | Onboarding | file touched by automated style pass or unchanged; not individually reviewed |
| RoleStep | Onboarding | file touched by automated style pass or unchanged; not individually reviewed |
| PhoneStep | Onboarding | file touched by automated style pass or unchanged; not individually reviewed |
| OtpStep | Onboarding | file touched by automated style pass or unchanged; not individually reviewed |
| CompleteProfileScreen | Onboarding | file touched by automated style pass or unchanged; not individually reviewed |
| AuthStep | AuthScreens | file touched by automated style pass or unchanged; not individually reviewed |
| ForgotStep | AuthScreens | file touched by automated style pass or unchanged; not individually reviewed |
| LinkPhoneScreen | AuthScreens | file touched by automated style pass or unchanged; not individually reviewed |
| PassengerHomeScreen | PassengerHome | file touched by automated style pass or unchanged; not individually reviewed |
| BookingScreen | PassengerHome | file touched by automated style pass or unchanged; not individually reviewed |
| RequestScreen | PassengerRide | file touched by automated style pass or unchanged; not individually reviewed |
| RideTrackingScreen | PassengerRide | file touched by automated style pass or unchanged; not individually reviewed |
| RatingScreen | PassengerRide | file touched by automated style pass or unchanged; not individually reviewed |
| DeliveryScreen | Delivery | error / recovery states changed, layout, buttons, localisation |
| HistoryScreen | Account | error / recovery states changed |
| WalletScreen | Account | error / recovery states changed |
| DriverHomeScreen | Driver | error / recovery states changed |
| OfferSheet | Driver | file touched by automated style pass or unchanged; not individually reviewed |
| SettingsScreen | Extras | file touched by automated style pass or unchanged; not individually reviewed |
| SavedPlacesScreen | Extras | error / recovery states changed |
| AddPlaceScreen | Extras | file touched by automated style pass or unchanged; not individually reviewed |
| NotificationsScreen | Extras | error / recovery states changed |
| VehiclesScreen | Extras | error / recovery states changed |
| VehicleForm | Extras | file touched by automated style pass or unchanged; not individually reviewed |
| ReceiptScreen | Extras | file touched by automated style pass or unchanged; not individually reviewed |
| SupportScreen | Support | file touched by automated style pass or unchanged; not individually reviewed |

## Admin (16)

| Screen | File | This phase |
|---|---|---|
| Login | pages/Login.tsx | not individually reviewed |
| Overview | pages/Overview.tsx | offline banner (layout); shared error block, if used, now names the cause and offers retry; no per-page visual review |
| LiveMap | pages/LiveMap.tsx | offline banner (layout); shared error block, if used, now names the cause and offers retry; no per-page visual review |
| Rides | pages/Rides.tsx | offline banner (layout); shared error block, if used, now names the cause and offers retry; no per-page visual review |
| Deliveries | pages/Deliveries.tsx | offline banner (layout); shared error block, if used, now names the cause and offers retry; no per-page visual review |
| Drivers | pages/Drivers.tsx | offline banner (layout); shared error block, if used, now names the cause and offers retry; no per-page visual review |
| Passengers | pages/Passengers.tsx | offline banner (layout); shared error block, if used, now names the cause and offers retry; no per-page visual review |
| Vehicles | pages/Vehicles.tsx | offline banner (layout); shared error block, if used, now names the cause and offers retry; no per-page visual review |
| Pricing | pages/Pricing.tsx | offline banner (layout); shared error block, if used, now names the cause and offers retry; no per-page visual review |
| Reports | pages/Reports.tsx | offline banner (layout); shared error block, if used, now names the cause and offers retry; no per-page visual review |
| Notifications | pages/Notifications.tsx | offline banner (layout); shared error block, if used, now names the cause and offers retry; no per-page visual review |
| Support | pages/Support.tsx | offline banner (layout); shared error block, if used, now names the cause and offers retry; no per-page visual review |
| Admins | pages/Admins.tsx | offline banner (layout); shared error block, if used, now names the cause and offers retry; no per-page visual review |
| Audit | pages/Audit.tsx | offline banner (layout); shared error block, if used, now names the cause and offers retry; no per-page visual review |
| Settings | pages/Settings.tsx | offline banner (layout); shared error block, if used, now names the cause and offers retry; no per-page visual review |
| NotFound | pages/NotFound.tsx | not individually reviewed |
