package edu.iastate.volley_project_1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private Button strBtn, jsonObjBtn, jsonArrBtn, imgBtn;
    private ImageView imgView;
    private TextView textView;
    private Context ctx;
    public final String IMAGE_URL = "https://dnm.nflximg.net/api/v6/2DuQlx0fM4wd1nzqm5BFBi6ILa8/AAAAQZrt_NpgmtQvVHRMLU-xTtEAgGlYzZ-E1hhV8tbxhXNMSBhjwliMmxqVQ8Ph2ocfT67tNSOLDdTmXqMlphPiwWILojSeQnMUD9VXCHkyl9po8DnDCsdKjCj74j0lY-Ep3mG29Io3j2XPEDSfhMMmKsyO.jpg?r=e66";
    public final String STRING_URL = "https://jsonplaceholder.typicode.com/users/1";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        strBtn = findViewById(R.id.stringBtn);
        jsonObjBtn = findViewById(R.id.jsonObjBtn);
        jsonArrBtn = findViewById(R.id.jsonArrBtn);
        imgBtn = findViewById(R.id.imageReqBtn);

        imgView = findViewById(R.id.imageView);
        textView = findViewById(R.id.main_text_view);

        strBtn.setOnClickListener(this);
        jsonObjBtn.setOnClickListener(this);
        jsonArrBtn.setOnClickListener(this);
        imgBtn.setOnClickListener(this);

        /* declare context to pass a reference to for the abstracted methods */
        ctx = getApplicationContext();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        /* set both to "gone", then the method will set the correct view to "visible" */
        textView.setVisibility(View.GONE);
        imgView.setVisibility(View.GONE);

        if (id == R.id.stringBtn) {
            StringRequester.requestString(STRING_URL, textView, ctx);
        } else if (id == R.id.jsonObjBtn) {
            Log.i("info", "I will be implementing this later");
        } else if (id == R.id.jsonArrBtn) {
            Log.i("info", "I will be implementing this later");
        } else if (id == R.id.imageReqBtn) {
            ImageRequester.requestImage(IMAGE_URL, imgView, ctx);
        }
    }
}
