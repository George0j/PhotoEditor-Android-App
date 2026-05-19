package com.android.quizapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.ui.AppBarConfiguration;

import com.android.quizapp.databinding.ActivityMainBinding;

import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.OutputStream;

public class MainActivity extends AppCompatActivity {
    ImageView iV;
    Button btnUpload, btndownLoad;
    Bitmap OriginalBitmap, EditedBitmap;

    private static final int PICK_IMAGE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        iV = findViewById(R.id.imageView);
        btnUpload = findViewById(R.id.btnUpload);
        btndownLoad = findViewById(R.id.btnDownload);

        btnUpload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGallary();
            }
        });
        btndownLoad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveImage();
            }
        });

    }
    protected void openGallary(){
        Intent gallary = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(gallary,PICK_IMAGE);
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null) {
            try {
                Uri imageUri = data.getData();
                OriginalBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);

                //filters & brightness
                EditedBitmap = increaseBrightness(OriginalBitmap,40);
                iV.setImageBitmap(EditedBitmap);
                iV.setImageBitmap(EditedBitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    private Bitmap increaseBrightness(Bitmap bmp, int value){
        Bitmap result = Bitmap.createBitmap(bmp.getWidth(),bmp.getHeight(),bmp.getConfig());
        Canvas canvas = new Canvas(result);
        Paint paint = new Paint();

        ColorMatrix cm =  new ColorMatrix(new float[]{
                1, 0, 0, 0, value,
                0, 1, 0, 0, value,
                0, 0, 1, 0, value,
                0, 0, 0, 1, 0
        });

        paint.setColorFilter(new ColorMatrixColorFilter(cm));
        canvas.drawBitmap(bmp,0, 0, paint);

        return result;
        }
    private void saveImage (){
        try{
            String filename = "EditedImage_" + System.currentTimeMillis() + ".jpg";
            OutputStream fos = getContentResolver().openOutputStream(
                    MediaStore.Images.Media.insertImage(
                            getContentResolver(),
                            EditedBitmap,
                            filename,
                            "Filtered Image"
                    )!= null
                            ? Uri.parse(MediaStore.Images.Media.insertImage(
                            getContentResolver(),
                            EditedBitmap,
                            filename,
                            "Filtered Image"))
                            : null
            );
            Toast.makeText(this, "Image saved successfully",Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Save Failed!", Toast.LENGTH_SHORT).show();
        }
        }
    }
