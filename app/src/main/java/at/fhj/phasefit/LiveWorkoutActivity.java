package at.fhj.phasefit;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import java.time.Instant;
import java.util.Locale;

import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.WorkoutSession;
import at.fhj.phasefit.database.WorkoutSet;

public class LiveWorkoutActivity extends BaseActivity implements SensorEventListener {

    private TextView tvTimer;
    private LinearLayout llExercisesContainer;
    private long startTime;
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private AppDatabase db;
    private HealthConnectManager healthConnectManager;

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor gyroscope;
    private EditText activeRepsEditText;
    private int repCount = 0;
    private boolean isMoving = false;
    private long lastRepTime = 0;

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

        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        tvTimer = findViewById(R.id.tvTimer);
        llExercisesContainer = findViewById(R.id.llExercisesContainer);

        // Translate Layout views
        TextView tvLiveWorkoutTitle = findViewById(R.id.tvLiveWorkoutTitle);
        if (tvLiveWorkoutTitle != null) {
            tvLiveWorkoutTitle.setText(isEn ? "Workout in progress..." : "Training läuft...");
        }
        com.google.android.material.button.MaterialButton btnAddExercise = findViewById(R.id.btnAddExercise);
        if (btnAddExercise != null) {
            btnAddExercise.setText(isEn ? "+ Add Exercise" : "+ Übung hinzufügen");
        }
        com.google.android.material.button.MaterialButton btnFinishWorkout = findViewById(R.id.btnFinishWorkout);
        if (btnFinishWorkout != null) {
            btnFinishWorkout.setText(isEn ? "Finish Workout" : "Training beenden");
        }

        startTime = System.currentTimeMillis();
        timerHandler.postDelayed(timerRunnable, 0);

        String initialExercise = getIntent().getStringExtra("INITIAL_EXERCISE");
        if (initialExercise != null && !initialExercise.isEmpty()) {
            addExerciseToUI(initialExercise);
        }

