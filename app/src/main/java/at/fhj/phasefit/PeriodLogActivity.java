package at.fhj.phasefit;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.datepicker.MaterialDatePicker;
import androidx.core.util.Pair;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import at.fhj.phasefit.database.AppDatabase;
import at.fhj.phasefit.database.PeriodEntry;

public class PeriodLogActivity extends BaseActivity {

    private TextView tvMonthName;
    private GridView gvCalendar;
    private PeriodHistoryAdapter historyAdapter;
    private Calendar currentDisplayedMonth;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_period_log);

        db = AppDatabase.getInstance(this);
        currentDisplayedMonth = Calendar.getInstance();

        tvMonthName = findViewById(R.id.tvMonthName);
        gvCalendar = findViewById(R.id.gvCalendar);
        ImageButton btnPrevMonth = findViewById(R.id.btnPrevMonth);
        ImageButton btnNextMonth = findViewById(R.id.btnNextMonth);
        com.google.android.material.button.MaterialButton btnAddNew = findViewById(R.id.btnSavePeriod);
        com.google.android.material.button.MaterialButton btnBack = findViewById(R.id.btnBackPeriod);
        RecyclerView rvHistory = findViewById(R.id.rvPeriodHistory);

        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        MaterialToolbar toolbar = findViewById(R.id.toolbarPeriod);
        if (toolbar != null) {
            toolbar.setTitle(isEn ? "Log Period" : "Periode eintragen");
        }

        TextView tvHistoryHeader = findViewById(R.id.tvHistoryHeader);
        if (tvHistoryHeader != null) {
            tvHistoryHeader.setText(isEn ? "Your History" : "Deine Historie");
        }

        btnAddNew.setText(isEn ? "Log New Period" : "Neue Periode eintragen");
        btnBack.setText(isEn ? "Back" : "Zurück");

        // Setup History RecyclerView
        historyAdapter = new PeriodHistoryAdapter();
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        rvHistory.setAdapter(historyAdapter);

        // Set Double Click Listener for Edit/Delete
        historyAdapter.setOnItemDoubleClickListener(this::showEditDeleteDialog);

        // Navigation
        btnPrevMonth.setOnClickListener(v -> {
            currentDisplayedMonth.add(Calendar.MONTH, -1);
            updateCalendarUI();
        });

        btnNextMonth.setOnClickListener(v -> {
            currentDisplayedMonth.add(Calendar.MONTH, 1);
            updateCalendarUI();
        });

        // Add new period using Date Picker
        btnAddNew.setOnClickListener(v -> showDatePicker(null));

        btnBack.setOnClickListener(v -> finish());

        refreshAll();
    }

    private void showDatePicker(PeriodEntry existingEntry) {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        MaterialDatePicker.Builder<Pair<Long, Long>> builder = MaterialDatePicker.Builder.dateRangePicker()
                .setTitleText(existingEntry == null 
                        ? (isEn ? "Select Period Range" : "Zeitraum der Periode wählen") 
                        : (isEn ? "Edit Period" : "Periode bearbeiten"))
                .setTheme(com.google.android.material.R.style.ThemeOverlay_Material3_MaterialCalendar);

        if (existingEntry != null) {
            builder.setSelection(new Pair<>(existingEntry.startDate, existingEntry.endDate));
        }

        MaterialDatePicker<Pair<Long, Long>> dateRangePicker = builder.build();

        dateRangePicker.addOnPositiveButtonClickListener(selection -> {
            if (selection.first != null && selection.second != null) {
                if (existingEntry == null) {
                    db.periodDao().insert(new PeriodEntry(selection.first, selection.second));
                    Toast.makeText(this, isEn ? "Period saved!" : "Periode gespeichert!", Toast.LENGTH_SHORT).show();
                } else {
                    existingEntry.startDate = selection.first;
                    existingEntry.endDate = selection.second;
                    db.periodDao().update(existingEntry);
                    Toast.makeText(this, isEn ? "Period updated!" : "Periode aktualisiert!", Toast.LENGTH_SHORT).show();
                }
                refreshAll();
            }
        });

        dateRangePicker.show(getSupportFragmentManager(), "DATE_RANGE_PICKER");
    }

    private void showEditDeleteDialog(PeriodEntry entry) {
        SharedPreferences prefs = getSharedPreferences("PhaseFitPrefs", Context.MODE_PRIVATE);
        boolean isEn = prefs.getString("app_language", "de").equals("en");

        new AlertDialog.Builder(this)
                .setTitle(isEn ? "Manage Entry" : "Eintrag verwalten")
                .setMessage(isEn ? "Do you want to edit or delete this period range?" : "Möchtest du diesen Zeitraum bearbeiten oder löschen?")
                .setPositiveButton(isEn ? "Edit" : "Bearbeiten", (dialog, which) -> showDatePicker(entry))
                .setNegativeButton(isEn ? "Delete" : "Löschen", (dialog, which) -> {
                    db.periodDao().delete(entry);
                    Toast.makeText(this, isEn ? "Entry deleted" : "Eintrag gelöscht", Toast.LENGTH_SHORT).show();
                    refreshAll();
                })
                .setNeutralButton(isEn ? "Cancel" : "Abbrechen", null)
                .show();
    }

    private void refreshAll() {
        List<PeriodEntry> entries = db.periodDao().getAllEntries();
        historyAdapter.setEntries(entries);
        updateCalendarUI();
    }

    private void updateCalendarUI() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        tvMonthName.setText(sdf.format(currentDisplayedMonth.getTime()));

        List<Calendar> days = getCalendarDaysForMonth(currentDisplayedMonth);
        List<PeriodEntry> entries = db.periodDao().getAllEntries();
        
        CalendarAdapter calendarAdapter = new CalendarAdapter(this, days, entries);
        gvCalendar.setAdapter(calendarAdapter);
    }

    private List<Calendar> getCalendarDaysForMonth(Calendar month) {
        List<Calendar> days = new ArrayList<>();
        Calendar monthCalendar = (Calendar) month.clone();
        monthCalendar.set(Calendar.DAY_OF_MONTH, 1);
        
        int firstDayOfWeek = monthCalendar.get(Calendar.DAY_OF_WEEK) - 2;
        if (firstDayOfWeek < 0) firstDayOfWeek += 7;
        
        for (int i = 0; i < firstDayOfWeek; i++) {
            days.add(null);
        }

        int daysInMonth = monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        for (int i = 1; i <= daysInMonth; i++) {
            Calendar day = (Calendar) monthCalendar.clone();
            day.set(Calendar.DAY_OF_MONTH, i);
            days.add(day);
        }
        return days;
    }
}