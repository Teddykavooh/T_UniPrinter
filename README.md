# T_UniPrinter

An experimental Android mini-app for exploring **USB Host printing** on POS terminals and Android devices.

---

## ✨ Features

- 🖊️ **Simple UI**  
  - `EditText` for entering text to print  
  - `TextView` for displaying logs (discovery, permission, connection, print status)

- 🔌 **USB Host handling**  
  - Enumerates connected USB devices using `UsbManager`

- 🔒 **Runtime USB permission flow**  
  - Requests user approval to access USB devices

- 📤 **Raw printing demo**  
  - Sends entered text as raw bytes (ESC/POS-compatible) to the first discovered OUT endpoint

- 🪵 **Realtime logs**  
  - See detailed information about device detection, connection, and print actions

---

## ⚠️ Important Note

Many payment terminals do **not expose their internal printers** via Android’s USB Host API.  
On such devices this app may log *“No USB devices found”*.  
In those cases, printing usually requires the **vendor’s SDK** or printer **system service (AIDL/Intent API)**.  

For testing, use an **Android phone with OTG** + an **external ESC/POS USB thermal printer**.

---

## 🚀 Getting Started

1. Clone the repository and open it in **Android Studio**.
2. Build and run on a device with **USB Host support**.
3. Connect a USB thermal printer.
4. Enter text in the input field and tap the print button.
5. Watch connection and print logs in the app.

---

## 🔧 Tech Stack

- Android (Java, API 23+)
- USB Host API (`UsbManager`, `UsbDeviceConnection`)
- ESC/POS protocol (raw byte commands)

---

## 📷 Screenshots (placeholder)

_Screenshots will be here once available._

---

## 📜 License

This project is licensed under the MIT License.
