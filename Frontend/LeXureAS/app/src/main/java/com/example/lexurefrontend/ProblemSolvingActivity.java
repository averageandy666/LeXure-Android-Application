package com.example.lexurefrontend;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

import org.java_websocket.WebSocket;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;
import org.json.JSONException;
import org.w3c.dom.Text;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import okio.ByteString;

/**
 * @author Cade N. Collison
 * @version 1
 *
 * Class for handling logic for the Collaborative Problem Solving Room in LeXure. This class implements
 * WebSocketListener which includes methods for websockets like opening, closing, receiving, and sending messages.
 *
 */
public class ProblemSolvingActivity extends AppCompatActivity implements WebSocketListener {

    /**
     * Area where person 2 will contribute.
     */
    public static ConstraintLayout p2_area;

    /**
     * Extras bundle for passed in information like usernames.
     */
    private Bundle extras;

    /**
     * The text area that a question will displayed in.
     */
    private EditText questionWindow;

    /**
     * The button to navigate back to profile.
     */
    private TextView backButton;

    private ImageButton addImageButton;
    private ImageView imagePreview;
    private Bitmap[] selectedImageBitmap;

    /**
     * The area to press to confirm that the user is confirming to submit to display their question.
     */
    private ConstraintLayout questionConfirm;

    /**
     * The are to click for the user to cancel their question being displayed.
     */
    private ConstraintLayout questionCancel;

    /**
     * The display area for person 1.
     */
    private TextView p1UsernameDisplay;

    /**
     * The display area for person 2.
     */
    private TextView p2UsernameDisplay;

    /**
     * The area to click to add a step for person 1.
     */
    private ConstraintLayout p1AddStepButton;

    /**
     * The area to click to add a step for person 2.
     */
    private ConstraintLayout p2AddStepButton;

    /**
     * The area that is populated when person 1 adds a step.
     */
    private RecyclerView p1StepsRecyclerView;

    /**
     * The area that is populated when person 2 adds a step.
     */
    private RecyclerView p2StepsRecyclerView;

    /**
     * The list for person 1's steps.
     */
    private List<Step> p1StepsList;

    /**
     * The list for person 2's steps.
     */
    private List<Step> p2StepsList;

    /**
     * Adapter for person 1's list of steps and display area.
     */
    private StepAdapter p1StepAdapter;

    /**
     * Adapter for person 2's list of steps and display area.
     */
    private StepAdapter p2StepAdapter;

    /**
     * The firstname of the current user.
     */
    private String userFirstName;

