# MeshChat - Decentralized P2P Android Messenger

A decentralized, end-to-end encrypted local peer-to-peer (P2P) messaging application for Android using Bluetooth LE/Classic connections and local Room SQLite databases.

# Overview
Centralized communication networks fail during natural disasters, in remote locations, or under strict network blockades. Standard messaging apps require internet or cellular base stations. `MeshChat` addresses this by establishing a decentralized, local-only P2P communication network. Built natively for Android using Kotlin, it utilizes Bluetooth Classic and Low Energy (BLE) to advertise, discover, and route messages across peer devices. By combining mesh routing algorithms with end-to-end encryption, it provides secure communication without internet connectivity.

# Core Engineering Highlights
* **Bluetooth Mesh Controller**: Manages local RFCOMM channel loops, BLE advertisements, and background socket listening threads.
* **End-to-End Encryption (E2EE)**: Implements cryptographic key exchanges and message encrypt/decrypt pipelines using custom Key and Crypto managers.
* **Room SQL Database**: Uses Room library to log local message histories and peer device mappings with ACID compliance.
* **Android Service Integration**: Implements a persistent background service (`BluetoothMeshService`) to maintain network connections when the UI is inactive.
* **Interactive UI Views**: Multi-activity layouts managing peer lists, chat screens, and connection states.

# What Makes This Project Different
`MeshChat` operates without centralized servers. It implements a P2P routing protocol: when a node receives a message, it verifies the recipient key and propagates the packet across adjacent peers if needed. The local storage handles message states (sent, received, read) offline, and automatically synchronizes history when devices reconnect.

# System Architecture
```mermaid
graph TD
    UI[Chat / Peer Activities] --> |Message Actions| Service[Bluetooth Mesh Service]
    Service --> |Database Writes| Room[Room SQLite DB]
    Service --> |Raw Bytes| Crypto[Crypto Manager]
    Crypto --> |Encrypted Payload| BTController[Bluetooth Mesh Controller]
    BTController --> |Bluetooth RFCOMM / BLE| AdjacentPeer[Adjacent Peer Node]
```
* **UI Layer**: Native Android activities managing chats and list adapters.
* **Service Layer**: Background service coordinating encryption and socket queues.
* **Network Controller**: Manages low-level Bluetooth discovery, socket bindings, and data transfers.
* **Relational Storage**: Room database indexing messages and verified peer public keys.

# Tech Stack & Engineering Rationale
* **Kotlin (Android)** -> Native platform performance, thread safety, and modern SDK access.
* **Bluetooth Classic & LE** -> Standard, hardware-native P2P communication without internet.
* **Room Database (SQLite)** -> Lightweight local storage with relational query mapping.
* **Java Cryptography Architecture** -> High-performance AES/RSA cryptographic operations.

# Engineering Challenges Solved
* **Socket Failures During Connection Loss**: Mobile devices constantly change physical locations, causing Bluetooth connections to drop. The service addresses this by implementing an automatic reconnection queue: it monitors socket statuses, retries failed handshakes, and queues outgoing messages in the local database, flushing them immediately upon reconnection.

# Future Expansion
* **Wi-Fi Direct Mesh**: Add Wi-Fi Direct (P2P) support to increase data transfer speeds and range.
* **Multi-hop Routing Engine**: Implement an ad-hoc mesh routing protocol (e.g. AODV) for multi-device message hopping.
* **Cross-Platform Bridge**: Build an iOS Swift client using Multipeer Connectivity to enable cross-platform mesh networks.

# Developer Notes
This app represents a deep dive into Android systems programming, Bluetooth protocols, and local cryptography. Iterative development focused on managing hardware-level connection states and background threading limits on Android.
