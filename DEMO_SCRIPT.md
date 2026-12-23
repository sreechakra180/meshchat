# Demo script: MeshChat

Video: [watch the video](https://sreechakra180.github.io/project-videos/meshchat/) (2:56, 1080p)

| Time | On screen | Narration |
|---|---|---|
| 0:00 | When the network is gone | After a storm or an earthquake, mobile networks fail. That is when people need messages the most. |
| 0:06 | When the network is gone | Mesh Chat wants to pass messages from phone to phone. This video shows what works today, and what does not. |
| 0:13 | What it can do | These are the main features. Screens for devices and chats. Message format with sender and hops. Local message database. |
| 0:22 | What it can do | Also: end-to-end encryption, tested on a computer. Safety number to compare with the other person. |
| 0:29 | Architecture | The screens talk to a service in the background. |
| 0:33 | Architecture | It uses two parts: one for the radio, and one for the encryption. |
| 0:37 | Architecture | Messages are kept in a small database on the phone. |
| 0:41 | One run, step by step | Here is one run, step by step. Write a message. Encrypt it. Send it to nearby phones. |
| 0:48 | One run, step by step | Then: phones forward it. Save it in the local database. |
| 0:53 | How the code is organised | The code has 6 main parts: mesh controller, encryption, keys, key storage, tests and test runner. |
| 1:01 | How the code is organised | The best place to start reading is the first one. Its job: bluetooth part, not finished. |
| 1:08 | Locking a message | Other people's phones carry your message, so it must be locked. Each message gets a fresh key pair, used only once. |
| 1:16 | Locking a message | The final key also needs the sender's own key. So the receiver knows who wrote it. |
| 1:22 | What relays may change | Sender, receiver, and time are readable, but protected. If a relay changes one of them, the message is refused. |
| 1:30 | What relays may change | Only the counters for the hops may change on the way. |
| 1:33 | Is someone in between? | Both people see a safety number. They read it aloud, and if it is the same, nobody sits in between. |
| 1:41 | Tests, including attacks | Fourteen tests pass on a normal computer. They try changed bytes, false keys, and a message in another person's name. |
| 1:49 | The missing half | This is the radio part. It is empty. No message leaves the phone yet. |
| 1:49 | Design choices | Why is it built this way? Room keeps history without internet. |
| 1:54 | Design choices | Another choice: transport, encryption and storage are separate classes. |
| 1:59 | Design choices | And one more: p-256 key agreement, HKDF-SHA256 and AES-256-GCM. standard methods that Android already includes. |
| 2:13 | Size and tools | It is built with Kotlin, Android, Room, Bluetooth LE and Coroutines. |
| 2:19 | Size and tools | In total, it has about 569 lines of code in 20 files, and 14 automated tests. |
| 2:26 | What a reviewer should know | The app has never been built or run on a phone. |
| 2:30 | What a reviewer should know | If someone steals a private key, old messages to this person can be read. |
| 2:35 | What a reviewer should know | An expert must check the encryption before real people depend on it. |
| 2:40 | Run it yourself | To run it yourself, there is one command. You find it in the README. |
| 2:44 | Run it yourself | Its status today: partial, encryption works and is tested; Bluetooth is not written. |
| 2:51 | Closing card | Next: Bluetooth, and a test with two real phones. |

<!-- detailed-video:end -->
