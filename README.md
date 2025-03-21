<h1 align="center">
  <a href="# PatientApp"></a>
  PatientApp🏥
</h1>

## `Project Title`
PatientApp

## `Description`
PatientApp is a modern Android application that implements FHIR (Fast Healthcare Interoperability Resources) standards for patient data collection and management. Built using Kotlin and the Google FHIR Data Capture library, it provides healthcare professionals with a streamlined solution for collecting and managing patient information in a standardized format. The app features dynamic form generation, secure data storage, and seamless data retrieval capabilities.

## `Features`
- **Dynamic Questionnaire Forms**: Generate and display FHIR-compliant questionnaires for patient data collection
- **Secure Data Storage**: Store patient information in FHIR-compliant format
- **Real-Time Data Management**: Submit and retrieve patient data instantly
- **User-Friendly Interface**: Clean and intuitive design for efficient data entry
- **FHIR Compliance**: Adheres to healthcare data interoperability standards

## `Prerequisites`
Ensure you have:
- Android Studio (latest version)
- Android device or emulator running Android 5.0 (API Level 21) or higher
- Internet connectivity for data synchronization

## `Tech Stack Used`
- **Language**: Kotlin
- **Minimum SDK**: Android API Level 21 (Android 5.0)
- **Target SDK**: Android API Level 34
- **Key Libraries**:
  - Google FHIR Data Capture
  - Gson for JSON handling
  - AndroidX components

## `Installation`
1. Clone the repository:
```bash
git clone https://github.com/yourusername/PatientApp.git
```

2. Open the project in Android Studio

3. Build and run the application

## `Project Structure`
```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/patientapp/
│   │   │   ├── DashboardActivity.kt    # Main dashboard and form handling
│   │   │   └── MainActivity.kt         # App entry point
│   │   └── res/
│   │       ├── layout/
│   │       │   └── activity_dashboard.xml  # Main UI layout
│   │       └── raw/
│   │           └── patient_form.json    # FHIR questionnaire definition
```

## `Usage`
1. Launch the app
2. Fill out the patient questionnaire with required information
3. Submit the form to save the data
4. Use the "Fetch Data" button to view stored information

## `Contributing`
1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## `Acknowledgments`
- Google FHIR Data Capture library
- HL7 FHIR community
- Android development community

Project Link: [https://github.com/riyanachwani/PatientApp](https://github.com/riyanachwani/PatientApp) 