        findViewById(R.id.btnAddExercise).setOnClickListener(v -> showAddExerciseDialog());
        findViewById(R.id.btnFinishWorkout).setOnClickListener(v -> showFinishConfirmationDialog());

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null) {
            if (accelerometer != null) {
                sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
            }
            if (gyroscope != null) {
                sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_UI);
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            double magnitude = Math.sqrt(x * x + y * y + z * z);

            // Basic rep counting logic: peak detection
            if (magnitude > 13.5) { 
                isMoving = true;
            } else if (magnitude < 10.5 && isMoving) {
                long now = System.currentTimeMillis();
                if (now - lastRepTime > 1000) { // 1 second debounce
                    repCount++;
                    lastRepTime = now;
                    if (activeRepsEditText != null) {
                        activeRepsEditText.setText(String.valueOf(repCount));
                        vibrateOnRep();
                    }
                }
                isMoving = false;
            }
        }
        // Gyroscope is registered but accelerometer is primary for simple counting
    }

    private void vibrateOnRep() {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("vibration_enabled", true)) {
            return;
        }
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE));
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    private void showAddExerciseDialog() {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        String[] popularExercises = isEn ? new String[]{
                "Squats", "Bench Press", "Deadlift",
                "Overhead Press", "Pull-Ups", "Push-Ups",
                "Bicep Curls", "Tricep Dips", "Lunges", "Plank"
        } : new String[]{
                "Kniebeugen (Squats)", "Bankdrücken (Bench Press)", "Kreuzheben (Deadlift)",
                "Schulterdrücken (Overhead Press)", "Klimmzüge (Pull-Ups)", "Liegestütze (Push-Ups)",
                "Bizepscurls (Bicep Curls)", "Trizeps-Dips", "Ausfallschritte (Lunges)", "Plank (Unterarmstütz)"
        };

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isEn ? "Select Exercise" : "Übung auswählen");
        builder.setItems(popularExercises, (dialog, which) -> {
            addExerciseToUI(popularExercises[which]);
        });
        builder.setNeutralButton(isEn ? "Custom Exercise" : "Eigene Übung", (dialog, which) -> {
            showCustomExerciseDialog();
        });
        builder.setNegativeButton(isEn ? "Cancel" : "Abbrechen", null);
        builder.show();
    }

    private void showCustomExerciseDialog() {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isEn ? "Enter Custom Exercise" : "Eigene Übung eingeben");

        final EditText input = new EditText(this);
        input.setHint(isEn ? "e.g. Leg Press" : "z.B. Beinpresse");
        builder.setView(input);

        builder.setPositiveButton(isEn ? "Add" : "Hinzufügen", (dialog, which) -> {
            String name = input.getText().toString().trim();
            if (!name.isEmpty()) {
                addExerciseToUI(name);
            } else {
                Toast.makeText(this, isEn ? "Name cannot be empty" : "Name darf nicht leer sein", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton(isEn ? "Cancel" : "Abbrechen", null);
        builder.show();
    }

    private void addExerciseToUI(String name) {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        View exerciseCard = LayoutInflater.from(this).inflate(R.layout.item_live_exercise, llExercisesContainer, false);

        TextView tvName = exerciseCard.findViewById(R.id.tvExerciseName);
        tvName.setText(name);

        LinearLayout llSetsContainer = exerciseCard.findViewById(R.id.llSetsContainer);
        com.google.android.material.button.MaterialButton btnAddSet = exerciseCard.findViewById(R.id.btnAddSet);
        if (btnAddSet != null) {
            btnAddSet.setText(isEn ? "+ Add Set" : "+ Satz hinzufügen");
        }

        addSetRow(llSetsContainer);

        btnAddSet.setOnClickListener(v -> addSetRow(llSetsContainer));

        llExercisesContainer.addView(exerciseCard);
    }

    private void addSetRow(LinearLayout container) {
        View setRow = LayoutInflater.from(this).inflate(R.layout.item_live_set, container, false);
        
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        TextView tvSetLabel = setRow.findViewById(R.id.tvSetLabel);
        int setNum = container.getChildCount() + 1;
        tvSetLabel.setText((isEn ? "Set " : "Satz ") + setNum);

        EditText etWeight = setRow.findViewById(R.id.etWeight);
        if (etWeight != null) {
            etWeight.setHint(isEn ? "Weight" : "Gewicht");
        }

        EditText etReps = setRow.findViewById(R.id.etReps);
        if (etReps != null) {
            etReps.setHint(isEn ? "Reps" : "Wdh");
            // Disable manual input as requested
            etReps.setFocusable(false);
            etReps.setClickable(false);
            etReps.setCursorVisible(false);
            
            // Set this as the active field to receive sensor updates
            activeRepsEditText = etReps;
            repCount = 0;
            etReps.setText("0");
        }

        TextView tvRepsLabel = setRow.findViewById(R.id.tvRepsLabel);
        if (tvRepsLabel != null) {
            tvRepsLabel.setText(isEn ? "Reps" : "Wdh");
        }

        View btnDeleteSet = setRow.findViewById(R.id.btnDeleteSet);
        btnDeleteSet.setOnClickListener(v -> {
            container.removeView(setRow);
            for (int i = 0; i < container.getChildCount(); i++) {
                View child = container.getChildAt(i);
                TextView label = child.findViewById(R.id.tvSetLabel);
                label.setText((isEn ? "Set " : "Satz ") + (i + 1));
            }
        });

        container.addView(setRow);
    }

    private void showFinishConfirmationDialog() {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        new AlertDialog.Builder(this)
                .setTitle(isEn ? "Finish Workout" : "Training beenden")
                .setMessage(isEn ? "Do you want to complete and save your workout now?" : "Möchtest du dein Training jetzt abschließen und speichern?")
                .setPositiveButton(isEn ? "Yes, finish" : "Ja, beenden", (dialog, which) -> finishAndSaveWorkout())
                .setNegativeButton(isEn ? "No, keep training" : "Nein, weiter trainieren", null)
                .show();
    }

    private void finishAndSaveWorkout() {
        timerHandler.removeCallbacks(timerRunnable);
        long endTime = System.currentTimeMillis();

        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        if (llExercisesContainer.getChildCount() == 0) {
            Toast.makeText(this, isEn ? "No exercises entered. Workout cancelled." : "Keine Übungen eingetragen. Workout abgebrochen.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        AlertDialog progressDialog = new AlertDialog.Builder(this)
                .setTitle(isEn ? "Syncing Fitbit Data" : "Synchronisiere Fitbit-Daten")
                .setMessage(isEn ? "Loading heart rate and active calories via Health Connect..." : "Lade Herzfrequenz und Kalorienverbrauch über Health Connect...")
                .setCancelable(false)
                .show();

        Instant startInstant = Instant.ofEpochMilli(startTime);
        Instant endInstant = Instant.ofEpochMilli(endTime);

        healthConnectManager.hasAllPermissions(this, granted -> {
            if (granted) {
                healthConnectManager.fetchWorkoutMetrics(this, startInstant, endInstant, new HealthConnectManager.WorkoutMetricsListener() {
                    @Override
                    public void onMetricsLoaded(double activeCalories, int avgHeartRate, int maxHeartRate) {
                        progressDialog.dismiss();
                        saveWorkoutToDb(endTime, activeCalories, avgHeartRate, maxHeartRate);
                    }

                    @Override
                    public void onError(@NonNull Exception exception) {
                        progressDialog.dismiss();
                        saveWorkoutToDb(endTime, 0, 0, 0);
                    }
                });
            } else {
                progressDialog.dismiss();
                saveWorkoutToDb(endTime, 0, 0, 0);
            }
        });
    }

    private void saveWorkoutToDb(long endTime, double calories, int avgHR, int maxHR) {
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
