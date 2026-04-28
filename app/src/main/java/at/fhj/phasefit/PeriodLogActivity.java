package at.fhj.phasefit;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.datepicker.MaterialDatePicker;
import androidx.core.util.Pair;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PeriodLogActivity extends AppCompatActivity {

    private TextView tvSelectedRange;
    private long selectedStartDate = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_period_log);

        Button btnSelectDateRange = findViewById(R.id.btnSelectDateRange);
        tvSelectedRange = findViewById(R.id.tvSelectedRange);
        Button btnSavePeriod = findViewById(R.id.btnSavePeriod);
        Button btnBack = findViewById(R.id.btnBackPeriod);

        MaterialDatePicker<Pair<Long, Long>> dateRangePicker =
                MaterialDatePicker.Builder.dateRangePicker()
                        .setTitleText("Wähle den Zeitraum")
                        .setTheme(com.google.android.material.R.style.ThemeOverlay_Material3_MaterialCalendar)
                        .build();

        btnSelectDateRange.setOnClickListener(v -> dateRangePicker.show(getSupportFragmentManager(), "DATE_RANGE_PICKER"));

        dateRangePicker.addOnPositiveButtonClickListener(selection -> {
            selectedStartDate = selection.first;
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
            String startDate = sdf.format(new Date(selection.first));
            String endDate = sdf.format(new Date(selection.second));
            tvSelectedRange.setText(startDate + " - " + endDate);
        });

        btnSavePeriod.setOnClickListener(v -> {
            if (selectedStartDate != -1) {
                // Speichere den Startzeitpunkt in den SharedPreferences
                SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
                prefs.edit().putLong("last_period_start", selectedStartDate).apply();
                
                Toast.makeText(this, "Periode gespeichert! ✨", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Bitte wähle zuerst einen Zeitraum aus!", Toast.LENGTH_SHORT).show();
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }
}