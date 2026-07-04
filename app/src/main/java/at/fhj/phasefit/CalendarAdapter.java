package at.fhj.phasefit;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.Calendar;
import java.util.List;
import at.fhj.phasefit.database.PeriodEntry;

public class CalendarAdapter extends BaseAdapter {
    private Context context;
    private List<Calendar> days;
    private List<PeriodEntry> periodEntries;
    private LayoutInflater inflater;

    public CalendarAdapter(Context context, List<Calendar> days, List<PeriodEntry> periodEntries) {
        this.context = context;
        this.days = days;
        this.periodEntries = periodEntries;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return days.size();
    }

    @Override
    public Object getItem(int position) {
        return days.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_calendar_day, parent, false);
        }

        TextView tvDayNumber = convertView.findViewById(R.id.tvDayNumber);
        View viewHighlight = convertView.findViewById(R.id.viewHighlight);

        Calendar day = days.get(position);
        if (day == null) {
            tvDayNumber.setText("");
            viewHighlight.setVisibility(View.GONE);
        } else {
            tvDayNumber.setText(String.valueOf(day.get(Calendar.DAY_OF_MONTH)));
            
            if (isDayInPeriod(day)) {
                viewHighlight.setVisibility(View.VISIBLE);
                tvDayNumber.setTextColor(Color.WHITE);
            } else {
                viewHighlight.setVisibility(View.GONE);
                tvDayNumber.setTextColor(context.getColor(R.color.black));
            }
        }

        return convertView;
    }

    private boolean isDayInPeriod(Calendar day) {
        // Normalize day to midnight UTC for comparison with database timestamps
        Calendar target = (Calendar) day.clone();
        target.set(Calendar.HOUR_OF_DAY, 0);
        target.set(Calendar.MINUTE, 0);
        target.set(Calendar.SECOND, 0);
        target.set(Calendar.MILLISECOND, 0);
        long time = target.getTimeInMillis();

        for (PeriodEntry entry : periodEntries) {
            // Check if day is between startDate and endDate
            // Note: Database timestamps from MaterialDatePicker are also at midnight UTC
            if (time >= entry.startDate && time <= entry.endDate) {
                return true;
            }
        }
        return false;
    }
}