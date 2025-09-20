#include <Arduino.h>
#include <WiFi.h>
#include <FirebaseESP32.h>

// Provide the token generation process info
#include <addons/TokenHelper.h>

// Provide the RTDB payload printing info and other helper functions
#include <addons/RTDBHelper.h>

// ---------- Wi-Fi credentials ----------
#define WIFI_SSID "Anil"
#define WIFI_PASSWORD "12344321"

// ---------- Firebase credentials ----------
#define API_KEY "AIzaSyCj5xz1lzXdRam3Eu1zmC6oV8qZFY_m0Jc"
#define DATABASE_URL "https://yodharaksha-default-rtdb.firebaseio.com/"
#define USER_EMAIL "parhi@gmail.com"
#define USER_PASSWORD "123456"

// ---------- Firebase objects ----------
FirebaseData fbdo;
FirebaseAuth auth;
FirebaseConfig config;

// ---------- Sensors ----------
#define MQ2_PIN 32   // ADC pin for MQ2
#define MQ7_PIN 33   // ADC pin for MQ7
#define METAL_PIN 15 // Digital Metal Sensor

// ---------- Push Button ----------
#define BUTTON_PIN 4   // Push button connected to GPIO4

unsigned long sendDataPrevMillis = 0;

void setup() {
  Serial.begin(115200);

  // Sensor pins
  pinMode(MQ2_PIN, INPUT);
  pinMode(MQ7_PIN, INPUT);
  pinMode(METAL_PIN, INPUT); // Metal sensor input

  // Button pin
  pinMode(BUTTON_PIN, INPUT_PULLUP);  // Using internal pull-up (button active LOW)

  // Wi-Fi connect
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  Serial.print("Connecting to Wi-Fi");
  while (WiFi.status() != WL_CONNECTED) {
    Serial.print(".");
    delay(300);
  }
  Serial.println();
  Serial.print("Connected with IP: ");
  Serial.println(WiFi.localIP());

  // Firebase setup
  config.api_key = API_KEY;
  config.database_url = DATABASE_URL;
  auth.user.email = USER_EMAIL;
  auth.user.password = USER_PASSWORD;
  config.token_status_callback = tokenStatusCallback;
  Firebase.begin(&config, &auth);
  Firebase.reconnectNetwork(true);
}

void loop() {
  if (Firebase.ready() && (millis() - sendDataPrevMillis > 5000 || sendDataPrevMillis == 0)) {
    sendDataPrevMillis = millis();

    // -------- Read MQ2 & MQ7 --------
    int mq2Value = analogRead(MQ2_PIN);
    int mq7Value = analogRead(MQ7_PIN);

    Serial.print("MQ2 Value: ");
    Serial.println(mq2Value);

    Serial.print("MQ7 Value: ");
    Serial.println(mq7Value);

    // --- Send MQ2 to Firebase ---
    if (Firebase.setInt(fbdo, "/environment/harmfulGases", mq2Value))
      Serial.println("MQ2 sent to Firebase");
    else
      Serial.println(fbdo.errorReason());

    // --- Send MQ7 to Firebase ---
    if (Firebase.setInt(fbdo, "/environment/combustibleGases", mq7Value))
      Serial.println("MQ7 sent to Firebase");
    else
      Serial.println(fbdo.errorReason());

    // -------- Read Push Button --------
    int buttonState = digitalRead(BUTTON_PIN);
    int buttonStatus = (buttonState == LOW) ? 1 : 0;

    Serial.print("Button Status: ");
    Serial.println(buttonStatus);

    // --- Send button status to Firebase ---
    if (Firebase.setInt(fbdo, "/sos", buttonStatus))
      Serial.println("Button status sent to Firebase");
    else
      Serial.println(fbdo.errorReason());
    
  }
}
