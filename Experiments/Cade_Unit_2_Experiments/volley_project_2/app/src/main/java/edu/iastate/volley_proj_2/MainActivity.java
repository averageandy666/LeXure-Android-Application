package edu.iastate.volley_proj_2;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private Button strBtn;
//    ImageView headerImg;
    public final static String IMG_URL = "https://www.themanual.com/wp-content/uploads/sites/9/2020/11/coffeebean.jpg?p=1";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        strBtn = findViewById(R.id.btn);

        /* button click listeners */
        strBtn.setOnClickListener(this);

//        Imager.initializeImage(IMG_URL, headerImg, getApplication());
    }

    @Override
    public void onClick(View v) {
        Log.i("","");
    }
}
