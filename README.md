# Alaina AI

A Bengali-first Android family companion app.

## Current features
- Child learning area with parent-confirmation before opening external resources.
- External learning destinations: YouTube Kids, British Council LearnEnglish Kids, NASA Climate Kids, and Khan Academy Kids.
- Eight Bengali educational stories.
- Online family assistant using an OpenAI-compatible HTTPS chat-completions endpoint. The user supplies their own API endpoint, model and API key in parent settings; the key is encrypted at rest with Android Keystore.
- Offline keyword-based Bengali help for common topics. This is a limited fallback, not an on-device large language model.

## Build
GitHub Actions builds the debug APK on pushes to main. The artifact is for installation/testing, not a signed production release.

## Limitations
- External child resources are not fully curated or screened by this app. A parent must supervise and use the external service's child-safety settings.
- Online AI requires internet, a compatible API provider and the user's own API key; provider usage may cost money.
- No full parental PIN/time-limit/content allowlist is implemented yet.
- No production signing keystore is configured.
- A successful CI build does not replace installation and runtime testing on a physical Android phone.
