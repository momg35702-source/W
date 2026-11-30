# System Optimizer + Cleus Admin

Admin panel is gated by access key `password4321` (client-side). Both the app and the
panel sign in anonymously, so the shared `auth != null` DB rules cover every device.

## Setup
1. Firebase project -> Realtime Database (locked) -> enable.
2. Auth -> enable **Anonymous**.
3. Paste `firebase/database.rules.json` into Database Rules.
4. Save your `google-services.json` as `firebase/google-services.json.template`.
5. Fill `firebaseConfig` in `admin/index.html`.
6. Deploy: `cd firebase && firebase deploy --only hosting,database`.
