package com.example.upkeepplants;


import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;



import com.example.upkeepplants.ml.PlantDiseasemodel;
import com.example.upkeepplants.ml.PlantModel;



import org.tensorflow.lite.DataType;
import org.tensorflow.lite.support.image.TensorImage;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;

public class plant_disease extends AppCompatActivity {
    Button camera, gallery, predict, precaution;
    TextView result;
    Bitmap bitmap;
    ImageView imageView;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plant_disease);

        //getPermission();

        String[] labels = new String[38];
        int cnt =0;
        try {
            BufferedReader buffer = new BufferedReader(new InputStreamReader(getAssets().open("plant_labels.txt")));
            String line = buffer.readLine();
            while(line!= null){
                labels[cnt] = line;
                cnt++;
                line = buffer.readLine();

            }
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }

        camera = findViewById(R.id.button);
        gallery = findViewById(R.id.button2);
        predict = findViewById(R.id.predict);
//        precaution = findViewById(R.id.precaution);

        result = findViewById(R.id.result);
        imageView = findViewById(R.id.imageView);

        gallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent();
                intent.setAction(Intent.ACTION_GET_CONTENT);
                intent.setType("image/*");
                startActivityForResult(intent, 10);
            }
        });
        camera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                startActivityForResult(intent,12);
            }
        });

        predict.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                bitmap= Bitmap.createScaledBitmap(bitmap,244,244,true);

                try {
                    PlantModel model = PlantModel.newInstance(getApplicationContext());

                    // Creates inputs for reference.
                    TensorBuffer inputFeature0 = TensorBuffer.createFixedSize(new int[]{1, 244, 244, 3}, DataType.FLOAT32);
                    TensorImage tensorImage = new TensorImage(DataType.FLOAT32);
                    tensorImage.load(bitmap);
                    ByteBuffer byteBuffer = tensorImage.getBuffer();
                    inputFeature0.loadBuffer(byteBuffer);

                    // Runs model inference and gets result.
                    PlantModel.Outputs outputs = model.process(inputFeature0);
                    TensorBuffer outputFeature0 = outputs.getOutputFeature0AsTensorBuffer();

                    // Releases model resources if no longer used.
                    model.close();

                    result.setText(labels[getMax(outputFeature0.getFloatArray())]+" ");
                }

                catch (IOException e) {
                    // TODO Handle the exception
                }

            }

        });
    }
    int getMax(float[] arr){
        int max=0;
        for(int i=0; i<arr.length; i++){
            if(arr[i] > arr[max]) max=i;
        }
        return max;
    }





    protected void onActivityResult(int requestCode, int resultCode,@Nullable Intent data){
        if(requestCode==10){
            if(data!=null){
                Uri uri = data.getData();
                try {
                    bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), uri);
                    imageView.setImageBitmap((bitmap));

                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

        }
        else if (requestCode==12) {
            bitmap = (Bitmap) data.getExtras().get("data");
            imageView.setImageBitmap(bitmap);

        }
        super.onActivityResult(requestCode,resultCode,data);
    }

}


    