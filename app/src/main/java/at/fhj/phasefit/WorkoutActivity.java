package at.fhj.phasefit;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.MoodEntry;
import at.fhj.phasefit.database.PeriodEntry;
import at.fhj.phasefit.database.WorkoutSession;

public class WorkoutActivity extends AppCompatActivity {

    private String currentPhase = "Unbekannt";
    private TextView tvPhaseInfo;
    private TextView tvPhaseWorkoutRecommendation;
    private TextView tvNoWorkoutsHint;
    private LinearLayout llWorkoutHistoryContainer;
    private int painLevel = 0;
    private String lastMood = "";
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        db = AppDatabase.getInstance(this);

        // Bind Views
        tvPhaseInfo = findViewById(R.id.tvPhaseInfo);
        tvPhaseWorkoutRecommendation = findViewById(R.id.tvPhaseWorkoutRecommendation);
        tvNoWorkoutsHint = findViewById(R.id.tvNoWorkoutsHint);
        llWorkoutHistoryContainer = findViewById(R.id.llWorkoutHistoryContainer);

        MaterialToolbar toolbar = findViewById(R.id.toolbarWorkout);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        findViewById(R.id.btnStartLiveWorkout).setOnClickListener(v -> {
            startActivity(new Intent(this, LiveWorkoutActivity.class));
        });

        findViewById(R.id.btnBackWorkout).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Daten bei jedem Anzeigen aktualisieren (z.B. nach Beenden eines Workouts)
        calculateCurrentPhase();
        loadMoodAndPain();
        updatePhaseRecommendation();
        loadWorkoutHistory();
    }

    private void loadMoodAndPain() {
        // Schmerzlevel laden
        painLevel = db.symptomDao().getLatestPainLevel();

        // Letzte Stimmung laden
        List<MoodEntry> moods = db.moodDao().getAllEntries();
        if (!moods.isEmpty()) {
            lastMood = moods.get(0).moodName;
        }
    }

    private void calculateCurrentPhase() {
        PeriodEntry lastEntry = db.periodDao().getLastEntry();

        if (lastEntry == null) {
            currentPhase = "Unbekannt";
            tvPhaseInfo.setText("Zyklusphase: Unbekannt");
            return;
        }

        long lastPeriodStart = lastEntry.startDate;
        long diffInMillis = System.currentTimeMillis() - lastPeriodStart;
        long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis);
        int cycleDay = (int) (diffInDays % 28) + 1;

        if (cycleDay <= 5) currentPhase = "Menstruation";
        else if (cycleDay <= 13) currentPhase = "Follikelphase";
        else if (cycleDay == 14) currentPhase = "Ovulation";
        else currentPhase = "Lutealphase";

        tvPhaseInfo.setText("Zyklusphase: " + currentPhase);
    }

    private void updatePhaseRecommendation() {
        if (currentPhase.equals("Unbekannt")) {
            tvPhaseWorkoutRecommendation.setText("Bitte trage deine Periode im Kalender ein, um personalisierte Trainingsempfehlungen zu erhalten.");
            return;
        }

        StringBuilder recommendation = new StringBuilder();

        // Warndialoge vorschalten, falls Schmerzen hoch sind oder Müdigkeit vorliegt
        if (painLevel > 5) {
            recommendation.append("Achtung: Aufgrund deiner Schmerzen (")
                    .append(painLevel)
                    .append("/10) solltest du heute lieber pausieren oder nur ganz sanfte Dehnübungen machen.\n\n");
        } else if (lastMood.equalsIgnoreCase("Müde")) {
            recommendation.append("Hinweis: Du fühlst dich müde. Reduziere die Intensität und mach heute lieber ein leichtes Regenerationstraining.\n\n");
        }

        // Empfehlung basierend auf Phase
        switch (currentPhase) {
            case "Menstruation":
                recommendation.append("In deiner Menstruationsphase ist deine Energie am niedrigsten. Wir empfehlen sanftes Yoga, Stretching oder entspannte Spaziergänge. Vermeide heute schweres Krafttraining.");
                break;
            case "Follikelphase":
                recommendation.append("Deine Energie steigt spürbar an! Ein optimaler Zeitpunkt, um Kraft und Ausdauer aufzubauen. Perfekt für Kniebeugen, Ausdauersport oder intensiveres Krafttraining.");
                break;
            case "Ovulation":
                recommendation.append("Höchstleistung! Dein Östrogenspiegel ist am höchsten. Du hast maximale Kraft und Ausdauer. Der perfekte Tag für schwere Krafteinheiten (z. B. Kreuzheben) oder High-Intensity-Intervalle.");
                break;
            case "Lutealphase":
                recommendation.append("Deine Energie nimmt langsam ab. Empfehlenswert sind jetzt moderates Ausdauertraining (z. B. Rudergerät, Crosstrainer) und stabilisierende Kraftübungen (Planks, Core-Training).");
                break;
        }

        tvPhaseWorkoutRecommendation.setText(recommendation.toString());
    }

    private void loadWorkoutHistory() {
        llWorkoutHistoryContainer.removeAllViews();

        List<WorkoutSession> sessions = db.workoutSessionDao().getAllSessions();

        if (sessions.isEmpty()) {
            tvNoWorkoutsHint.setVisibility(View.VISIBLE);
            return;
        }

        tvNoWorkoutsHint.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);
        SimpleDateFormat sdf = new SimpleDateFormat("dd. MMM yyyy, HH:mm", Locale.GERMAN);

        for (WorkoutSession session : sessions) {
            View itemView = inflater.inflate(R.layout.item_workout_history, llWorkoutHistoryContainer, false);

            TextView tvTitle = itemView.findViewById(R.id.tvHistoryTitle);
            TextView tvDate = itemView.findViewById(R.id.tvHistoryDate);
            TextView tvMetrics = itemView.findViewById(R.id.tvHistoryMetrics);
            View btnDelete = itemView.findViewById(R.id.btnDeleteHistory);

            tvTitle.setText(session.name);
            tvDate.setText(sdf.format(new Date(session.startTime)));

            long durationMinutes = (session.endTime - session.startTime) / 60000;
            String metricsText = String.format(Locale.GERMAN, "Dauer: %d Min. | %.1f kcal | %s",
                    durationMinutes,
                    session.caloriesBurned,
                    session.avgHeartRate > 0 ? session.avgHeartRate + " bpm" : "- bpm"
            );
            tvMetrics.setText(metricsText);

            // Click auf Eintrag öffnet Details
            itemView.setOnClickListener(v -> {
                Intent intent = new Intent(WorkoutActivity.this, WorkoutSummaryActivity.class);
                intent.putExtra("SESSION_ID", session.id);
                startActivity(intent);
            });

            // Delete-Icon click
            btnDelete.setOnClickListener(v -> {
                new AlertDialog.Builder(WorkoutActivity.this)
                        .setTitle("Training löschen")
                        .setMessage("Möchtest du dieses Training wirklich dauerhaft aus deinem Verlauf löschen?")
                        .setPositiveButton("Ja, löschen", (dialog, which) -> {
                            db.workoutSessionDao().delete(session);
                            db.workoutSetDao().deleteSetsForSession(session.id);
                            loadWorkoutHistory();
                            Toast.makeText(WorkoutActivity.this, "Training gelöscht", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Abbrechen", null)
                        .show();
            });

            llWorkoutHistoryContainer.addView(itemView);
        }
    }
}