# JARVIS phone commands starter (v1.2)

## Supported voice commands (Hindi/English; speech recognition varies by device)
- Calls: `Papa ko call karo` (asks Contacts permission first), or `Call 9876543210`. JARVIS asks confirmation, then opens the phone dialer. User must tap Call.
- Apps: `Open YouTube`, `WhatsApp kholo`, `Open Chrome`.
- Camera: `Camera kholo` (confirmation first).
- Maps: `Open Maps Jaipur`, `Jaipur ka rasta dikhao`.
- Alarm: `7 baje alarm lagao` (opens Android alarm creation screen).
- Settings: `Settings kholo`, `Wi-Fi settings`, `Bluetooth settings`.
- Web search: `Google par weather search karo`.
- SMS: `SMS 9876543210` (opens compose screen; user writes/sends).
- Time/date/help: `time`, `समय`, `तारीख`, `मदद`.

## Safety and platform limits
- Sensitive actions ask for voice confirmation.
- Calls use ACTION_DIAL: JARVIS does not place calls automatically. The user taps the call button.
- SMS opens the compose screen; it does not send automatically.
- Android may show app chooser/permission prompts. Apps must already be installed to launch.
- This is an Android Studio source project, NOT a compiled APK.
- Android speech input, language support, and TTS voice quality depend on device services and installed language/voice packs.
- This is not literally every phone command. Some controls (e.g. ending calls, toggling protected system settings, always-on wake word) are restricted by Android or require special permissions/default roles.
- ChatGPT-level open-ended intelligence requires a secure backend/API integration. Never embed a private API key in the APK.
