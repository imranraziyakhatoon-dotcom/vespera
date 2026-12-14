# Vespera

A Kotlin + Jetpack Compose personal-use starter app. Package: `com.imranalam.vespera`.

## Build APK without Android Studio
1. Upload this project to a GitHub repository.
2. Open **Actions** and run **Build APK** (or push to `main`/`master`).
3. Download the `Vespera-debug-apk` artifact from the completed workflow.

## Telegram configuration
Edit `app/src/main/java/com/imranalam/vespera/TelegramConfig.kt`:
- Line 9: replace `PASTE_BOT_TOKEN_HERE` with the BotFather token.
- Line 11: replace `PASTE_ADMIN_CHAT_ID_HERE` with your numeric admin chat ID.

Never commit a real token to a public repository. Anyone who obtains the APK can extract a token embedded in it. Revoke exposed tokens through BotFather.

## Important Telegram-only limitations
This project intentionally uses only the Telegram Bot API; it does not add Firebase, Cloudflare, or another server.
- A recipient must open the bot and press Start before the bot can message them. Obtain each person's numeric Telegram chat ID through your bot's `/start` onboarding (or a trusted private setup).
- Search is manual: enter the friend's Vespera username and Telegram chat ID. The Bot API does not offer an endpoint to search all historical bot users or read old chat history.
- The Bot API is not a multi-user message database. `getUpdates` has one shared update queue; several phones polling it can consume each other's updates. This starter does not implement reliable multi-device inbox synchronization or offline queue delivery.
- Sending a Telegram message directly to a recipient works after that recipient has started the bot. Telegram itself can show its normal notification.
- Local chat cache is device-local and is cleared on uninstall. The current starter does not restore accounts after reinstall.
- Online/offline presence, secure account registration, media relay, camera capture, filters, push notification integration inside Vespera, and message synchronization are not implemented in this starter UI.

## Privacy
The sample sign-in is a local profile selector, not secure server-side authentication. Do not reuse important passwords. Do not store real account passwords in Telegram messages or public repositories. This starter stores a local credential marker only to keep the prototype flow simple; replace it with proper salted password hashing before wider use.

## Build settings
AGP 8.5.2, Kotlin 1.9.24, Compose compiler 1.5.14, Compose BOM 2024.06.00, Gradle 8.7, Java 17, compile/target SDK 34, min SDK 26.
