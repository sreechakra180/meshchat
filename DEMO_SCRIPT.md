# Demo script: MeshChat

Video: [watch the video](https://sreechakra180.github.io/project-videos/meshchat/) (3:08, 1080p)

| Time | On screen | Narration |
|---|---|---|
| 0:00 | The encryption works. The radio is empty. | Fourteen encryption tests pass. But no message has ever left a phone, because the Bluetooth part is still missing. |
| 0:07 | When the network is gone | After a storm or an earthquake, mobile networks fail. That is when people need messages the most. |
| 0:14 | When the network is gone | Mesh Chat wants to pass messages from phone to phone. This video shows what works today, and what does not. |
| 0:21 | What it can do | These are the main features. Screens for devices and chats. Message format with sender and hops. Local message database. |
| 0:30 | What it can do | Also: end-to-end encryption, tested on a computer. Safety number to compare with the other person. |
| 0:37 | Architecture | The screens talk to a service in the background. |
| 0:41 | Architecture | It uses two parts: one for the radio, and one for the encryption. |
| 0:46 | Architecture | Messages are kept in a small database on the phone. |
| 0:50 | One run, step by step | Here is one run, step by step. Write a message. Encrypt it. Send it to nearby phones. |
| 0:57 | One run, step by step | Then: phones forward it. Save it in the local database. |
| 1:02 | How the code is organised | The code has 6 main parts: mesh controller, encryption, keys, key storage, tests and test runner. |
| 1:10 | How the code is organised | The best place to start reading is the first one. Its job: bluetooth part, not finished. |
| 1:16 | Locking a message | Other people's phones carry your message, so it must be locked. Each message gets a fresh key pair, used only once. |
| 1:24 | Locking a message | The final key also needs the sender's own key. So the receiver knows who wrote it. |
| 1:30 | What relays may change | Sender, receiver, and time are readable, but protected. If a relay changes one of them, the message is refused. |
| 1:38 | What relays may change | Only the counters for the hops may change on the way. |
| 1:41 | Is someone in between? | Both people see a safety number. They read it aloud, and if it is the same, nobody sits in between. |
| 1:48 | Tests, including attacks | Fourteen tests pass on a normal computer. They try changed bytes, false keys, and a message in another person's name. |
| 1:57 | The missing half | This is the radio part. It is empty. No message leaves the phone yet. |
| 2:03 | Design choices | Why is it built this way? Room keeps history without internet. |
| 2:07 | Design choices | Another choice: transport, encryption and storage are separate classes. |
| 2:12 | Design choices | And one more: p-256 key agreement, HKDF-SHA256 and AES-256-GCM. standard methods that Android already includes. |
| 2:26 | Size and tools | It is built with Kotlin, Android, Room, Bluetooth LE and Coroutines. |
| 2:32 | Size and tools | In total, it has about 569 lines of code in 20 files, and 14 automated tests. |
| 2:39 | What a reviewer should know | The app has never been built or run on a phone. |
| 2:43 | What a reviewer should know | If someone steals a private key, old messages to this person can be read. |
| 2:48 | What a reviewer should know | An expert must check the encryption before real people depend on it. |
| 2:52 | Run it yourself | To run it yourself, there is one command. You find it in the README. |
| 2:57 | Run it yourself | Its status today: partial, encryption works and is tested; Bluetooth is not written. |
| 3:03 | Closing card | Next: Bluetooth, and a test with two real phones. |

<!-- detailed-video:end -->
