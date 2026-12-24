# Alaina AI

A Bengali-first Android family companion app.

## Current features
- Child learning area with parent-confirmation before opening external resources.
- External learning destinations: YouTube Kids, British Council LearnEnglish Kids, NASA Climate Kids, and Khan Academy Kids.
- Eight Bengali educational stories.
- Online family assistant with a guided Google AI Studio / Gemini API-key setup and OpenAI-compatible HTTPS chat-completions endpoint. The user must create and paste their own key; it is encrypted at rest with Android Keystore.
- On-device offline AI powered by LiteRT-LM with an optional user-triggered Qwen3 0.6B INT4 model download (approximately 329 MiB); model is stored in app-private storage and is not bundled in the APK.
- Limited keyword-based Bengali fallback remains available before the model is downloaded.

## Build
GitHub Actions builds the debug APK on pushes to main. The artifact is for installation/testing, not a signed production release.

## Limitations
- External child resources are not fully curated or screened by this app. A parent must supervise and use the external service's child-safety settings.
- Online AI requires internet and a user-created API key. Google AI Studio may offer limited free usage; quotas, eligibility and pricing can change under Google's terms.
- No full parental PIN/time-limit/content allowlist is implemented yet.
- No production signing keystore is configured.
- A successful CI build does not replace installation and runtime testing on a physical Android phone.
