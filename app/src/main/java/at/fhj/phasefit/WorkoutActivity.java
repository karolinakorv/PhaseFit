package at.fhj.phasefit;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.appbar.MaterialToolbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.MoodEntry;
import at.fhj.phasefit.database.PeriodEntry;
import at.fhj.phasefit.database.WorkoutSession;

public class WorkoutActivity extends BaseActivity {

    private String currentPhase = "Unbekannt";
    private String selectedDevice = ""; // handy, watch
    private String selectedLocation = ""; // inside, outside, gym

    private TextView tvPhaseInfo;
    private TextView tvPhaseWorkoutRecommendation;
    
    private TextView tvLocationHeader;
    private LinearLayout llLocationToggle;
    private TextView tvRecommendationHeader;
    private LinearLayout llWorkoutList;

    private TextView tvNoWorkoutsHint;
    private LinearLayout llWorkoutHistoryContainer;

    private com.google.android.material.button.MaterialButton btnHandy;
    private com.google.android.material.button.MaterialButton btnWatch;
    private com.google.android.material.button.MaterialButton btnInside;
    private com.google.android.material.button.MaterialButton btnOutside;
    private com.google.android.material.button.MaterialButton btnGym;

    private int painLevel = 0;
    private String lastMood = "";
    private AppDatabase db;
    private HealthConnectManager healthConnectManager;

    private static class CombinedWorkout {
        boolean isExternal;
        int localSessionId;
        String name;
        long startTime;
        long endTime;
        double calories;
        int avgHeartRate;
        int maxHeartRate;

        CombinedWorkout(WorkoutSession session) {
            this.isExternal = false;
            this.localSessionId = session.id;
            this.name = session.name;
            this.startTime = session.startTime;
            this.endTime = session.endTime;
            this.calories = session.caloriesBurned;
            this.avgHeartRate = session.avgHeartRate;
            this.maxHeartRate = session.maxHeartRate;
        }

