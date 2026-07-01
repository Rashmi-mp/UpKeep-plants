
#include<WiFi.h>
#include<Firebase_ESP_Client.h>
#include<DHT.h>
#include<Adafruit_GFX.h>
#include<Adafruit_SSD1306.h>
#include<Wire.h>
//#include<FirebaseESP32.h>

#include "addons/TokenHelper.h"
#include "addons/RTDBHelper.h"

#define WIFI_SSID "rashmi"
#define WIFI_PASSWORD "rashmi772001"
#define API_KEY "AIzaSyClvKl7M5dm6TEPNFRoCe3eAdwUrBjBAHo"
#define DATABASE_URL "https://plantcare-785aa-default-rtdb.firebaseio.com/"

//#define LED1_PIN 12
#define LED_PIN 14
#define PUMP_PIN 26  //pin where transistor base is connected
#define SOIL_PIN 35    //pin where the soil moisture sensor aout os connected
#define DHT_PIN 15    //pin where the dht11 data pin is connected
#define DHTTYPE DHT11  //dht11 sensor

#define SCREEN_WIDTH 128
#define SCREEN_HEIGHT 32
#define OLED_RESET -1
Adafruit_SSD1306 display(SCREEN_WIDTH, SCREEN_HEIGHT, &Wire, OLED_RESET);

DHT dht(DHT_PIN, DHTTYPE);

FirebaseData fbdo;
FirebaseAuth auth;
FirebaseConfig config;

unsigned long sendDataPrevMillis = 0;
bool signupOK = false;
int soilData = 0;
float moistureThreshold =30;
//float humidity = dht.readHumidity();  //reading humidity
//float temperature = dht.readTemperature();  //reading temperature in celsius


void setup() {

  pinMode(LED_PIN, OUTPUT);
  pinMode(PUMP_PIN, OUTPUT);

    Serial.begin(115200);
    dht.begin();
    Wire.begin();

    

    if(!display.begin(SSD1306_SWITCHCAPVCC, 0x3C))
    {
      Serial.println(F("SSD1306 allocation failed"));
      for(;;);
    }
    
    Wire.begin(21, 22);

    display.clearDisplay();
     display.setTextSize(1);
    display.setTextColor(WHITE);
     display.setCursor(0,0);

    WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
    Serial.print("Connecting to Wi-Fi");
    while(WiFi.status() != WL_CONNECTED)
    {
      Serial.print(".");
      delay(300);
    }
    Serial.println();
    Serial.print("Connected with IP: ");
    Serial.println(WiFi.localIP());
    Serial.println();

     display.clearDisplay();
     display.setCursor(0,0);
     display.println("connected to wifi");
     display.display();

     config.api_key = API_KEY;
     config.database_url = DATABASE_URL;
      if (Firebase.signUp(&config, &auth, "", ""))
      {
             Serial.println("signUp OK");
            signupOK = true;
      }
      else{
         Serial.printf("%s\n", config.signer.signupError.message.c_str());
      }

    config.token_status_callback = tokenStatusCallback;
    Firebase.begin(&config, &auth);
    Firebase.reconnectWiFi (true);
    
     display.clearDisplay();
     display.setCursor(0,0);
     display.println("Firebase is connected");
     display.display();
}

void loop() {
    if (Firebase.ready() && signupOK && (millis() - sendDataPrevMillis > 5000 || sendDataPrevMillis == 0)){
          sendDataPrevMillis = millis();
        soilData = analogRead (SOIL_PIN);
        float soilPercentage = map(soilData, 0, 4035, 100, 0);

      float humidity = dht.readHumidity();  //reading humidity
      float temperature = dht.readTemperature();  //reading temperature in celsius
        //voltage = (float) analogReadMilliVolts (SOIL_PIN)/1000;
        
        if (Firebase.RTDB.setInt (&fbdo, "Sensor/soil_data", soilPercentage))
         {
          Serial.println();
          Serial.print(soilPercentage);
          Serial.print(" successfully saved to: "+fbdo.dataPath()); 
          Serial.println(" (" + fbdo.dataType() + ")");
         }
        else{
           Serial.println("FAILED: " + fbdo.errorReason());
        }

        if (Firebase.RTDB.setFloat (&fbdo, "Sensor/humidity", humidity))
        {
           Serial.println();
           Serial.print("humidity: "+String(humidity));
           Serial.print(" successfully saved to:" + fbdo.dataPath());
           Serial.println(" ("+ fbdo.dataType() + ")");
         }else {
           Serial.println("FAILED: "+fbdo.errorReason());
          }

        if (Firebase.RTDB.setFloat (&fbdo, "Sensor/temperature", temperature))
        {
           Serial.println();
           Serial.print("temperature: "+String(temperature));
           Serial.print(" successfully saved to:" + fbdo.dataPath());
           Serial.println(" ("+ fbdo.dataType() + ")");
         }else {
           Serial.println("FAILED: "+fbdo.errorReason());
          }

      if (Firebase.RTDB.getBool(&fbdo, "Sensor/soil_data")) 
       {
       float retrievedSoil = fbdo.floatData();
       Serial.println("Soil Moisture : " + String(retrievedSoil));

       //display data in oled
       display.clearDisplay();
       display.setCursor(0,0);
       display.setTextSize(1);
      //  display.println("soil Moisture");
      // display.setCursor(0,0);
       display.println(retrievedSoil);
       display.print(" %");
       display.display();
       }

     else
     {
       Serial.println("Failed to get soil data, reason: " + fbdo.errorReason());
     }


     if (Firebase.RTDB.getBool(&fbdo, "Sensor/ledStatus")) 
      {
      bool ledStatus = fbdo.boolData();
      Serial.println("LED status: " + String(ledStatus));

      // Control the LED based on the value from Firebase
      if (ledStatus == true) {
        digitalWrite(LED_PIN, HIGH); // Turn LED ON
      } else if(ledStatus == false) {
        digitalWrite(LED_PIN, LOW);  // Turn LED OFF
      }
    }
    else
    {
      Serial.println("Failed to get LED status, reason: " + fbdo.errorReason());
    }

    if(Firebase.RTDB.getString(&fbdo, "Sensor/irrigation_mode")){
      String irrigationMode = fbdo.stringData();
      Serial.println("Irrigation Mode : "+ irrigationMode);
      if(irrigationMode == "Automated")
      {
        if(soilPercentage < moistureThreshold){
          Serial.println("Soil is dry, turning on pump");
          digitalWrite(PUMP_PIN, HIGH);
        }
        else
        {
          Serial.println("soil is wet enough, turing off pump");
          digitalWrite(PUMP_PIN, LOW);
        }
      }
      else if (Firebase.RTDB.getBool(&fbdo, "Sensor/pumpStatus")) {
      bool pumpStatus = fbdo.boolData();
      Serial.println("PUMP Status: " + String(pumpStatus));
      // Control the pump based on the value from Firebase
      if (pumpStatus == true)
      {
        digitalWrite(PUMP_PIN, HIGH); // Turn pump ON
      }
      else if(pumpStatus == false)
      {
        digitalWrite(PUMP_PIN, LOW);  // Turn pump OFF
      }
     }
    }
    else
    {
      Serial.println("Failed to get PUMP Status, reason: " + fbdo.errorReason());
    }

      }

  delay(2000); 
     }
    