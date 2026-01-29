package com.example.patientapp

object Constants {
    /** Backend used for signup, login and logout. */
    const val BASE_URL = "https://bdev.hikigaidemo.com"
    const val SIGNUP_PATH = "/createAthenaPatient"
    const val LOGIN_PATH = "/login"
    const val LOGOUT_PATH = "/logoutUser"

    /** Real-time channel used by the dashboard and chat. Points to a public echo server for testing. */
    const val WEBSOCKET_URL = "wss://ws.postman-echo.com/raw"
}
