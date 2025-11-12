package edu.iastate.experiment3;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.util.Random;

/**
 * @author Cade N. Collison
 */
public class MainActivity extends AppCompatActivity {

    private TextView previousCoordinates;
    private TextView averageCoordinates;
    private LinearLayout buttonContainer;
    private AppCompatButton pressButton;
    private TextView buttonCoordinates;
    private Random rand;
    private float clickNum;
    private float totalX;
    private float totalY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        /* initialize logic variable */
        rand = new Random();
        clickNum = 0;

        /* initialize UI elements */
        previousCoordinates = findViewById(R.id.previous_coordinates_display);
        averageCoordinates = findViewById(R.id.average_coordinates_display);
        buttonContainer = findViewById(R.id.buttonContainer);
        pressButton = findViewById(R.id.press_button);
        buttonCoordinates = findViewById(R.id.coordinates_display);

        pressButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                float rX;
                float rY;
                String coordinates = "x: ";
                String avgCoordinates = "x: ";
                clickNum++;

                /* suggested fix from Android Studio to ensure accurate device version while running */
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
                    buttonContainer.setX(rX = rand.nextFloat(400));
                    totalX += rX;
                    coordinates += rX+"\ny: ";
                    avgCoordinates += String.valueOf(totalX / clickNum) + "\ny: ";
                }

                /* same suggestion */
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {

                    /* ensuring button doesn't appear in top header */
                    buttonContainer.setY(rY = rand.nextFloat(800) + 300);
                    totalY += rY;
                    coordinates += rY;
                    avgCoordinates += String.valueOf(totalY / clickNum);
                }

                /* update textviews to show up to date coordinate information */
                averageCoordinates.setText((CharSequence) avgCoordinates);
                previousCoordinates.setText(buttonCoordinates.getText());
                buttonCoordinates.setText((CharSequence) coordinates);
            }
        });
    }
}