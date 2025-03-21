<h1 align="center">
  <a href="#MediCare"></a>
  MediCare🏥
</h1>

## `Project Title`
MediCare - AI-Powered Healthcare App

## `Description`
MediCare is a modern Android application integrating **FHIR Smart Data Capture (SDC)** for structured patient data collection and **Model Context Protocol (MCP)** for AI-powered chat. Built using Kotlin, it provides healthcare professionals with an intuitive solution for patient data entry, secure storage, and real-time assistance via AI chat.  

The app features **dynamic FHIR-compliant forms**, **secure local data storage**, and an **MCP-based AI chatbot** for healthcare support.

## `Features`
- **FHIR-Compliant Dynamic Forms**: Capture patient data using **FHIR SDC**  
- **AI-Powered Chat Assistant**: **MCP Client** provides AI-driven healthcare responses  
- **Secure Local Data Storage**: Retrieve patient data efficiently  
- **User Authentication**: Signup & login for personalized access  
- **Real-Time Data Retrieval**: View saved patient data instantly  
- **User-Friendly Interface**: Simple and intuitive navigation  

## `Prerequisites`
Ensure you have:  
- **Android Studio (latest version)**  
- **Android Emulator or Physical Device** (Android 6.0+ recommended)  
- **Internet Connectivity** (for MCP AI Chat)  
- **MCP Server Running**  

## `Tech Stack Used`
- **Language**: Kotlin  
- **Minimum SDK**: Android API Level 24 (Android 7.0)  
- **Target SDK**: Android API Level 35  
- **Key Libraries**:  
  - **Google FHIR Data Capture** (For patient form handling)  
  - **Model Context Protocol (MCP)** (For AI chat integration)  
  - **Retrofit + Coroutines** (Networking)  
  - **Jetpack Components** (ViewModel, LiveData, Navigation)  

## `Installation`
1. Clone the repository
```bash
git clone https://github.com/yourusername/MediCare.git  
cd MediCare  
```
2. Open the project in Android Studio  

3. Build & run the application on an emulator or physical device  

4. Start MCP Server for AI Chat  
cd path/to/mcp/server  
node dist/index.js  

5. Test AI Chat & FHIR Forms! 🎉  

## `Project Structure`
app/  
├── src/  
│   ├── main/  
│   │   ├── java/com/example/patientapp/  
│   │   │   ├── MainActivity.kt        # App entry point  
│   │   │   ├── SignupActivity.kt      # User Signup  
│   │   │   ├── LoginActivity.kt       # User Login  
│   │   │   ├── DashboardActivity.kt   # FHIR Form & Data Storage  
│   │   │   ├── ChatActivity.kt        # MCP Chat Client  
│   │   └── res/  
│   │       ├── layout/  
│   │       │   ├── activity_main.xml  
│   │       │   ├── activity_signup.xml  
│   │       │   ├── activity_login.xml  
│   │       │   ├── activity_dashboard.xml  
│   │       │   ├── activity_chat.xml  
│   │       └── raw/  
│   │           └── patient_form.json    # FHIR questionnaire definition  

## `Usage`
1. Launch the app  
2. Fill out the patient questionnaire using FHIR SDC  
3. Submit the form to save patient data  
4. Use the "Fetch Data" button to retrieve stored data  
5. Tap the "Chat" button to interact with the AI assistant  

## `Dependencies`
Add these dependencies in `build.gradle`:

dependencies {  
    // AndroidX Core  
    implementation 'androidx.core:core-ktx:1.12.0'  
    implementation 'androidx.appcompat:appcompat:1.6.1'  

    // Google Material Components  
    implementation 'com.google.android.material:material:1.11.0'  

    // FHIR SDK for SDC Forms  
    implementation 'com.google.android.fhir:datacapture:1.1.0'  

    // MCP SDK (AI Chat)  
    implementation 'io.modelcontextprotocol.sdk:mcp:0.7.0'  
}  

## `Contributing`
1. Fork the repository  
2. Create your feature branch
``` bash
git checkout -b feature/NewFeature  
```
4. Commit your changes
``` bash
git commit -m 'Add NewFeature'  
```
6. Push to the branch  
``` bash
git push origin feature/NewFeature  
```
7. Open a Pull Request  

## `Future Enhancements`
✅ **Jetpack Compose UI (Replacing XML Layouts)**  
✅ **Cloud Storage Integration (FHIR Server Support)**  
✅ **Role-Based Access (Admin & Users)**  
✅ **Dark Mode & UI Enhancements**  

## `Acknowledgments`
- **Google FHIR Data Capture Library**  
- **Model Context Protocol (MCP) Team**  
- **Android Development Community**  

## `Project Link`
🔗 **GitHub Repository:** [https://github.com/riyanachwani/MediCare](https://github.com/riyanachwani/MediCare)
