# 💊 SpeakLabel RX – AI-Powered Smart Medicine Assistant

<p align="center">
  <strong>See Less. Know More.</strong>
</p>

<p align="center">
  An AI-powered smart medicine assistant that helps users understand prescriptions, identify medicines, manage medication reminders, and access medicine-related information.
</p>

---

## 📌 About the Project

**SpeakLabel RX** is an AI-powered smart medicine assistant designed to make medicine management easier, smarter, and more accessible.

The application uses Artificial Intelligence, Optical Character Recognition (OCR), image recognition, and voice assistance to help users understand their prescriptions and medicine information.

Users can scan prescriptions, identify medicine details from packaging, receive simple explanations about medicines, and create medication reminders based on verified prescription instructions.

The application aims to improve medication awareness and simplify everyday medicine management through a modern and user-friendly mobile interface.

## ✨ Key Features

- 🔐 **User Authentication** – Secure registration and login.
- 📄 **Prescription Scanning** – Scan prescriptions and extract medicine information using OCR.
- 💊 **Medicine Scanning** – Identify visible medicine details from packaging.
- 🤖 **AI Medicine Explanation** – Understand general medicine uses, side effects, precautions, and storage information.
- 💬 **AI Chat Assistant** – Ask medicine-related questions and receive easy-to-understand explanations.
- ⏰ **Smart Medicine Reminders** – Create and manage medication schedules.
- 🎙️ **Voice Assistance** – Ask questions using voice input and listen to responses.
- 📚 **My Medicines** – Save and manage medicine information.
- 📋 **Prescription History** – Access previously saved prescriptions.
- 🔔 **Notifications** – Receive scheduled medicine reminders.
- 🌐 **Language & Voice Settings** – Customize language and voice preferences.
- ❤️ **Health Tips** – Access general health and medication safety information.
- 👤 **User Profile** – Manage personal account details.

## 🛠️ Technology Stack

### Android Application
- Kotlin
- XML
- Android Studio
- Material Design
- Retrofit
- Coroutines

### Backend
- Node.js
- Express.js
- REST API
- Multer
- Axios

### Database & Cloud Services
- Firebase Authentication
- Cloud Firestore
- Firebase Storage
- Firebase Cloud Messaging (FCM)

### Artificial Intelligence & Machine Learning
- Ollama
- Qwen3-VL – Medicine image understanding
- Gemma 3 – AI assistant and explanations
- PaddleOCR – Text extraction from prescriptions
- Whisper – Speech-to-text
- Android Text-to-Speech – Voice responses

## 🏗️ System Architecture

```text
       Android Application
          (Kotlin + XML)
                |
                v
          Retrofit API
                |
                v
        Node.js + Express
                |
       +--------+---------+
       |        |         |
       v        v         v
     Ollama   PaddleOCR  Whisper
       |        |         |
       +--------+---------+
                |
                v
        AI Processing
                |
                v
        Android Response

                |
                v
         Firebase Services
       +--------+---------+
       |        |         |
       v        v         v
    Auth    Firestore   Storage
                |
                v
              FCM
```

## 📱 Application Modules

| Module | Description |
|---|---|
| Home | Main dashboard and quick access to features |
| Scan Prescription | Extract medicine details from prescriptions |
| Scan Medicine | Identify information from medicine packaging |
| Medicine Details | Display available medicine information |
| AI Explanation | Explain medicine-related information |
| AI Assistant | Answer general medicine-related questions |
| Add Reminder | Create medicine schedules |
| My Medicines | Manage saved medicines |
| Notifications | Display reminder notifications |
| Profile | Manage user information and settings |

## 📂 Project Structure

```text
SpeakLabelRX/
│
├── SpeakLabelRX_Android/
│   ├── app/
│   │   └── src/
│   │       └── main/
│   │           ├── java/
│   │           ├── res/
│   │           └── AndroidManifest.xml
│   └── build.gradle
│
├── SpeakLabelRX_Backend/
│   ├── config/
│   │   ├── ollama.js
│   │   └── firebaseAdmin.js
│   │
│   ├── controllers/
│   │   ├── medicineController.js
│   │   ├── prescriptionController.js
│   │   └── chatController.js
│   │
│   ├── routes/
│   │   └── aiRoutes.js
│   │
│   ├── services/
│   │   ├── visionService.js
│   │   ├── ocrService.js
│   │   └── chatService.js
│   │
│   ├── middleware/
│   ├── uploads/
│   ├── .env
│   ├── package.json
│   └── server.js
│
└── README.md
```

