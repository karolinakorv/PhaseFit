package at.fhj.phasefit;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.WorkoutSession;
import at.fhj.phasefit.database.WorkoutSet;

public class WorkoutSummaryActivity extends BaseActivity {

    private TextView tvSummaryDuration, tvSummaryVolume, tvSummarySets;
    private TextView tvSummaryCalories, tvSummaryAvgHR, tvSummaryMaxHR;
    private LinearLayout llExercisesSummaryContainer;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout_summary);

        db = AppDatabase.getInstance(this);

        initViews();

        int sessionId = getIntent().getIntExtra("SESSION_ID", -1);
        if (sessionId != -1) {
            loadWorkoutData(sessionId);
        }

        findViewById(R.id.btnDone).setOnClickListener(v -> finish());
    }

    private void initViews() {
        tvSummaryDuration = findViewById(R.id.tvSummaryDuration);
        tvSummaryVolume = findViewById(R.id.tvSummaryVolume);
        tvSummarySets = findViewById(R.id.tvSummarySets);
        tvSummaryCalories = findViewById(R.id.tvSummaryCalories);
        tvSummaryAvgHR = findViewById(R.id.tvSummaryAvgHR);
        tvSummaryMaxHR = findViewById(R.id.tvSummaryMaxHR);
        llExercisesSummaryContainer = findViewById(R.id.llExercisesSummaryContainer);

        Toolbar toolbar = findViewById(R.id.toolbarSummary);
        setSupportActionBar(toolbar);
    }

    private void loadWorkoutData(int sessionId) {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        // Translate Layout Views dynamically
        Toolbar toolbar = findViewById(R.id.toolbarSummary);
        if (toolbar != null) {
            toolbar.setTitle(isEn ? "Your Workout Success" : "Dein Trainingserfolg");
        }

        TextView tvSummaryStatsHeader = findViewById(R.id.tvSummaryStatsHeader);
        if (tvSummaryStatsHeader != null) {
            tvSummaryStatsHeader.setText(isEn ? "Workout Strength Metrics" : "Kraftwerte des Trainings");
        }
        TextView tvSummaryLabelDuration = findViewById(R.id.tvSummaryLabelDuration);
        if (tvSummaryLabelDuration != null) {
            tvSummaryLabelDuration.setText(isEn ? "Duration:" : "Dauer:");
        }
        TextView tvSummaryLabelVolume = findViewById(R.id.tvSummaryLabelVolume);
        if (tvSummaryLabelVolume != null) {
            tvSummaryLabelVolume.setText(isEn ? "Total Weight:" : "Gesamtgewicht:");
        }
        TextView tvSummaryLabelSets = findViewById(R.id.tvSummaryLabelSets);
        if (tvSummaryLabelSets != null) {
            tvSummaryLabelSets.setText(isEn ? "Total Sets:" : "Sätze gesamt:");
        }

        TextView tvSummaryFitbitHeader = findViewById(R.id.tvSummaryFitbitHeader);
        if (tvSummaryFitbitHeader != null) {
            tvSummaryFitbitHeader.setText(isEn ? "Fitbit Smartwatch Summary" : "Fitbit Smartwatch-Zusammenfassung");
        }
        TextView tvSummaryLabelCalories = findViewById(R.id.tvSummaryLabelCalories);
        if (tvSummaryLabelCalories != null) {
            tvSummaryLabelCalories.setText(isEn ? "Active Calories:" : "Aktiv-Kalorien:");
        }
        TextView tvSummaryLabelAvgHR = findViewById(R.id.tvSummaryLabelAvgHR);
        if (tvSummaryLabelAvgHR != null) {
            tvSummaryLabelAvgHR.setText(isEn ? "Average Heart Rate:" : "Durchschnittlicher Puls:");
        }
        TextView tvSummaryLabelMaxHR = findViewById(R.id.tvSummaryLabelMaxHR);
        if (tvSummaryLabelMaxHR != null) {
            tvSummaryLabelMaxHR.setText(isEn ? "Peak Heart Rate:" : "Spitzenpuls:");
        }

        TextView tvSummaryExercisesHeader = findViewById(R.id.tvSummaryExercisesHeader);
        if (tvSummaryExercisesHeader != null) {
            tvSummaryExercisesHeader.setText(isEn ? "Exercise History" : "Übungsverlauf");
        }

        com.google.android.material.button.MaterialButton btnDone = findViewById(R.id.btnDone);
        if (btnDone != null) {
            btnDone.setText(isEn ? "Done" : "Fertig");
        }

        // 1. Session aus DB laden (Einfache Schleife für bessere Verständlichkeit)
        WorkoutSession session = null;
        for (WorkoutSession s : db.workoutSessionDao().getAllSessions()) {
            if (s.id == sessionId) {
                session = s;
                break;
            }
        }

        if (session == null) {
            return;
        }

        // 2. Sätze für diese Session laden
        List<WorkoutSet> sets = db.workoutSetDao().getSetsForSession(sessionId);

        // 3. Dauer berechnen
        long durationMillis = session.endTime - session.startTime;
        int seconds = (int) (durationMillis / 1000);
        int minutes = seconds / 60;
        seconds = seconds % 60;
        int hours = minutes / 60;
        minutes = minutes % 60;

        if (hours > 0) {
            tvSummaryDuration.setText(String.format(Locale.getDefault(), isEn ? "%02d:%02d:%02d hrs" : "%02d:%02d:%02d Std.", hours, minutes, seconds));
        } else {
            tvSummaryDuration.setText(String.format(Locale.getDefault(), isEn ? "%02d:%02d min" : "%02d:%02d Min.", minutes, seconds));
        }

        // 4. Sätze und Gesamtvolumen berechnen
        tvSummarySets.setText(String.valueOf(sets.size()));

        double totalVolume = 0;
        for (WorkoutSet set : sets) {
            totalVolume += set.weight * set.reps;
        }
        tvSummaryVolume.setText(String.format(Locale.getDefault(), "%.1f kg", totalVolume));

        // 5. Fitbit/Smartwatch Werte anzeigen
        tvSummaryCalories.setText(session.caloriesBurned > 0 ? String.format(Locale.getDefault(), "%.1f kcal", session.caloriesBurned) : "-");
        tvSummaryAvgHR.setText(session.avgHeartRate > 0 ? session.avgHeartRate + " bpm" : "-");
        tvSummaryMaxHR.setText(session.maxHeartRate > 0 ? session.maxHeartRate + " bpm" : "-");

        // 6. Übungsverlauf in der UI auflisten (Gruppieren nach Übung)
        Map<String, List<WorkoutSet>> groupedSets = new LinkedHashMap<>();
        for (WorkoutSet set : sets) {
            if (!groupedSets.containsKey(set.exerciseName)) {
                groupedSets.put(set.exerciseName, new ArrayList<>());
            }
            groupedSets.get(set.exerciseName).add(set);
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Map.Entry<String, List<WorkoutSet>> entry : groupedSets.entrySet()) {
            View summaryItem = inflater.inflate(R.layout.item_summary_exercise, llExercisesSummaryContainer, false);

            TextView tvExName = summaryItem.findViewById(R.id.tvSummaryExName);
            TextView tvExDetails = summaryItem.findViewById(R.id.tvSummaryExDetails);

            // Display localized exercise name if possible
            tvExName.setText(Localizer.get(this, entry.getKey()));

            StringBuilder detailsBuilder = new StringBuilder();
            for (WorkoutSet set : entry.getValue()) {
                detailsBuilder.append(isEn ? "Set " : "Satz ").append(set.setIndex)
                        .append(": ").append(set.weight).append(" kg × ")
                        .append(set.reps).append("\n");
            }
            // Letztes Newline abschneiden
            if (detailsBuilder.length() > 0) {
                detailsBuilder.setLength(detailsBuilder.length() - 1);
            }

            tvExDetails.setText(detailsBuilder.toString());
            llExercisesSummaryContainer.addView(summaryItem);
        }
    }
}
