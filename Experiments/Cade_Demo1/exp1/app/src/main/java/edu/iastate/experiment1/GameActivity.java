package edu.iastate.experiment1;

import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

/**
 * @author Cade Collison
 */
public class GameActivity extends AppCompatActivity {

    private AppCompatButton redBtn;
    private AppCompatButton blueBtn;
    private AppCompatButton greenBtn;
    private AppCompatButton yellowBtn;
    private ArrayList<AppCompatButton> colorBtns;
    private View colorDisplay1;
    private View colorDisplay2;
    private View colorDisplay3;
    private View colorDisplay4;
    private ArrayList<View> colorDisplayViews;
    private Timer timer;
    private int displayCount;
    private boolean running;
    private String answerString;
    private String guessString;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);

        /* logic for the game */
        running = true;
        guessString = "";
        generateAnswerString();

        /* list for each color button */
        colorBtns = new ArrayList<AppCompatButton>();

        /* list for color displays */
        colorDisplayViews = new ArrayList<View>();

        /* declare each color button and add them to color buttons list */
        colorBtns.add(redBtn = findViewById(R.id.red_button));
        colorBtns.add(blueBtn = findViewById(R.id.blue_button));
        colorBtns.add(greenBtn = findViewById(R.id.green_button));
        colorBtns.add(yellowBtn = findViewById(R.id.yellow_button));

        /* declare each color display and add them to color displays list */
        colorDisplayViews.add(colorDisplay1 = findViewById(R.id.colorDisplay1));
        colorDisplayViews.add(colorDisplay2 = findViewById(R.id.colorDisplay2));
        colorDisplayViews.add(colorDisplay3 = findViewById(R.id.colorDisplay3));
        colorDisplayViews.add(colorDisplay4 = findViewById(R.id.colorDisplay4));

        /* nested lambda functions to execute changing color logic for color buttons */
        colorBtns.forEach(button -> {
            button.setOnClickListener(v -> {
                /* create timer */
                timer = new Timer();

                /* a button's color is Drawable object that cna be casted to a ColorDrawable */
                /* a ColorDrawable has an int representation of a color which can be compared */
                ColorDrawable color = (ColorDrawable) button.getBackground();
                int colorInt = color.getColor();

                /* int representations found through logging */
                switch (colorInt) {
                    case -30327:
                        button.setBackgroundResource(R.color.red);
                        colorDisplayViews.get(displayCount % 4).setBackgroundResource(R.color.red);
                        guessString += "r";
                        break;
                    case -6771201:
                        button.setBackgroundResource(R.color.blue);
                        colorDisplayViews.get(displayCount % 4).setBackgroundResource(R.color.blue);
                        guessString += "b";
                        break;
                    case -5308520:
                        button.setBackgroundResource(R.color.green);
                        colorDisplayViews.get(displayCount % 4).setBackgroundResource(R.color.green);
                        guessString += "g";
                        break;
                    case -2664:
                        button.setBackgroundResource(R.color.yellow);
                        colorDisplayViews.get(displayCount % 4).setBackgroundResource(R.color.yellow);
                        guessString += "y";
                        break;
                }
                resetTask(timer, button, colorInt, 250);
                displayCount++;

                if (displayCount % 4 == 0) {
                    int resultColor = 0;
                    if (guessString.equals(answerString)) {
                        resultColor = R.color.green;
                        generateAnswerString();
                    } else {
                        resultColor = R.color.red;
                    }
                    int finalResultColor = resultColor;
                    colorDisplayViews.forEach(display -> {
                        display.setBackgroundResource(finalResultColor);
                    });
                    blink(timer, colorDisplayViews, R.color.gray);
                    guessString = "";
                }
            });
        });
    }

    /**
     * Abstraction of TimerTask run method for scheduling tasks to be executed at a specific delay time.
     * Citation: READEME.md -> References -> TimerTask
     *
     * @param timer
     * @param button
     * @param color
     * @param delay
     */
    private void resetTask(Timer timer, AppCompatButton button, int color, int delay) {
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                switch (color) {
                    case -30327:
                        button.setBackgroundResource(R.color.light_red);
                        break;
                    case -6771201:
                        button.setBackgroundResource(R.color.light_blue);
                        break;
                    case -5308520:
                        button.setBackgroundResource(R.color.light_green);
                        break;
                    case -2664:
                        button.setBackgroundResource(R.color.light_yellow);
                        break;
                }
            }
        }, delay);
    }

    private void blink(Timer timer, ArrayList<View> displays, int color) {
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                displays.forEach(display -> {
                    display.setBackgroundResource(color);
                });
            }
        }, 2500);
    }

    private void generateAnswerString() {
        Random rand = new Random();
        ArrayList<Character> chars = new ArrayList<Character>();
        int randNum;
        chars.add('r');
        chars.add('b');
        chars.add('g');
        chars.add('y');
        answerString = "";
        while (!chars.isEmpty()) {
            randNum = rand.nextInt(chars.size());
            answerString += chars.get(randNum);
            chars.remove(randNum);
        }
        Log.i("answer", answerString);
    }
}

