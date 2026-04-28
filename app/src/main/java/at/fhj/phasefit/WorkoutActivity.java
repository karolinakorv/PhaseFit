package at.fhj.phasefit;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import android.widget.LinearLayout;
import android.graphics.Color;
import android.util.TypedValue;

public class WorkoutActivity extends AppCompatActivity {

    private String currentPhase = "Follikelphase"; 
    private boolean isInside = true;
    private LinearLayout llWorkoutList;
    private TextView tvRecommendationHeader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        llWorkoutList = new LinearLayout(this);
        llWorkoutList.setOrientation(LinearLayout.VERTICAL);
        
        View rv = findViewById(R.id.rvWorkouts);
        if (rv != null) rv.setVisibility(View.GONE);
        
        LinearLayout container = findViewById(R.id.llToggle).getParent() instanceof LinearLayout ? 
                (LinearLayout) findViewById(R.id.llToggle).getParent() : null;
        
        if (container != null) {
            container.addView(llWorkoutList);
        }

        MaterialButton btnInside = findViewById(R.id.btnInside);
        MaterialButton btnOutside = findViewById(R.id.btnOutside);
        tvRecommendationHeader = findViewById(R.id.tvRecommendationHeader);
        TextView tvPhaseInfo = findViewById(R.id.tvPhaseInfo);

        tvPhaseInfo.setText("Aktuelle Phase: " + currentPhase);

        btnInside.setOnClickListener(v -> {
            isInside = true;
            updateWorkoutList();
        });

        btnOutside.setOnClickListener(v -> {
            isInside = false;
            updateWorkoutList();
        });
    }

    private void updateWorkoutList() {
        llWorkoutList.removeAllViews();
        tvRecommendationHeader.setVisibility(View.VISIBLE);
        
        String[] workouts;
        
        if (currentPhase.equals("Menstruation")) {
            workouts = isInside ? new String[]{"Sanftes Yoga", "Stretching", "Meditation"} 
                               : new String[]{"Langsamer Spaziergang", "Frische Luft schnappen"};
        } else if (currentPhase.equals("Follikelphase")) {
            workouts = isInside ? new String[]{"HIIT Workout", "Krafttraining", "Tanzen"} 
                               : new String[]{"Joggen", "Radfahren", "Bootcamp im Park"};
        } else if (currentPhase.equals("Ovulation")) {
            workouts = isInside ? new String[]{"Intensives Kraftsport", "Zumba", "Boxen"} 
                               : new String[]{"Laufen (Intervall)", "Mountainbiken", "Tennis"};
        } else { // Lutealphase
            workouts = isInside ? new String[]{"Pilates", "Moderates Krafttraining", "Yoga Flow"} 
                               : new String[]{"Power Walking", "Leichtes Joggen", "Wandern"};
        }

        for (String workout : workouts) {
            TextView tv = new TextView(this);
            tv.setText("✨ " + workout);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            tv.setPadding(0, 16, 0, 16);
            tv.setTextColor(Color.DKGRAY);
            llWorkoutList.addView(tv);
        }
    }
}