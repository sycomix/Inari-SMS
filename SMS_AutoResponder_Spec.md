# Android Native SMS Auto-Responder App Spec

## Overview
Selective AI-powered SMS auto-responder using an OpenAI-compatible chat completions API. User-configurable API, reply modes, whitelist, and preview with override.

## App Structure
- `ui.settings` – Settings screen and preferences
- `core.receiver` – `SmsReceiver` for `SMS_RECEIVED`
- `core.service` – Reply orchestration service / worker
- `data.store` – Room DB for settings, deferred threads/contacts, whitelist
- `ai.client` – OpenAI-compatible HTTP client
- `detection.driving` – Driving detection helper
- `detection.dnd` – Do Not Disturb detection helper
- `util.crypto` – EncryptedSharedPreferences for API key
- `util.whitelist` – Whitelist manager

## Permissions
- `android.permission.RECEIVE_SMS`
- `android.permission.SEND_SMS`
- `android.permission.READ_CONTACTS` (optional for contact names)
- `android.permission.ACTIVITY_RECOGNITION` (driving)
- `android.permission.ACCESS_NOTIFICATION_POLICY` (DND read)
- Notification Listener for preview

## Settings Screen
**API Configuration**
- API URL (custom endpoint)
- API Key (encrypted storage)
- Model name
- Validate on save: test call to `/chat/completions` with simple prompt; show success/error.

**Modes**
- Driving mode toggle
- Do Not Disturb mode toggle
- Core deferred mode toggle

**Deferred**
- List of deferred threads (threadId) and contacts (contactId / number)
- Add/remove via UI.

**Whitelist**
- List of phone numbers / contacts. Whitelisted senders never get AI replies.

Store settings locally; encrypt API key via EncryptedSharedPreferences.

## Reply Logic
Priority: Whitelist > Driving/DND > Deferred

1. On `SMS_RECEIVED`, extract sender, threadId, body.
2. If sender in whitelist → deliver normally, no auto-reply.
3. If Driving mode enabled and driving active → auto-reply to all incoming.
4. Else if DND mode enabled and DND active → auto-reply to all incoming.
5. Else if Core deferred mode enabled and thread/contact is deferred → auto-reply.
6. Else → no auto-reply.

Show quick reply preview notification with confidence and user override: Send / Edit / Cancel.

## Background Receiver / Service
- `SmsReceiver` listens to `SMS_RECEIVED`, forwards to `ReplyOrchestrator`.
- `ReplyOrchestrator` checks whitelist, modes, deferred.
- Calls `AiClient` to generate reply.
- Shows preview notification; on user confirm or auto-send, uses `SmsManager` to send reply.

## AI Call Helper
- OpenAI-compatible POST to custom URL.
- Body: `{ "model": "<model>", "messages": [{ "role": "user", "content": "<prompt>" }] }`
- Headers: `Authorization: Bearer <apiKey>`, `Content-Type: application/json`
- Response: `choices[0].message.content`
- Timeout 15s, retry once.
- Prompt template: `Sender: <name/number>\nMessage: <body>\nReply short, polite, in user's language.`
- Confidence heuristic: based on response length and token count.

## Whitelist Manager
- Room table `whitelist_entries` with normalized E.164 number and optional contactId.
- Lookup by normalized number.
- UI add/remove in settings.
- Overrides all modes.

## Detection Helpers
**Driving**
- `ActivityRecognitionClient` for `IN_VEHICLE` or Car mode broadcast `ACTION_DOCK_EVENT`.
- Exposes `isActive(): Boolean`.

**Do Not Disturb**
- `NotificationManager.getCurrentInterruptionFilter() == INTERRUPTION_FILTER_NONE` or DND policy.
- Exposes `isActive(): Boolean`.

Both helpers respect settings toggles.

## Privacy
- No message history sent unless reply is triggered.
- API key encrypted at rest.
- Minimal permissions.

## UX Notes
- Simple, direct UX.
- Preview notification with confidence and override.
- No needless complications.
