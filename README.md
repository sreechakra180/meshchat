# MeshChat

The start of a messenger for nearby phones without internet, with working message encryption.

<!-- demo:start -->
[![Watch the demo of MeshChat](https://sreechakra180.github.io/project-videos/meshchat/thumb.jpg)](https://sreechakra180.github.io/project-videos/meshchat/)

**[Watch the video](https://sreechakra180.github.io/project-videos/meshchat/)** (3:08, AI voice) · [Google Drive](https://drive.google.com/file/d/1BOs5zIfVUMQXRxO5cAesxHpGJFMLf-ax/view) · **[MP4 file](https://sreechakra180.github.io/project-videos/meshchat/video.mp4)** · [Architecture](./ARCHITECTURE.md) · [Narration script](./DEMO_SCRIPT.md)

**Status:** Partial - encryption works and is tested; Bluetooth is not written
<!-- demo:end -->

## The problem

When networks fail, for example in a disaster, normal chat apps stop working. Nearby phones could still pass messages on.

## What it does

- Screens for devices and chats
- Message format with sender and hops
- Local message database
- End-to-end encryption, tested on a computer
- Safety number to compare with the other person

## How it works

```mermaid
flowchart LR
    n00["Screens<br/>Devices and chat"]
    n10["Mesh service<br/>Runs in background"]
    n20["Mesh controller<br/>To be written"]
    n21["Crypto manager<br/>Tested on a computer"]
    n30["Room database<br/>Saved messages"]
    n00 --> n10
    n10 --> n20
    n10 --> n21
    n20 --> n30
    n21 --> n30
```

| Part | Where | What it does |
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

## Design decisions

- Room keeps history without internet
- Transport, encryption and storage are separate classes
- P-256 key agreement, HKDF-SHA256 and AES-256-GCM: standard methods that Android already includes
- A device ID is a fingerprint of the public key, so an ID cannot be used with another key
- Relays may change only the hop counters and the status

## Run it

```
python check_encryption.py   # encryption tests, no phone needed
```

## Built with

Kotlin, Android, Room, Bluetooth LE, Coroutines

## Known limits

- Bluetooth sending is not written
- The encryption is not connected to the app yet, because nothing sends messages
- If someone steals the receiver's private key, they can read old messages too
- Relays see who writes to whom, when, and how long a message is
- The receiver must ignore a message ID that it already has, or an old message can be sent again
- The encryption has had no outside security review
- The app was not built here: no Android SDK. Key storage was only checked for type errors
- Three build problems remain: the module's build.gradle is in app/src instead of app, the manifest names classes in packages that do not exist, and the Parcelize plugin is missing
