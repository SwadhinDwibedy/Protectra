#include <Arduino.h>
#include <WiFi.h>
#include <FirebaseESP32.h>
#include <Adafruit_GFX.h>
#include <Adafruit_ST7735.h>
#include <SPI.h>

// Provide the token generation process info
#include <addons/TokenHelper.h>

// Provide the RTDB payload printing info and other helper functions
#include <addons/RTDBHelper.h>

// ==== TFT Pin Config for ESP32 ====
#define TFT_CS     5
#define TFT_DC     2
#define TFT_RST    4
Adafruit_ST7735 tft = Adafruit_ST7735(TFT_CS, TFT_DC, TFT_RST);

// ==== Wi-Fi Credentials ====
#define WIFI_SSID "Anil"
#define WIFI_PASSWORD "12344321"

// ==== Firebase Credentials ====
#define API_KEY "AIzaSyCj5xz1lzXdRam3Eu1zmC6oV8qZFY_m0Jc"
#define DATABASE_URL "https://yodharaksha-default-rtdb.firebaseio.com/"
#define USER_EMAIL "parhi@gmail.com"
#define USER_PASSWORD "123456"

// ==== Firebase Objects ====
FirebaseData fbdo;
FirebaseAuth auth;
FirebaseConfig config;

// ==== IO Pins ====
#define BUTTON_PIN 25
#define BUZZER_PIN 26
#define LED_PIN    27
int buttonStatus = 0;

// ==== Timing ====
unsigned long previousMillis = 0;

void setup() {
  Serial.begin(115200);

  // TFT Init
  tft.initR(INITR_GREENTAB);
  tft.setRotation(1);
  tft.fillScreen(ST77XX_BLACK);
  tft.setTextSize(2);
  tft.setTextColor(ST77XX_YELLOW);
  tft.setCursor(10, 10);
  tft.println("ESP32 Firebase");

  // Pin modes
  pinMode(BUTTON_PIN, INPUT_PULLUP);
  pinMode(BUZZER_PIN, OUTPUT);
  pinMode(LED_PIN, OUTPUT);

  // Connect Wi-Fi
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  Serial.print("Connecting to WiFi");
  while (WiFi.status() != WL_CONNECTED) {
    Serial.print(".");
    delay(500);
  }
  Serial.println("\nWiFi Connected!");
  Serial.println(WiFi.localIP());

  // Firebase setup
  config.api_key = API_KEY;
  config.database_url = DATABASE_URL;
  auth.user.email = USER_EMAIL;
  auth.user.password = USER_PASSWORD;
  config.token_status_callback = tokenStatusCallback;
  Firebase.begin(&config, &auth);
  Firebase.reconnectNetwork(true);

  // Welcome Screen
  tft.setCursor(10, 40);
  tft.setTextColor(ST77XX_GREEN);
  tft.println("Connected OK!");
}

void loop() {
  // === Read from Firebase every 3 seconds ===
  if (Firebase.ready() && (millis() - previousMillis > 3000 || previousMillis == 0)) {
    previousMillis = millis();

    int mq2Value = 0, mq7Value = 0;

    if (Firebase.getInt(fbdo, "/environment/harmfulGases")) mq2Value = fbdo.intData();
    if (Firebase.getInt(fbdo, "/environment/combustibleGases")) mq7Value = fbdo.intData();
    if (Firebase.getInt(fbdo, "/sos")) buttonStatus = fbdo.intData();

    Serial.printf("MQ2=%d, MQ7=%d, Button=%d\n", mq2Value, mq7Value, buttonStatus);

    // === Update TFT Display ===
    tft.fillRect(0, 70, 160, 60, ST77XX_BLACK);  // clear old values
    tft.setCursor(10, 70);
    tft.setTextColor(ST77XX_CYAN);
    tft.printf("MQ2: %d", mq2Value);
    tft.setCursor(10, 90);
    tft.setTextColor(ST77XX_MAGENTA);
    tft.printf("MQ7: %d", mq7Value);
    tft.setCursor(10, 110);
    tft.setTextColor(ST77XX_WHITE);
    tft.printf("DB Btn: %d", buttonStatus);
  }

  // === Local Button → Buzzer + LED Blink ===
  if (buttonStatus == 1) {
    digitalWrite(BUZZER_PIN, HIGH);
    digitalWrite(LED_PIN, HIGH);
    delay(200);
    digitalWrite(LED_PIN, LOW);
    delay(200);
  } else {
    digitalWrite(BUZZER_PIN, LOW);
    digitalWrite(LED_PIN, LOW);
  }
}
