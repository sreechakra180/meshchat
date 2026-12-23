# Architecture: MeshChat

## Overview

When networks fail, for example in a disaster, normal chat apps stop working. Nearby phones could still pass messages on. The start of a messenger for nearby phones without internet, with working message encryption.

## Diagram

```mermaid
flowchart LR
  n0["Screens<br/><small>Devices and chat</small>"]
  n1["Mesh service<br/><small>Runs in background</small>"]
  n2["Mesh controller<br/><small>To be written</small>"]
  n3["Crypto manager<br/><small>Tested on a computer</small>"]
  n4["Room database<br/><small>Saved messages</small>"]
  n0 --> n1
  n1 --> n2
  n1 --> n3
  n2 --> n4
  n3 --> n4
```

## Components

| Component | Location | Responsibility |
|---|---|---|
| Mesh controller | `app/src/main/java/com/example/meshchat/bluetooth/BluetoothMeshController.kt` | Bluetooth part, not finished |
| Encryption | `app/src/main/java/com/example/meshchat/crypto/CryptoManager.kt` | Seals and opens messages |
| Keys | `app/src/main/java/com/example/meshchat/crypto/KeyManager.kt` | Own key pair and keys of known people |
| Key storage | `app/src/main/java/com/example/meshchat/crypto/AndroidSecretStore.kt` | Android Keystore, not tested on a phone |
| Tests | `app/src/test/java/com/example/meshchat/EncryptionTest.kt` | Normal use and attacks |
| Test runner | `check_encryption.py` | Runs the tests without the Android SDK |
| Database | `app/src/main/java/com/example/meshchat/database/MessageDatabase.kt` | Room setup |
| Message | `app/src/main/java/com/example/meshchat/model/MeshMessage.kt` | Message format |
| Chat screen | `app/src/main/java/com/example/meshchat/ui/ChatActivity.kt` | Interface |

## Data flow

1. Write a message
2. Encrypt it (written and tested, not connected to the screens yet)
3. Send it to nearby phones (planned)
4. Phones forward it (planned)
5. Save it in the local database

## Key design decisions

- Room keeps history without internet
- Transport, encryption and storage are separate classes
- P-256 key agreement, HKDF-SHA256 and AES-256-GCM: standard methods that Android already includes
- A device ID is a fingerprint of the public key, so an ID cannot be used with another key
- Relays may change only the hop counters and the status

## Limitations and current status

**Status:** Partial - encryption works and is tested; Bluetooth is not written

- Bluetooth sending is not written
- The encryption is not connected to the app yet, because nothing sends messages
- If someone steals the receiver's private key, they can read old messages too
- Relays see who writes to whom, when, and how long a message is
- The receiver must ignore a message ID that it already has, or an old message can be sent again
- The encryption has had no outside security review
- The app was not built here: no Android SDK. Key storage was only checked for type errors
- Three build problems remain: the module's build.gradle is in app/src instead of app, the manifest names classes in packages that do not exist, and the Parcelize plugin is missing
