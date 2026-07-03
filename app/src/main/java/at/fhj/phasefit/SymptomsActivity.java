package at.fhj.phasefit;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.slider.Slider;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.SymptomEntry;

public class SymptomsActivity extends BaseActivity {

    private int currentPainLevel = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_symptoms);

        ChipGroup cgSymptomsList = findViewById(R.id.cgSymptomsList);
        Button btnSaveSymptoms = findViewById(R.id.btnSaveSymptoms);
        Button btnBack = findViewById(R.id.btnBackSymptoms);
        Slider sliderPain = findViewById(R.id.sliderPainMain);

        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        // Translate views
        MaterialToolbar toolbar = findViewById(R.id.toolbarSymptoms);
        if (toolbar != null) {
            toolbar.setTitle(isEn ? "How are you feeling today?" : "Wie geht es dir heute?");
        }
        TextView tvPainTitle = findViewById(R.id.tvPainTitle);
        if (tvPainTitle != null) {
            tvPainTitle.setText(isEn ? "Pain Level: 1-10" : "Schmerzenlevel: 1-10");
        }
        TextView tvPainSubtitle = findViewById(R.id.tvPainSubtitle);
        if (tvPainSubtitle != null) {
            tvPainSubtitle.setText(isEn ? "(Drag the slider to adjust)" : "(Zieh den Kreis in die Richtung der Zahl)");
        }
        TextView tvSelectSymptomsTitle = findViewById(R.id.tvSelectSymptomsTitle);
        if (tvSelectSymptomsTitle != null) {
            tvSelectSymptomsTitle.setText(isEn ? "Select Symptoms" : "Symptome auswählen");
        }
        btnSaveSymptoms.setText(isEn ? "Save Symptoms" : "Symptome speichern");
        btnBack.setText(isEn ? "Back" : "Zurück");

        // Load existing pain level from Database
        AppDatabase db = AppDatabase.getInstance(this);
        currentPainLevel = db.symptomDao().getLatestPainLevel();
        sliderPain.setValue(currentPainLevel);

        sliderPain.addOnChangeListener((slider, value, fromUser) -> {
            currentPainLevel = (int) value;
            // Save pain level to prefs directly so main screen reads it immediately
            prefs.edit().putInt("current_pain_level", currentPainLevel).apply();
        });

        List<String> symptoms = Arrays.asList(
                "Abgeschlagenheit", "Akne", "Angstgefühle", "Blähungen", "Brustspannen",
                "Durchfall", "Empfindlichkeit", "Fressattacken", "Gereiztheit",
                "Heißhunger", "Kopfschmerzen", "Konzentrationsmangel", "Krämpfe",
                "Lustlosigkeit", "Müdigkeit", "Nervosität", "Rückenschmerzen",
                "Schlafstörungen", "Stimmungsschwankungen", "Traurigkeit", "Übelkeit",
                "Verstopfung", "Wassereinlagerungen", "Schmerzen"
        );

        Collections.sort(symptoms);

        ColorStateList backgroundStates = ContextCompat.getColorStateList(this, R.color.chip_background_selector);
        ColorStateList textStates = ContextCompat.getColorStateList(this, R.color.chip_text_selector);

        for (String symptom : symptoms) {
            Chip chip = new Chip(this);
            chip.setText(Localizer.get(this, symptom));
            chip.setCheckable(true);
            chip.setChipBackgroundColor(backgroundStates);
            chip.setTextColor(textStates);
            chip.setChipStrokeColorResource(R.color.baby_pink);
            chip.setChipStrokeWidth(2f);
            
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked && (symptom.equals("Schmerzen") || symptom.equals("Krämpfe") || symptom.equals("Rückenschmerzen"))) {
                    Toast.makeText(this, isEn ? "Please select your pain level above" : "Bitte gib oben dein Schmerzlevel an", Toast.LENGTH_SHORT).show();
                }
            });
            
            cgSymptomsList.addView(chip);
        }

        btnSaveSymptoms.setOnClickListener(v -> {
            long now = System.currentTimeMillis();
            
            int count = 0;
            for (int i = 0; i < cgSymptomsList.getChildCount(); i++) {
                Chip chip = (Chip) cgSymptomsList.getChildAt(i);
                if (chip.isChecked()) {
                    // Save in database using the original key so DB is consistent, but display is localized
                    String originalKey = symptoms.get(i);
                    db.symptomDao().insert(new SymptomEntry(now, originalKey, currentPainLevel));
                    count++;
                }
            }

            // If no chip is selected but pain level is set, save a generic entry
            if (count == 0 && currentPainLevel > 0) {
                db.symptomDao().insert(new SymptomEntry(now, "Generelles Unwohlsein", currentPainLevel));
                count++;
            }

            if (count > 0) {
                Toast.makeText(this, isEn ? "Symptoms saved successfully!" : "Symptome erfolgreich gespeichert!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, isEn ? "Please select at least one option!" : "Bitte wähle etwas aus!", Toast.LENGTH_SHORT).show();
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }
}