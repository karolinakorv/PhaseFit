package at.fhj.phasefit;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.WorkoutSession;
import at.fhj.phasefit.database.WorkoutSet;

public class LiveWorkoutActivity extends BaseActivity {

    private TextView tvTimer;
    private LinearLayout llExercisesContainer;
    private long startTime;
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private AppDatabase db;
    private HealthConnectManager healthConnectManager;

    // Timer Runnable, das jede Sekunde aufgerufen wird
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            long millis = System.currentTimeMillis() - startTime;
            int seconds = (int) (millis / 1000);
            int minutes = seconds / 60;
            seconds = seconds % 60;
            int hours = minutes / 60;
            minutes = minutes % 60;

            if (hours > 0) {
                tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds));
            } else {
                tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
            }

            timerHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_workout);

        db = AppDatabase.getInstance(this);
        healthConnectManager = new HealthConnectManager();

        tvTimer = findViewById(R.id.tvTimer);
        llExercisesContainer = findViewById(R.id.llExercisesContainer);

        // Startzeit festhalten und Timer starten
        startTime = System.currentTimeMillis();
        timerHandler.postDelayed(timerRunnable, 0);

        // Preload exercise if passed in intent from Workout recommendations page
        String initialExercise = getIntent().getStringExtra("INITIAL_EXERCISE");
        if (initialExercise != null && !initialExercise.isEmpty()) {
            addExerciseToUI(initialExercise);
        }

        findViewById(R.id.btnAddExercise).setOnClickListener(v -> showAddExerciseDialog());
        findViewById(R.id.btnFinishWorkout).setOnClickListener(v -> showFinishConfirmationDialog());
    }

    // Dialog zum Hinzufügen einer Übung anzeigen
    private void showAddExerciseDialog() {
        String[] popularExercises = {
                "Kniebeugen (Squats)", "Bankdrücken (Bench Press)", "Kreuzheben (Deadlift)",
                "Schulterdrücken (Overhead Press)", "Klimmzüge (Pull-Ups)", "Liegestütze (Push-Ups)",
                "Bizepscurls (Bicep Curls)", "Trizeps-Dips", "Ausfallschritte (Lunges)", "Plank (Unterarmstütz)"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Übung auswählen");
        builder.setItems(popularExercises, (dialog, which) -> {
            addExerciseToUI(popularExercises[which]);
        });
        builder.setNeutralButton("Eigene Übung", (dialog, which) -> {
            showCustomExerciseDialog();
        });
        builder.setNegativeButton("Abbrechen", null);
        builder.show();
    }

    // Dialog für eine benutzerdefinierte Übung
    private void showCustomExerciseDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Eigene Übung eingeben");

        final EditText input = new EditText(this);
        input.setHint("z.B. Beinpresse");
        builder.setView(input);

        builder.setPositiveButton("Hinzufügen", (dialog, which) -> {
            String name = input.getText().toString().trim();
            if (!name.isEmpty()) {
                addExerciseToUI(name);
            } else {
                Toast.makeText(this, "Name darf nicht leer sein", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Abbrechen", null);
        builder.show();
    }

    // Übungskarte dynamisch in die Ansicht einfügen
    private void addExerciseToUI(String name) {
        View exerciseCard = LayoutInflater.from(this).inflate(R.layout.item_live_exercise, llExercisesContainer, false);

        TextView tvName = exerciseCard.findViewById(R.id.tvExerciseName);
        tvName.setText(name);

        LinearLayout llSetsContainer = exerciseCard.findViewById(R.id.llSetsContainer);
        View btnAddSet = exerciseCard.findViewById(R.id.btnAddSet);

        // Ersten Satz direkt hinzufügen
        addSetRow(llSetsContainer);

        btnAddSet.setOnClickListener(v -> addSetRow(llSetsContainer));

        llExercisesContainer.addView(exerciseCard);
    }

    // Satzzeile dynamisch in die Übungskarte einfügen
    private void addSetRow(LinearLayout container) {
        View setRow = LayoutInflater.from(this).inflate(R.layout.item_live_set, container, false);
        
        TextView tvSetLabel = setRow.findViewById(R.id.tvSetLabel);
        int setNum = container.getChildCount() + 1;
        tvSetLabel.setText("Satz " + setNum);

        View btnDeleteSet = setRow.findViewById(R.id.btnDeleteSet);
        btnDeleteSet.setOnClickListener(v -> {
            container.removeView(setRow);
            // Satznummern der verbleibenden Sätze aktualisieren
            for (int i = 0; i < container.getChildCount(); i++) {
                View child = container.getChildAt(i);
                TextView label = child.findViewById(R.id.tvSetLabel);
                label.setText("Satz " + (i + 1));
            }
        });

        container.addView(setRow);
    }

    private void showFinishConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Training beenden")
                .setMessage("Möchtest du dein Training jetzt abschließen und speichern?")
                .setPositiveButton("Ja, beenden", (dialog, which) -> finishAndSaveWorkout())
                .setNegativeButton("Nein, weiter trainieren", null)
                .show();
    }

    // Workout auslesen, Fitbit-Daten holen und in der DB speichern
    private void finishAndSaveWorkout() {
        timerHandler.removeCallbacks(timerRunnable);
        long endTime = System.currentTimeMillis();

        // Überprüfen, ob überhaupt Übungen hinzugefügt wurden
        if (llExercisesContainer.getChildCount() == 0) {
            Toast.makeText(this, "Keine Übungen eingetragen. Workout abgebrochen.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Lade-Dialog anzeigen, während wir Fitbit abfragen
        AlertDialog progressDialog = new AlertDialog.Builder(this)
                .setTitle("Synchronisiere Fitbit-Daten")
                .setMessage("Lade Herzfrequenz und Kalorienverbrauch über Health Connect...")
                .setCancelable(false)
                .show();

        Instant startInstant = Instant.ofEpochMilli(startTime);
        Instant endInstant = Instant.ofEpochMilli(endTime);

        healthConnectManager.hasAllPermissions(this, granted -> {
            if (granted) {
                // Fitbit-Daten abrufen
                healthConnectManager.fetchWorkoutMetrics(this, startInstant, endInstant, new HealthConnectManager.WorkoutMetricsListener() {
                    @Override
                    public void onMetricsLoaded(double activeCalories, int avgHeartRate, int maxHeartRate) {
                        progressDialog.dismiss();
                        saveWorkoutToDb(endTime, activeCalories, avgHeartRate, maxHeartRate);
                    }

                    @Override
                    public void onError(@NonNull Exception exception) {
                        progressDialog.dismiss();
                        Toast.makeText(LiveWorkoutActivity.this, "Fehler beim Laden der Fitbit-Daten. Speichere ohne Smartwatch-Daten.", Toast.LENGTH_SHORT).show();
                        saveWorkoutToDb(endTime, 0, 0, 0);
                    }
                });
            } else {
                progressDialog.dismiss();
                Toast.makeText(this, "Keine Berechtigung für Health Connect. Speichere ohne Smartwatch-Daten.", Toast.LENGTH_SHORT).show();
                saveWorkoutToDb(endTime, 0, 0, 0);
            }
        });
    }

    private void saveWorkoutToDb(long endTime, double calories, int avgHR, int maxHR) {
        // 1. Workout Session in Room speichern
        WorkoutSession session = new WorkoutSession(
                "Krafttraining",
                startTime,
                endTime,
                calories,
                avgHR,
                maxHR
        );

        long sessionIdLong = db.workoutSessionDao().insert(session);
        int sessionId = (int) sessionIdLong;

        // 2. Alle Übungen und Sätze aus der UI auslesen und speichern
        for (int i = 0; i < llExercisesContainer.getChildCount(); i++) {
            View exerciseCard = llExercisesContainer.getChildAt(i);
            TextView tvName = exerciseCard.findViewById(R.id.tvExerciseName);
            String exerciseName = tvName.getText().toString();

            LinearLayout llSetsContainer = exerciseCard.findViewById(R.id.llSetsContainer);
            for (int j = 0; j < llSetsContainer.getChildCount(); j++) {
                View setRow = llSetsContainer.getChildAt(j);
                EditText etWeight = setRow.findViewById(R.id.etWeight);
                EditText etReps = setRow.findViewById(R.id.etReps);

                double weight = 0;
                try {
                    String weightStr = etWeight.getText().toString();
                    if (!weightStr.isEmpty()) weight = Double.parseDouble(weightStr);
                } catch (NumberFormatException ignored) {}

                int reps = 0;
                try {
                    String repsStr = etReps.getText().toString();
                    if (!repsStr.isEmpty()) reps = Integer.parseInt(repsStr);
                } catch (NumberFormatException ignored) {}

                WorkoutSet set = new WorkoutSet(
                        sessionId,
                        exerciseName,
                        weight,
                        reps,
                        j + 1
                );
                db.workoutSetDao().insert(set);
            }
        }

        // 3. Zusammenfassungs-Aktivität starten
        Intent intent = new Intent(this, WorkoutSummaryActivity.class);
        intent.putExtra("SESSION_ID", sessionId);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        timerHandler.removeCallbacks(timerRunnable);
    }
}