        CombinedWorkout(HealthConnectManager.ExternalWorkout ext) {
            this.isExternal = true;
            this.name = ext.name;
            this.startTime = ext.startTimeMillis;
            this.endTime = ext.endTimeMillis;
            this.calories = ext.calories;
            this.avgHeartRate = ext.avgHeartRate;
            this.maxHeartRate = ext.maxHeartRate;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        db = AppDatabase.getInstance(this);
        healthConnectManager = new HealthConnectManager();

        initViews();

        MaterialToolbar toolbar = findViewById(R.id.toolbarWorkout);
        if (toolbar != null) {
            toolbar.setTitle(Localizer.get(this, "Dein Training"));
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        findViewById(R.id.btnStartLiveWorkout).setOnClickListener(v -> {
            startActivity(new Intent(this, LiveWorkoutActivity.class));
        });

        findViewById(R.id.btnBackWorkout).setOnClickListener(v -> finish());

        btnHandy.setOnClickListener(v -> {
            selectedDevice = "handy";
            selectedLocation = "";
            updateDeviceButtons();
            updateLocationButtons();
            showLocationToggles();
        });
        btnWatch.setOnClickListener(v -> {
            selectedDevice = "watch";
            selectedLocation = "";
            updateDeviceButtons();
            updateLocationButtons();
            showLocationToggles();
        });
        btnInside.setOnClickListener(v -> {
            selectedLocation = "inside";
            updateLocationButtons();
            updateWorkoutList();
        });
        btnOutside.setOnClickListener(v -> {
            selectedLocation = "outside";
            updateLocationButtons();
            updateWorkoutList();
        });
        btnGym.setOnClickListener(v -> {
            selectedLocation = "gym";
            updateLocationButtons();
            updateWorkoutList();
        });
    }

    private void initViews() {
        tvPhaseInfo = findViewById(R.id.tvPhaseInfo);
        tvPhaseWorkoutRecommendation = findViewById(R.id.tvPhaseWorkoutRecommendation);
        
        tvLocationHeader = findViewById(R.id.tvLocationHeader);
        llLocationToggle = findViewById(R.id.llLocationToggle);
        tvRecommendationHeader = findViewById(R.id.tvRecommendationHeader);
        llWorkoutList = findViewById(R.id.llWorkoutList);

        tvNoWorkoutsHint = findViewById(R.id.tvNoWorkoutsHint);
        llWorkoutHistoryContainer = findViewById(R.id.llWorkoutHistoryContainer);

        btnHandy = findViewById(R.id.btnHandy);
        btnWatch = findViewById(R.id.btnWatch);
        btnInside = findViewById(R.id.btnInside);
        btnOutside = findViewById(R.id.btnOutside);
        btnGym = findViewById(R.id.btnGym);

        com.google.android.material.button.MaterialButton btnStart = findViewById(R.id.btnStartLiveWorkout);
        if (btnStart != null) btnStart.setText(Localizer.get(this, "Freies Training starten"));

        TextView tvTrackHeader = findViewById(R.id.tvTrackHeader);
        if (tvTrackHeader != null) tvTrackHeader.setText(Localizer.get(this, "Wie möchtest du messen?"));

        btnHandy.setText(Localizer.get(this, "Handy"));
        btnWatch.setText(Localizer.get(this, "Uhr"));
        
        tvLocationHeader.setText(Localizer.get(this, "Wo bist du?"));
        btnInside.setText(Localizer.get(this, "Inside"));
        btnOutside.setText(Localizer.get(this, "Outside"));
        btnGym.setText(Localizer.get(this, "Gym"));

        tvRecommendationHeader.setText(Localizer.get(this, "Empfehlungen für dich:"));

        TextView tvHistoryHeader = findViewById(R.id.tvHistoryHeader);
        if (tvHistoryHeader != null) tvHistoryHeader.setText(Localizer.get(this, "Dein Trainingsverlauf"));

        tvNoWorkoutsHint.setText(Localizer.get(this, "Noch keine Trainings absolviert."));

        com.google.android.material.button.MaterialButton btnBack = findViewById(R.id.btnBackWorkout);
        if (btnBack != null) btnBack.setText(Localizer.get(this, "Zurück"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        calculateCurrentPhase();
        loadMoodAndPain();
        updatePhaseRecommendation();
        loadWorkoutHistory();
        
        selectedDevice = "";
        selectedLocation = "";
        updateDeviceButtons();
        updateLocationButtons();
        tvLocationHeader.setVisibility(View.GONE);
        llLocationToggle.setVisibility(View.GONE);
        tvRecommendationHeader.setVisibility(View.GONE);
        llWorkoutList.removeAllViews();
    }

    private void updateDeviceButtons() {
        int activeBg = androidx.core.content.ContextCompat.getColor(this, R.color.pastel_lavender);
        int inactiveBg = androidx.core.content.ContextCompat.getColor(this, R.color.white);
        int activeText = androidx.core.content.ContextCompat.getColor(this, R.color.white);
        int inactiveText = androidx.core.content.ContextCompat.getColor(this, R.color.pastel_lavender);

        if (selectedDevice.equals("handy")) {
            btnHandy.setBackgroundTintList(android.content.res.ColorStateList.valueOf(activeBg));
            btnHandy.setTextColor(activeText);
            btnWatch.setBackgroundTintList(android.content.res.ColorStateList.valueOf(inactiveBg));
            btnWatch.setTextColor(inactiveText);
        } else if (selectedDevice.equals("watch")) {
            btnWatch.setBackgroundTintList(android.content.res.ColorStateList.valueOf(activeBg));
            btnWatch.setTextColor(activeText);
            btnHandy.setBackgroundTintList(android.content.res.ColorStateList.valueOf(inactiveBg));
            btnHandy.setTextColor(inactiveText);
        } else {
            btnHandy.setBackgroundTintList(android.content.res.ColorStateList.valueOf(inactiveBg));
            btnHandy.setTextColor(inactiveText);
            btnWatch.setBackgroundTintList(android.content.res.ColorStateList.valueOf(inactiveBg));
            btnWatch.setTextColor(inactiveText);
        }
    }

    private void updateLocationButtons() {
        int activeBg = androidx.core.content.ContextCompat.getColor(this, R.color.pastel_lavender);
        int inactiveBg = androidx.core.content.ContextCompat.getColor(this, R.color.white);
        int activeText = androidx.core.content.ContextCompat.getColor(this, R.color.white);
        int inactiveText = androidx.core.content.ContextCompat.getColor(this, R.color.pastel_lavender);

        btnInside.setBackgroundTintList(android.content.res.ColorStateList.valueOf(selectedLocation.equals("inside") ? activeBg : inactiveBg));
        btnInside.setTextColor(selectedLocation.equals("inside") ? activeText : inactiveText);

        btnOutside.setBackgroundTintList(android.content.res.ColorStateList.valueOf(selectedLocation.equals("outside") ? activeBg : inactiveBg));
        btnOutside.setTextColor(selectedLocation.equals("outside") ? activeText : inactiveText);

        btnGym.setBackgroundTintList(android.content.res.ColorStateList.valueOf(selectedLocation.equals("gym") ? activeBg : inactiveBg));
        btnGym.setTextColor(selectedLocation.equals("gym") ? activeText : inactiveText);
    }

    private void loadMoodAndPain() {
        painLevel = db.symptomDao().getLatestPainLevel();
        List<MoodEntry> moods = db.moodDao().getAllEntries();
        if (!moods.isEmpty()) {
            lastMood = moods.get(0).moodName;
        }
    }

    private void calculateCurrentPhase() {
        PeriodEntry lastEntry = db.periodDao().getLastEntry();

        if (lastEntry == null) {
            currentPhase = "Unbekannt";
            tvPhaseInfo.setText(Localizer.get(this, "Zyklusphase: ") + Localizer.get(this, "Unbekannt"));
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

        tvPhaseInfo.setText(Localizer.get(this, "Zyklusphase: ") + Localizer.get(this, currentPhase));
    }

    private void updatePhaseRecommendation() {
        if (currentPhase.equals("Unbekannt")) {
            tvPhaseWorkoutRecommendation.setText(Localizer.get(this, "Bitte trage deine Periode im Kalender ein, um personalisierte Trainingsempfehlungen zu erhalten."));
            return;
        }

        StringBuilder recommendation = new StringBuilder();

        if (painLevel > 5) {
            recommendation.append(Localizer.get(this, "Achtung: Aufgrund deiner Schmerzen ("))
                    .append(painLevel)
                    .append(Localizer.get(this, "/10) solltest du heute lieber pausieren oder nur ganz sanfte Dehnübungen machen.\n\n"));
        } else if (lastMood.equalsIgnoreCase("Müde") || lastMood.equalsIgnoreCase("Tired")) {
            recommendation.append(Localizer.get(this, "Hinweis: Du fühlst dich müde. Reduziere die Intensität und mach heute lieber ein leichtes Regenerationstraining.\n\n"));
        }

        switch (currentPhase) {
            case "Menstruation":
                recommendation.append(Localizer.get(this, "In deiner Menstruationsphase ist deine Energie am niedrigsten. Wir empfehlen sanftes Yoga, Stretching oder entspannte Spaziergänge. Vermeide heute schweres Krafttraining."));
                break;
            case "Follikelphase":
                recommendation.append(Localizer.get(this, "Deine Energie steigt spürbar an! Ein optimaler Zeitpunkt, um Kraft und Ausdauer aufzubauen. Perfekt für Kniebeugen, Ausdauersport oder intensiveres Krafttraining."));
                break;
            case "Ovulation":
                recommendation.append(Localizer.get(this, "Höchstleistung! Dein Östrogenspiegel ist am höchsten. Du hast maximale Kraft und Ausdauer. Der perfekte Tag für schwere Krafteinheiten (z. B. Kreuzheben) oder High-Intensity-Intervalle."));
                break;
            case "Lutealphase":
                recommendation.append(Localizer.get(this, "Deine Energie nimmt langsam ab. Empfehlenswert sind jetzt moderates Ausdauertraining (z. B. Rudergerät, Crosstrainer) und stabilisierende Kraftübungen (Planks, Core-Training)."));
                break;
        }

        tvPhaseWorkoutRecommendation.setText(recommendation.toString());
    }

    private void showLocationToggles() {
        tvLocationHeader.setVisibility(View.VISIBLE);
        llLocationToggle.setVisibility(View.VISIBLE);
        llWorkoutList.removeAllViews();
        tvRecommendationHeader.setVisibility(View.GONE);
    }

    private void updateWorkoutList() {
        llWorkoutList.removeAllViews();
        tvRecommendationHeader.setVisibility(View.VISIBLE);
        
        LayoutInflater inflater = LayoutInflater.from(this);

        if (painLevel > 5 || lastMood.equalsIgnoreCase("Müde") || lastMood.equalsIgnoreCase("Tired")) {
            View hintView = inflater.inflate(R.layout.item_workout_card, llWorkoutList, false);
            TextView nameTv = hintView.findViewById(R.id.tvWorkoutName);
            TextView detailTv = hintView.findViewById(R.id.tvWorkoutDetail);
            ImageView iconIv = hintView.findViewById(R.id.ivWorkoutIcon);

            hintView.setBackgroundTintList(android.content.res.ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(this, R.color.baby_pink)));
            nameTv.setText(Localizer.get(this, "Wichtiger Hinweis"));
            nameTv.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.white));
            detailTv.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.white));
            iconIv.setColorFilter(androidx.core.content.ContextCompat.getColor(this, R.color.white));
            
            if (painLevel > 5) {
                detailTv.setText(Localizer.get(this, "Aufgrund deiner Schmerzen (") + painLevel + Localizer.get(this, "/10) solltest du heute lieber pausieren oder nur ganz sanfte Bewegungen machen."));
            } else {
                detailTv.setText(Localizer.get(this, "Du fühlst dich müde. Hör auf deinen Körper und mach heute eher ein Regenerations-Training."));
            }
            llWorkoutList.addView(hintView);
        }

