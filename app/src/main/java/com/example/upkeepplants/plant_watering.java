package com.example.upkeepplants;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class plant_watering extends AppCompatActivity {
    private Button on, off, pump_on,pump_off;
    private ToggleButton tgbtn;

    private TextView sensorData;
    private DatabaseReference databaseReference, dataref,df, dff;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plant_watering);
//        on = (Button) findViewById(R.id.buttonON);
//        off = (Button) findViewById(R.id.buttonOFF);
        sensorData = (TextView) findViewById(R.id.sensorData);
        pump_on=(Button)findViewById(R.id.buttonPumpOn);
        pump_off=(Button) findViewById(R.id.buttonPumpOff);
        tgbtn=(ToggleButton)findViewById(R.id.toggleButton);

        //initialise firebase databse
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        databaseReference = database.getReference("Sensor/soil_data");
        dataref = database.getReference("Sensor/ledStatus");
        df = database.getReference("Sensor/pumpStatus");
        dff =database.getReference("Sensor/irrigation_mode");

        fetchSoilMoisture();
    }
    private void fetchSoilMoisture(){
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer soilMoisture = snapshot.getValue(Integer.class);
                //Log.d("Firebase","Soil Moisture: "+ soilMoisture);
                Toast.makeText(plant_watering.this,"soil moisture: "+soilMoisture, Toast.LENGTH_SHORT).show();
                //sensorData.setText(soilMoisture);
                runOnUiThread(new Runnable() {
                    @SuppressLint("SetTextI18n")
                    @Override
                    public void run() {
                        // Update TextView with fetched data
                        sensorData.setText("Soil Moisture: " + soilMoisture);
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(plant_watering.this,"failed",Toast.LENGTH_SHORT).show();

            }
        });

//
        tgbtn.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if(isChecked){
                //Automated mode: disable pump control
                pump_on.setEnabled(false);
                pump_off.setEnabled(false);
                dff.setValue("Automated");
            }
            else{
                pump_on.setEnabled(true);
                pump_off.setEnabled(true);
                dff.setValue("Manual");
            }
        });


        pump_on.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Set Firebase value to true to turn on pump
                df.setValue(true);
                dataref.setValue(true);
            }
        });

        // Set onClickListener for Turn PUMP OFF button
        pump_off.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Set Firebase value to false to turn off pump
                df.setValue(false);
                dataref.setValue(false);
            }
        });
    }
}
// Set onClickListener for Turn LED ON button
//        on.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                // Set Firebase value to true to turn on LED
//                dataref.setValue(true);
//            }
//        });
//
//        // Set onClickListener for Turn LED OFF button
//        off.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                // Set Firebase value to false to turn off LED
//                dataref.setValue(false);
//            }
//        });