*The structure above is a suggested organization; adjust it to match the actual files in your repository.*

## ⚙️ Installation & Setup

### 1. Clone the Repository

```bash
git clone https://github.com/pnitish76/SpeakLabelRX.git
```

```bash
cd SpeakLabelRX
```

### 2. Android Setup

1. Install Android Studio.
2. Open the `SpeakLabelRX_Android` folder.
3. Configure the Android SDK.
4. Add your Firebase `google-services.json` file inside the app module.
5. Sync Gradle dependencies.
6. Run the application on an emulator or Android device.

### 3. Backend Setup

Install Node.js and npm, then navigate to the backend folder:

```bash
cd SpeakLabelRX_Backend
```

Install dependencies:

```bash
npm install
```

Create a `.env` file:

```env
PORT=5000
OLLAMA_BASE_URL=http://127.0.0.1:11434
```

Start the backend:

```bash
node server.js
```

### 4. AI Model Setup

Install Ollama and download the required models:

```bash
ollama pull qwen3-vl:2b
ollama pull gemma3:1b
```

Start Ollama:

```bash
ollama serve
```

Verify installed models:

```bash
ollama list
```

### 5. Connect Android with Backend

For a physical Android device, use your computer's local network IP address as the Retrofit base URL.

Example:

```text
http://192.168.1.5:5000/
```

For an Android emulator:

```text
http://10.0.2.2:5000/
```

Ensure the Android device and computer are connected to the same Wi-Fi network when using local network inference.

## 🔥 Firebase Configuration

SpeakLabel RX can use Firebase services for:

- Firebase Authentication – User registration and login.
- Cloud Firestore – Store user profiles, medicines, prescriptions, and reminders.
- Firebase Storage – Store prescription and medicine images.
- Firebase Cloud Messaging – Deliver push notifications.

Configure Firebase using your own Firebase project and apply appropriate Firestore and Storage security rules.

## 🔌 API Endpoints

Example backend endpoints:

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/ai/scan-medicine` | Scan medicine packaging |
| POST | `/api/ai/chat` | Send a question to the AI assistant |
| POST | `/api/ai/scan-prescription` | Process a prescription image |

*These are planned/example endpoints. Implemented routes may differ depending on your backend version.*

## 🔒 Security & Medical Safety

- Protect user information and uploaded prescription images.
- Verify Firebase authentication tokens on protected backend routes.
- Apply appropriate database and storage security rules.
- Never expose Firebase service account credentials or API secrets in the GitHub repository.
- Do not commit `.env`, `google-services.json`, or private credentials.
- Validate all AI-generated and OCR-extracted information.
- Users must verify prescription details with a qualified doctor or pharmacist.
- AI must not independently prescribe medicines or calculate personalized dosages.

## 🚀 Future Enhancements

- Improved handwritten prescription recognition.
- More regional language support.
- Offline medicine information access.
- Advanced medicine identification.
- Medicine stock and expiry tracking.
- Improved AI response accuracy.
- Doctor and pharmacist integration.
- Enhanced medication adherence reports.

## 🎯 Project Objective

The main objective of SpeakLabel RX is to make medicine information easier to understand, simplify prescription management, and help users organize their medication schedules.

By combining AI, OCR, voice assistance, and Firebase, the project aims to create an accessible and intelligent medicine management platform.

## ⚠️ Disclaimer

SpeakLabel RX is an informational and medication organization application. It is not a substitute for professional medical advice, diagnosis, or treatment.

Always follow the instructions of a qualified healthcare professional. Verify prescription information and dosage instructions before creating medication reminders.

## 👨‍💻 Developed By

**SpeakLabel RX – Project Team**

- Project Name: SpeakLabel RX
- Project Type: Android Application
- Domain: Artificial Intelligence & Healthcare
- Platform: Android
- Backend: Node.js
- Database: Firebase

---

<p align="center">
  <strong>SpeakLabel RX – See Less. Know More.</strong><br/>
  Smarter Medicine Management for a Healthier Tomorrow. 💙
</p>