        String[] workouts = new String[]{};
        
        if (currentPhase.equals("Menstruation")) {
            if (selectedDevice.equals("watch")) {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Yoga-Flows", "Stretching-Routinen", "Leichter Unterarmstütz (Plank)", "Bear Crawl"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Leichtes Schwimmen", "Gemütliches Spazierengehen"};
                else workouts = new String[]{"Leichtes Radfahren", "Mobilitätsübungen"};
            } else {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Beckenheben", "Wandsitzen", "Leichte Crunches"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Flottes Gehen / Walking"};
                else workouts = new String[]{"Gehen auf Laufband (Steigung)", "Step-Ups (niedrige Box)"};
            }
        } else if (currentPhase.equals("Follikelphase")) {
            if (selectedDevice.equals("watch")) {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Liegestütze", "Dips", "Bergsteiger"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Seilspringen", "Inline-Skaten"};
                else workouts = new String[]{"Latzug", "Vorgebeugtes Rudern", "Bizepscurls", "Trizepsdrücken"};
            } else {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Kniebeugen", "Hampelmann", "Klappmesser"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Ausdauerlauf / Joggen", "Radfahren"};
                else workouts = new String[]{"Tiefe Ausfallschritte", "Wadenheben", "Box-Step-Ups"};
            }
        } else if (currentPhase.equals("Ovulation")) {
            if (selectedDevice.equals("watch")) {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Burpees", "Diamond Push-Ups", "Klimmzüge"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Sprints", "Intervallläufe", "Schnelles Schwimmen"};
                else workouts = new String[]{"Schweres Kreuzheben", "Schweres Bankdrücken", "Schulterdrücken", "Kettlebell-Schwung"};
            } else {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Russischer Twist (schnell)", "Schattenboxen", "Fahrrad-Crunches"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Trailrunning", "Treppensprints"};
                else workouts = new String[]{"Explosive Jump-Squats", "Bulgarische Kniebeugen"};
            }
        } else { // Lutealphase
            if (selectedDevice.equals("watch")) {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Seitstütz", "Rückenstrecker", "Superman"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Moderates Joggen", "Wandern"};
                else workouts = new String[]{"Rudergerät", "Crosstrainer", "Einarmiges Rudern", "Face Pulls"};
            } else {
                if (selectedLocation.equals("inside")) workouts = new String[]{"Seitliche Ausfallschritte", "Sit-Ups", "Kniehebelauf"};
                else if (selectedLocation.equals("outside")) workouts = new String[]{"Zügiges Walken", "Moderates Radfahren"};
                else workouts = new String[]{"Stairmaster", "Sumo-Kniebeugen"};
            }
        }

        for (String workout : workouts) {
            View card = inflater.inflate(R.layout.item_workout_card, llWorkoutList, false);
            TextView nameTv = card.findViewById(R.id.tvWorkoutName);
            TextView detailTv = card.findViewById(R.id.tvWorkoutDetail);
            ImageView iconIv = card.findViewById(R.id.ivWorkoutIcon);

            nameTv.setText(Localizer.get(this, workout));
            detailTv.setText(Localizer.get(this, "Tippe zum Starten"));
            setWorkoutIcon(iconIv, workout);

            card.setOnClickListener(v -> {
                Intent intent = new Intent(WorkoutActivity.this, LiveWorkoutActivity.class);
                intent.putExtra("INITIAL_EXERCISE", workout);
                startActivity(intent);
            });

            llWorkoutList.addView(card);
        }
    }

    private void setWorkoutIcon(ImageView iv, String name) {
        String lower = name.toLowerCase();
        if (lower.contains("yoga") || lower.contains("stretch")) iv.setImageResource(android.R.drawable.ic_menu_compass);
        else if (lower.contains("geh") || lower.contains("walk") || lower.contains("jog") || lower.contains("lauf")) iv.setImageResource(android.R.drawable.ic_menu_mylocation);
        else if (lower.contains("kraft") || lower.contains("hantel") || lower.contains("push")) iv.setImageResource(android.R.drawable.ic_menu_manage);
        else iv.setImageResource(android.R.drawable.ic_menu_directions);
    }

    private void loadWorkoutHistory() {
        llWorkoutHistoryContainer.removeAllViews();
        List<WorkoutSession> localSessions = db.workoutSessionDao().getAllSessions();
        List<CombinedWorkout> combinedList = new ArrayList<>();
        for (WorkoutSession local : localSessions) {
            combinedList.add(new CombinedWorkout(local));
        }

        healthConnectManager.hasAllPermissions(this, granted -> {
            if (granted) {
                healthConnectManager.fetchExternalWorkouts(this, 30, new HealthConnectManager.ExternalWorkoutsListener() {
                    @Override
                    public void onWorkoutsLoaded(List<HealthConnectManager.ExternalWorkout> workouts) {
                        for (HealthConnectManager.ExternalWorkout ext : workouts) {
                            combinedList.add(new CombinedWorkout(ext));
                        }
                        combinedList.sort((w1, w2) -> Long.compare(w2.startTime, w1.startTime));
                        renderCombinedHistory(combinedList);
                    }

                    @Override
                    public void onError(Exception exception) {
                        combinedList.sort((w1, w2) -> Long.compare(w2.startTime, w1.startTime));
                        renderCombinedHistory(combinedList);
                    }
                });
            } else {
                combinedList.sort((w1, w2) -> Long.compare(w2.startTime, w1.startTime));
                renderCombinedHistory(combinedList);
            }
        });
    }

    private void renderCombinedHistory(List<CombinedWorkout> workouts) {
        if (workouts.isEmpty()) {
            tvNoWorkoutsHint.setVisibility(View.VISIBLE);
            return;
        }

        tvNoWorkoutsHint.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);
        
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        String lang = prefs.getString("app_language", "de");
        Locale locale = lang.toLowerCase().startsWith("en") ? Locale.ENGLISH : Locale.GERMAN;
        SimpleDateFormat sdf = new SimpleDateFormat("dd. MMM yyyy, HH:mm", locale);

        for (CombinedWorkout workout : workouts) {
            View itemView = inflater.inflate(R.layout.item_workout_history, llWorkoutHistoryContainer, false);

            TextView tvTitle = itemView.findViewById(R.id.tvHistoryTitle);
            TextView tvDate = itemView.findViewById(R.id.tvHistoryDate);
            TextView tvSource = itemView.findViewById(R.id.tvHistorySource);
            TextView tvMetrics = itemView.findViewById(R.id.tvHistoryMetrics);
            View btnDelete = itemView.findViewById(R.id.btnDeleteHistory);
            View indicator = itemView.findViewById(R.id.indicatorBar);

            tvTitle.setText(Localizer.get(this, workout.name));
            tvDate.setText(sdf.format(new Date(workout.startTime)));

            long durationMinutes = (workout.endTime - workout.startTime) / 60000;
            String metricsText = String.format(locale, Localizer.get(this, "Dauer: %d Min. | %.1f kcal | %s"),
                    durationMinutes,
                    workout.calories,
                    workout.avgHeartRate > 0 ? workout.avgHeartRate + " bpm" : "- bpm"
            );
            tvMetrics.setText(metricsText);

            if (workout.isExternal) {
                tvSource.setText(Localizer.get(this, " • Quelle: Smartwatch"));
                tvSource.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.pastel_lavender));
                indicator.setBackgroundColor(androidx.core.content.ContextCompat.getColor(this, R.color.baby_purple));
                btnDelete.setVisibility(View.GONE);
                itemView.setOnClickListener(v -> {
                    Toast.makeText(WorkoutActivity.this, Localizer.get(this, "Dieses Training wurde von deiner Uhr aufgezeichnet. Details findest du in deiner Fitbit-App."), Toast.LENGTH_LONG).show();
                });
            } else {
                tvSource.setText(Localizer.get(this, " • Quelle: PhaseFit"));
                tvSource.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.soft_pink));
                indicator.setBackgroundColor(androidx.core.content.ContextCompat.getColor(this, R.color.pastel_lavender));
                btnDelete.setVisibility(View.VISIBLE);

                itemView.setOnClickListener(v -> {
                    Intent intent = new Intent(WorkoutActivity.this, WorkoutSummaryActivity.class);
                    intent.putExtra("SESSION_ID", workout.localSessionId);
                    startActivity(intent);
                });

                btnDelete.setOnClickListener(v -> {
                    new AlertDialog.Builder(WorkoutActivity.this)
                            .setTitle(Localizer.get(this, "Training löschen"))
                            .setMessage(Localizer.get(this, "Möchtest du dieses Training wirklich dauerhaft aus deinem Verlauf löschen?"))
                            .setPositiveButton(Localizer.get(this, "Ja, löschen"), (dialog, which) -> {
                                WorkoutSession session = new WorkoutSession("", 0, 0, 0, 0, 0);
                                session.id = workout.localSessionId;
                                db.workoutSessionDao().delete(session);
                                db.workoutSetDao().deleteSetsForSession(workout.localSessionId);
                                loadWorkoutHistory();
                                Toast.makeText(WorkoutActivity.this, Localizer.get(this, "Training gelöscht"), Toast.LENGTH_SHORT).show();
                            })
                            .setNegativeButton(Localizer.get(this, "Abbrechen"), null)
                            .show();
                });
            }
            llWorkoutHistoryContainer.addView(itemView);
        }
    }
}
