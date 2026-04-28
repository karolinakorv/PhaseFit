package at.fhj.phasefit;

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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_period_log);

        Button btnSelectDateRange = findViewById(R.id.btnSelectDateRange);
        tvSelectedRange = findViewById(R.id.tvSelectedRange);
        Button btnSavePeriod = findViewById(R.id.btnSavePeriod);

        MaterialDatePicker<Pair<Long, Long>> dateRangePicker =
                MaterialDatePicker.Builder.dateRangePicker()
                        .setTitleText("Wähle den Zeitraum")
                        .setTheme(com.google.android.material.R.style.ThemeOverlay_Material3_MaterialCalendar)
                        .build();

        btnSelectDateRange.setOnClickListener(v -> dateRangePicker.show(getSupportFragmentManager(), "DATE_RANGE_PICKER"));

        dateRangePicker.addOnPositiveButtonClickListener(selection -> {
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
            String startDate = sdf.format(new Date(selection.first));
            String endDate = sdf.format(new Date(selection.second));
            tvSelectedRange.setText(startDate + " - " + endDate);
        });

        btnSavePeriod.setOnClickListener(v -> {
            Toast.makeText(this, "Periode gespeichert! ✨", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}