#include <Arduino.h>
#include <WiFi.h>
#include <FirebaseESP32.h>
#include <PulseSensorPlayground.h>   // Pulse sensor library
#include <DHT.h>                     // DHT library
#include <addons/TokenHelper.h>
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

// ---------- ECG sensor pins ----------
#define LO_PLUS   4     // Leads-off detection LO+
#define LO_MINUS  2     // Leads-off detection LO-
#define ECG_PIN   32    // ADC pin for ECG signal (GPIO32)

// ---------- Pulse sensor ----------
const int PulseWire = 33;           // PulseSensor purple wire → ADC pin GPIO33
const int LED = LED_BUILTIN;        // ESP32 onboard LED
int Threshold = 550;                // Threshold for pulse detection
PulseSensorPlayground pulseSensor;  // PulseSensor object

// ---------- DHT21 sensor ----------
#define DHTPIN 15        // GPIO pin for DHT21 data
#define DHTTYPE DHT21    // Define sensor type
DHT dht(DHTPIN, DHTTYPE);

// ---------- Timing ----------
unsigned long sendDataPrevMillis = 0;
int count = 0;

// ---------- VC-02 ----------
uint16_t receivedValue = 0;
int vc02Status = 0;   // 0 = no event, 1 = event detected

void setup() {
  Serial.begin(115200);
  Serial2.begin(9600);  // VC-02 UART

  // ECG pins
  pinMode(LO_PLUS, INPUT);
  pinMode(LO_MINUS, INPUT);

  // Pulse sensor setup
  pulseSensor.analogInput(PulseWire);
  pulseSensor.blinkOnPulse(LED);
  pulseSensor.setThreshold(Threshold);
  if (pulseSensor.begin()) {
    Serial.println("PulseSensor object created successfully!");
  }

  // DHT21 setup
  dht.begin();

  // WiFi connect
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
  // ----------- ECG Reading -----------
  int ecgValue = 0;
  if ((digitalRead(LO_PLUS) == HIGH) || (digitalRead(LO_MINUS) == HIGH)) {
    Serial.println("Leads off!");
  } else {
    ecgValue = analogRead(ECG_PIN);  // Range: 0–4095
    Serial.print("ECG Value: ");
    Serial.println(ecgValue);
  }

  // ----------- Pulse Sensor Reading -----------
  if (pulseSensor.sawStartOfBeat()) {
    int myBPM = pulseSensor.getBeatsPerMinute();
    Serial.println("♥ A HeartBeat Happened!");
    Serial.print("BPM: ");
    Serial.println(myBPM);

    if (Firebase.setInt(fbdo, "/saftey/pulse", myBPM))
      Serial.println("BPM sent to Firebase");
    else
      Serial.println(fbdo.errorReason());
  }

  // ----------- DHT21 Reading -----------
  float temperature = dht.readTemperature(); // °C
  float humidity = dht.readHumidity();       // %

  if (!isnan(temperature) && !isnan(humidity)) {
    Serial.print("Temperature: ");
    Serial.print(temperature);
    Serial.print(" °C, Humidity: ");
    Serial.print(humidity);
    Serial.println(" %");
  } else {
    Serial.println("Failed to read from DHT21 sensor!");
  }

  // ----------- VC-02 Reading -----------
  if (Serial2.available() >= 2) {
    byte highByte = Serial2.read();
    byte lowByte = Serial2.read();
    receivedValue = (highByte << 8) | lowByte;

    Serial.print("Received HEX value: 0x");
    Serial.println(receivedValue, HEX);

    // Check value and set status
    if (receivedValue == 0x32A3) {
      vc02Status = 1;   // Event detected
    } else {
      vc02Status = 0;   // No event
    }
  }

  // ----------- Send values to Firebase every 5s -----------
  if (Firebase.ready() && (millis() - sendDataPrevMillis > 5000 || sendDataPrevMillis == 0)) {
    sendDataPrevMillis = millis();

    // ECG
    if (Firebase.setInt(fbdo, "/saftey/ecg", ecgValue))
      Serial.println("ECG sent to Firebase");
    else
      Serial.println(fbdo.errorReason());

    // DHT21 Temp
    if (Firebase.setFloat(fbdo, "/saftey/bodyTemp", temperature))
      Serial.println("Temperature sent to Firebase");
    else
      Serial.println(fbdo.errorReason());

if (Firebase.setFloat(fbdo, "/environment/tempreature", temperature))
      Serial.println("Temperature sent to Firebase");
    else
      Serial.println(fbdo.errorReason());

    // DHT21 Humidity
    if (Firebase.setFloat(fbdo, "/environment/humidity", humidity))
      Serial.println("Humidity sent to Firebase");
    else
      Serial.println(fbdo.errorReason());

  }

  delay(20); // small delay for stable readings
}