    /**
     * This method is invoked when the collaborative problem solving room has started. This method
     * initializes variables to display components and handles display visibilities dependent on
     * whether the current user is starting or joining the collaborative problem solving room.
     *
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_problem_solving_room);
        backButton = findViewById(R.id.problem_solving_room_back_btn);
        addImageButton = findViewById(R.id.add_question_image);

        extras = getIntent().getExtras();
        try {
            userFirstName = HomeActivity.userInfo.getString("firstName");
        } catch (JSONException e) { Log.e("",""); }

        p2_area = findViewById(R.id.b_person_layout);
        questionWindow = findViewById(R.id.review_question_text);
        TextView backButton = findViewById(R.id.problem_solving_room_back_btn);
        ConstraintLayout questionConfirm = findViewById(R.id.question_confirm);
        ConstraintLayout questionCancel = findViewById(R.id.question_cancel);
        TextView p1UsernameDisplay = findViewById(R.id.a_p1_username_display);
        p2UsernameDisplay = findViewById(R.id.b_username_display);
        ConstraintLayout p1AddStepButton = findViewById(R.id.a_add_step_button);
        p2AddStepButton = findViewById(R.id.b_add_step_button);
        p1StepsRecyclerView = findViewById(R.id.a_step_list);
        p2StepsRecyclerView = findViewById(R.id.step_list);

        questionConfirm.setOnClickListener(v -> {
            PSR_WebSocketManager.getInstance().sendMessage("[P] " + questionWindow.getText()); });
        questionCancel.setOnClickListener(v -> {
            questionWindow.setText(""); });

        backButton.setOnClickListener(v -> { startActivity(new Intent(ProblemSolvingActivity.this, HomeActivity.class)); });

        p1StepsList = new ArrayList<>();

        // android user starts room
        if (!extras.getBoolean("isJoining")) {
            p1StepAdapter = new StepAdapter(p1StepsList, true, position -> {
                Step step = p1StepsList.get(position); });
            p1StepsRecyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
            p1StepsRecyclerView.setAdapter(p1StepAdapter);
            p1UsernameDisplay.setText(userFirstName);
            p1StepsList.add(new Step(0, ""));
            p1AddStepButton.setVisibility(View.VISIBLE);
            p1AddStepButton.setOnClickListener(v -> {
                int index  = p1StepsList.size() - 1;
                /* get my specific StepViewHolder "Step" from the recyclerview */
                StepViewHolder stepViewHolder = (StepViewHolder) p1StepsRecyclerView.findViewHolderForAdapterPosition(index);
                /* get the EditText area */
                EditText stepEditText = stepViewHolder.itemView.findViewById(R.id.step_edit_text);
                /* Convert it to a string */
                String stepText = stepEditText.getText().toString();
                PSR_WebSocketManager.getInstance().sendMessage("{1} " + stepText);
            });
        }
        // postman user made room, android user joins
        else {
            p1StepAdapter = new StepAdapter(p1StepsList, false, position -> {
                Step step = p1StepsList.get(position); });
            p1StepsRecyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
            p1StepsRecyclerView.setAdapter(p1StepAdapter);
            setOtherUsername(HomeActivity.otherUserID, p1UsernameDisplay);

            p2_area.setVisibility(View.VISIBLE);
            p2UsernameDisplay.setText(userFirstName);
            p2StepsList = new ArrayList<>();
            p2StepsList.add(new Step(0, ""));
            p2StepAdapter = new StepAdapter(p2StepsList, true, position -> {
                Step step = p2StepsList.get(position);
            });
            p2StepsRecyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
            p2StepsRecyclerView.setAdapter(p2StepAdapter);
            p2AddStepButton.setVisibility(View.VISIBLE);
            p2AddStepButton.setOnClickListener(v -> {
                int index  = p2StepsList.size() - 1;
                /* get my specific StepViewHolder "Step" from the recyclerview */
                StepViewHolder stepViewHolder = (StepViewHolder) p2StepsRecyclerView.findViewHolderForAdapterPosition(index);
                /* get the EditText area */
                EditText stepEditText = stepViewHolder.itemView.findViewById(R.id.step_edit_text);
                /* Convert it to a string */
                String stepText = stepEditText.getText().toString();
                PSR_WebSocketManager.getInstance().sendMessage("{2} " + stepText);
            });
        }

        addImageButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 1);

        });

        PSR_WebSocketManager.getInstance().setWebSocketListener(ProblemSolvingActivity.this);
    }

    @Override
    public void onWebSocketOpen(ServerHandshake handshakedata) {}

    /**
     * This method handles the logic for on incoming message and how the app and its display should
     * change based on the message. The first 3 characters of the message is parsed as it indicates
     * a user's action and updates either the question display, person 1 display, or person 2 display.
     * It also handles when a user joins or leaves and changes the display and visibilities based on
     * a person joining or leaving.
     *
     * @param message The incoming string message.
     */
    @Override
    public void onWebSocketMessage(String message) {
        runOnUiThread(() -> {
            int joinerID;
            // problem update
            if (message.length() > 6 && message.substring(3,6).equals("[P]")) {
                questionWindow.setText(message.substring(7));
            }
            /* p1 message */
            if (message.length() > 6 && message.substring(3,6).equals("{1}")) {
                /* p1 is android user */
                if (!extras.getBoolean("isJoining")) {
                    int index  = p1StepsList.size() - 1;
                    p1StepsList.add(new Step(index + 1, ""));
                    p1StepAdapter.notifyItemInserted(index + 1);
                }
                /* p1 is postman user */
                else {
                    int p1index = p1StepsList.size() - 1;
                    p1StepsList.add(new Step(p1index, message.substring(7)));
                    p1StepAdapter.notifyItemInserted(p1index);
                }
            }
            /* p2 message */
            if (message.length() > 6 && message.substring(3,6).equals("{2}")) {
                /* p2 is android user */
                if (extras.getBoolean("isJoining")) {
                    int index  = p2StepsList.size() - 1;
                    p2StepsList.add(new Step(index + 1, ""));
                    p2StepAdapter.notifyItemInserted(index + 1);
                } // p2 is postman user
                else {
                    int p2index = p2StepsList.size();
                    p2StepsList.add(new Step(p2index, message.substring(7)));
                    p2StepAdapter.notifyItemInserted(p2index);
                }
            }
            /* android user joins postman made room */
            if (message.length() > 18) {
                if (message.substring(0,5).equals("User:")) {
                    joinerID = Integer.parseInt(message.substring(6,7));

                    if (joinerID != HomeActivity.userID) {
                        p2_area.setVisibility(View.VISIBLE);
                        setOtherUsername(joinerID, p2UsernameDisplay);
                        p2_area.setVisibility(View.VISIBLE);
                        p2StepsList = new ArrayList<>();
                        p2StepAdapter = new StepAdapter(p2StepsList, false, position -> {
                            Step step = p2StepsList.get(position);
                        });
                        p2StepsRecyclerView.setLayoutManager(new LinearLayoutManager(getApplicationContext()));
                        p2StepsRecyclerView.setAdapter(p2StepAdapter);
                    }
                }

                if (message.substring(2,14).equals("disconnected")) {
                    if (!message.substring(0,1).equals(String.valueOf(HomeActivity.userID))) {
                        Log.i("disconnection", String.valueOf(message.charAt(0)));
                        p2_area.setVisibility(View.GONE);
                        p2StepsList.clear();
                        p2StepAdapter = null;
                        p2AddStepButton.setVisibility(View.GONE);
                        p2StepsRecyclerView = null;
                    }
                }
            }
        });
    }

    @Override
    public void onWebSocketMessage(byte[] byteArray) {

    }

    @Override
    public void onWebSocketMessage(ByteString byteString) {

    }

    /**
     * This method changes the display for when a user leaves the collaborative room.
     *
     * @param code Websocket close code.
     * @param reason Reason for websocket's closure.
     * @param remote Websocket remote.
     */
    @Override
    public void onWebSocketClose(int code, String reason, boolean remote) {
        Log.i("onWebSocketClose", reason);
        startActivity(new Intent(ProblemSolvingActivity.this, HomeActivity.class));
    }

    /**
     * This method handles an error for the websocket.
     *
     * @param ex Error exception.
     */
    @Override
    public void onWebSocketError(Exception ex) { Log.i("onWebSocketError",ex.toString()); }

    /**
     * This helper method sets the user name of a specified TextView for either person 1 or 2 based
     * on the TextView passed in.
     *
     * @param id The id of the user that who's username will be displayed.
     * @param otherUsernameDisplay The TextView the is being changed based on either person 1 or 2.
     */
    private void setOtherUsername(int id, TextView otherUsernameDisplay) {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest (
                Request.Method.GET,
                "http://coms-3090-034.class.las.iastate.edu:8080/users/" + id,
                null,
                response -> {
                    try {
                        otherUsernameDisplay.setText(response.getString("firstName"));
                    } catch (JSONException e) {  Log.e("ERROR GETTING OTHER FIRSTNAME", e.toString()); }
                },
                error -> {
                    Log.e("ERROR GETTING USER [EMAIL]", error.toString());
                }
        );
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 1 && resultCode == Activity.RESULT_OK && data != null) {
            try {
                Uri selectedImageUri = data.getData();
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                ImageHelper.resizeBitmapToFitImageView(bitmap, imagePreview);

                selectedImageBitmap[0] = bitmap;

                imagePreview.setVisibility(View.VISIBLE);
                imagePreview.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * @author Cade N. Collison
     *
     * Class the handles the logic for assigning steps in a step list to the recycler view dislpay.
     */
    private class StepAdapter extends RecyclerView.Adapter<StepViewHolder> {
        private List<Step> stepsList;
        private boolean isEditable;
        private OnItemClickListener clickListener;

        /**
         * Constructor for creating a StepAdapter based on step list, edit mode, and click listener.
         *
         * @param stepsList The current person's list of steps made up of Step objects.
         * @param isEditable The boolean value for if the current user can edit these steps implying
         *                   that there are or aren't their own.
         * @param clickListener The click listener for handle clicks on the individual step displays.
         */
        public StepAdapter(List<Step> stepsList, boolean isEditable , OnItemClickListener clickListener) {
            this.stepsList = stepsList;
            this.clickListener = clickListener;
            this.isEditable = isEditable;
        }

        /**
         * This method creates a view holder for a person's step.
         *
         * @param parent The ViewGroup into which the new View will be added after it is bound to
         *               an adapter position.
         * @param ViewType The view type of the new View.
         *
         * @return StepViewHolder A unique StepViewHolder object.
         */
        @NonNull
        @Override
        public StepViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int ViewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.step_item, parent, false);
            return new StepViewHolder(view, clickListener, isEditable);
        }

        /**
         * This method binds each step to the unique step list for each respective user.
         *
         * @param holder The ViewHolder which should be updated to represent the contents of the
         *        item at the given position in the data set.
         * @param position The position of the item within the adapter's data set.
         */
        @Override
        public void onBindViewHolder(@NonNull StepViewHolder holder, int position) {
            Step step = stepsList.get(position);
            holder.stepString.setText(step.getStepText());
        }

        /**
         * This method returns the size of the current person's step list.
         *
         * @return Integer The size of the step list.
         */
        @Override
        public int getItemCount() { return stepsList.size(); }
    }

    /**
     * @author Cade N. Collison
     */
    public static class StepViewHolder extends RecyclerView.ViewHolder {

        /**
         * EditText display for an individual step.
         */
        EditText stepInfo;

        /**
         * The step content for this specific step.
         */
        TextView stepString;

        /**
         * This method assign an individual step's display components based on the Step object that
         * it is matched to.
         *
         * @param itemView The view the is matched to the current Step object.
         * @param clickListener The OnItemClickListener interface that handles click logic for this step.
         * @param isEditable The boolean value for whether this step can be edited implying that is it
         *                   or is not the current person's step.
         */
        public StepViewHolder(@NonNull View itemView, OnItemClickListener clickListener, boolean isEditable) {
            super(itemView);
            stepInfo = itemView.findViewById(R.id.step_edit_text);
            stepString = itemView.findViewById(R.id.step_string_text);
            if (isEditable) {
                stepInfo.setVisibility(View.VISIBLE);
            } else {
                stepString.setVisibility(View.VISIBLE);
            }
        }
    }

    /**
     * Interface that handles the logic for when a step has been clicked.
     */
    public interface OnItemClickListener {

        /**
         * This method is a base method for when something has been clicked and matched to some position.
         * In this case, when a step has been clicked.
         *
         * @param position The position of a clickable object inside of a larger structure. In this
         *                 case, a step inside of the step list.
         */
        void onItemClick(int position);
    }

    /**
     * @author Cade N. Collison
      *
     * Class the holds the information for each individual step.
     */
    private class Step {

        /**
         * The index of the current step's position in the step list.
         */
        private int index;

        /**
         * The text contents of the current step.
         */
        private String stepText;

        /**
         * @author Cade N. Collison
         *
         * @param index The index of the current step in the step list.
         * @param stepText The text contents of the current step.
         */
        public Step(int index, String stepText) {
            this.index = index;
            this.stepText = stepText;
        }

        /**
         * This method returns the index of this step in the step list.
         *
         * @return int The index of a this step in the step list.
         */
        public int getStepIndex() { return index; }

        /**
         * This method returns the text contents of this step.
         *
         * @return String The text contents of this step.
         */
        public String getStepText() { return stepText; }

        /**
         * This method changes the text contents of this step.
         *
         * @param newStepText The new text contents to be assigned to this step.
         */
        public void setStepText(String newStepText) { this.stepText = newStepText; }
    }
}

