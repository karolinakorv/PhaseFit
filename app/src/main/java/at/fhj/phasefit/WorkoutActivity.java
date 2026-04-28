package at.fhj.phasefit;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import android.widget.LinearLayout;
import android.graphics.Color;
import android.util.TypedValue;

public class WorkoutActivity extends AppCompatActivity {

    private String currentPhase = "Follikelphase"; 
    private String selectedLocation = ""; // inside, outside, gym
    private LinearLayout llWorkoutList;
    private TextView tvRecommendationHeader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        MaterialToolbar toolbar = findViewById(R.id.toolbarWorkout);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        llWorkoutList = findViewById(R.id.llWorkoutList);
        MaterialButton btnInside = findViewById(R.id.btnInside);
        MaterialButton btnOutside = findViewById(R.id.btnOutside);
        MaterialButton btnGym = findViewById(R.id.btnGym);
        MaterialButton btnBack = findViewById(R.id.btnBackWorkout);
        
        tvRecommendationHeader = findViewById(R.id.tvRecommendationHeader);
        TextView tvPhaseInfo = findViewById(R.id.tvPhaseInfo);

        tvPhaseInfo.setText("Aktuelle Phase: " + currentPhase);

        btnInside.setOnClickListener(v -> {
            selectedLocation = "inside";
            updateWorkoutList();
        });

        btnOutside.setOnClickListener(v -> {
            selectedLocation = "outside";
            updateWorkoutList();
        });

        btnGym.setOnClickListener(v -> {
            selectedLocation = "gym";
            updateWorkoutList();
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void updateWorkoutList() {
        llWorkoutList.removeAllViews();
        tvRecommendationHeader.setVisibility(View.VISIBLE);
        
        String[] workouts;
        
        if (currentPhase.equals("Menstruation")) {
            if (selectedLocation.equals("inside")) {
                workouts = new String[]{"Armkreisen", "Kniebeugen (langsam)", "Sanftes Stretching"};
            } else if (selectedLocation.equals("outside")) {
                workouts = new String[]{"Gehen", "Frische Luft schnappen"};
            } else { // gym
                workouts = new String[]{"Crosstrainer (leicht)", "Step-Ups (langsam)"};
            }
        } else if (currentPhase.equals("Follikelphase")) {
            if (selectedLocation.equals("inside")) {
                workouts = new String[]{"Jumping Jacks", "Kniebeugen (Squats)", "Skater Jumps", "Schattenboxen"};
            } else if (selectedLocation.equals("outside")) {
                workouts = new String[]{"Joggen", "Treppensteigen", "Inlineskaten"};
            } else { // gym
                workouts = new String[]{"Beinpresse", "Ruderergometer", "Step-Ups"};
            }
        } else if (currentPhase.equals("Ovulation")) {
            if (selectedLocation.equals("inside")) {
                workouts = new String[]{"Burpees", "Jump Squats", "Mountain Climbers", "Kniehebelauf (High Knees)"};
            } else if (selectedLocation.equals("outside")) {
                workouts = new String[]{"Sprinten", "Berglauf (Hill Sprints)", "Schnelles Joggen"};
            } else { // gym
                workouts = new String[]{"Seilspringen", "Beinpresse (Intensiv)", "Ruderergometer (Sprints)"};
            }
        } else { // Lutealphase
            if (selectedLocation.equals("inside")) {
                workouts = new String[]{"Anfersen (Butt Kicks)", "Kniebeugen", "Armkreisen"};
            } else if (selectedLocation.equals("outside")) {
                workouts = new String[]{"Wandern", "Lockeres Gehen", "Inlineskaten"};
            } else { // gym
                workouts = new String[]{"Crosstrainer", "Leichtes Rudern", "Step-Ups"};
            }
        }

        for (String workout : workouts) {
            TextView tv = new TextView(this);
            tv.setText("✨ " + workout);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            tv.setPadding(0, 20, 0, 20);
            tv.setTextColor(Color.DKGRAY);
            llWorkoutList.addView(tv);
        }
    }
}