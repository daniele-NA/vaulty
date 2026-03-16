# 🔐 Vaulty

Android project made of two separate apps (**client** and **server**) that communicate via **AIDL** (Android Interface Definition Language).

## 🏗️ Architecture

The server exposes a bound `Service` implementing the `Vaulty` AIDL interface. The client connects to it via `bindService` and invokes remote methods through IPC.

### 📄 AIDL Interface

```
interface Vaulty {
    boolean authenticate(in User user);
    float convertEuroToDollar(float n);
    float convertDollarToEuro(float n);
}
```

`User` is a structured parcelable with `name` and `password` fields, defined in a separate AIDL file.

## 📦 Modules

### 🖥️ Server (`com.crescenzi.server`)

- `VaultyService` — implements `Vaulty.Stub` and provides:
  - 🔑 **Authentication** — validates user credentials
  - 💱 **Currency conversion** — EUR → USD and USD → EUR
- The service is protected by a custom permission (`com.crescenzi.permission.ACCESS`)

### 📱 Client (`com.crescenzi.client`)

- Binds to the server's `VaultyService` via IPC
- Shows a **login screen** (username & password)
- After successful authentication, displays a **currency converter** using the server's AIDL methods

## ⚙️ Requirements

- Min SDK: 30
- Target SDK: 36
- Java 17
