package at.fhj.phasefit;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import at.fhj.phasefit.database.PeriodEntry;

public class PeriodHistoryAdapter extends RecyclerView.Adapter<PeriodHistoryAdapter.ViewHolder> {

    private List<PeriodEntry> entries = new ArrayList<>();
    private OnItemDoubleClickListener listener;

    public interface OnItemDoubleClickListener {
        void onItemDoubleClick(PeriodEntry entry);
    }

    public void setOnItemDoubleClickListener(OnItemDoubleClickListener listener) {
        this.listener = listener;
    }

    public void setEntries(List<PeriodEntry> entries) {
        this.entries = entries;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_period_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PeriodEntry entry = entries.get(position);
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        
        String start = sdf.format(new Date(entry.startDate));
        String end = sdf.format(new Date(entry.endDate));
        holder.tvPeriodDates.setText(start + " - " + end);

        long diff = entry.endDate - entry.startDate;
        long days = TimeUnit.MILLISECONDS.toDays(diff) + 1;
        holder.tvPeriodDuration.setText(days + Localizer.get(holder.itemView.getContext(), " Tage"));

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            private long lastClickTime = 0;
            @Override
            public void onClick(View v) {
                long clickTime = System.currentTimeMillis();
                if (clickTime - lastClickTime < 300) { // Double click detected
                    if (listener != null) {
                        listener.onItemDoubleClick(entry);
                    }
                }
                lastClickTime = clickTime;
            }
        });
    }

    @Override
    public int getItemCount() {
        return entries.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPeriodDates, tvPeriodDuration;

        ViewHolder(View itemView) {
            super(itemView);
            tvPeriodDates = itemView.findViewById(R.id.tvPeriodDates);
            tvPeriodDuration = itemView.findViewById(R.id.tvPeriodDuration);
        }
    }
}