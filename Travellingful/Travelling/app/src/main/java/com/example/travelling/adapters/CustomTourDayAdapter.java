package com.example.travelling.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.travelling.R;
import com.example.travelling.models.CustomTourDay;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class CustomTourDayAdapter extends RecyclerView.Adapter<CustomTourDayAdapter.DayViewHolder> {
    public interface OnDayActionListener {
        void onAddStop(CustomTourDay day);
        void onDayUpdated();
    }

    private final Context context;
    private List<CustomTourDay> days;
    private OnDayActionListener listener;

    public CustomTourDayAdapter(Context context, List<CustomTourDay> days) {
        this.context = context;
        this.days = days;
    }

    public void setOnDayActionListener(OnDayActionListener listener) {
        this.listener = listener;
    }

    public void updateDays(List<CustomTourDay> updatedDays) {
        this.days = updatedDays;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_custom_tour_day, parent, false);
        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        holder.bind(days.get(position));
    }

    @Override
    public int getItemCount() {
        return days != null ? days.size() : 0;
    }

    class DayViewHolder extends RecyclerView.ViewHolder {
        private final TextView textDayTitle;
        private final TextView textDaySubtitle;
        private final TextView textEmptyDay;
        private final RecyclerView recyclerViewDayStops;
        private final MaterialButton btnAddStop;
        private final CustomTourStopAdapter stopAdapter;
        private CustomTourDay currentDay;

        DayViewHolder(@NonNull View itemView) {
            super(itemView);
            textDayTitle = itemView.findViewById(R.id.textDayTitle);
            textDaySubtitle = itemView.findViewById(R.id.textDaySubtitle);
            textEmptyDay = itemView.findViewById(R.id.textEmptyDay);
            recyclerViewDayStops = itemView.findViewById(R.id.recyclerViewDayStops);
            btnAddStop = itemView.findViewById(R.id.btnAddStop);

            stopAdapter = new CustomTourStopAdapter(context, null);
            recyclerViewDayStops.setLayoutManager(new LinearLayoutManager(context));
            recyclerViewDayStops.setAdapter(stopAdapter);

            stopAdapter.setOnStopActionListener(new CustomTourStopAdapter.OnStopActionListener() {
                @Override
                public void onRemoveStop(int position) {
                    if (currentDay == null || position < 0 || position >= currentDay.getStops().size()) {
                        return;
                    }
                    currentDay.getStops().remove(position);
                    stopAdapter.bindStops(currentDay.getStops());
                    updateDayState();
                    if (listener != null) {
                        listener.onDayUpdated();
                    }
                }

                @Override
                public void onStopsReordered() {
                    updateDayState();
                    if (listener != null) {
                        listener.onDayUpdated();
                    }
                }
            });

            ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(
                    ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0) {
                @Override
                public boolean onMove(@NonNull RecyclerView recyclerView,
                                      @NonNull RecyclerView.ViewHolder viewHolder,
                                      @NonNull RecyclerView.ViewHolder target) {
                    stopAdapter.moveItem(
                            viewHolder.getBindingAdapterPosition(),
                            target.getBindingAdapterPosition()
                    );
                    return true;
                }

                @Override
                public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                    // no-op
                }

                @Override
                public boolean isLongPressDragEnabled() {
                    return false;
                }
            };
            ItemTouchHelper itemTouchHelper = new ItemTouchHelper(callback);
            itemTouchHelper.attachToRecyclerView(recyclerViewDayStops);
            stopAdapter.setOnStartDragListener(itemTouchHelper::startDrag);

            btnAddStop.setOnClickListener(v -> {
                if (listener != null && currentDay != null) {
                    listener.onAddStop(currentDay);
                }
            });
        }

        void bind(CustomTourDay day) {
            currentDay = day;
            textDayTitle.setText("Ngày " + day.getDayNumber());
            stopAdapter.bindStops(day.getStops());
            updateDayState();
        }

        private void updateDayState() {
            if (currentDay == null) {
                return;
            }

            int stopCount = currentDay.getStops().size();
            textDaySubtitle.setText(stopCount == 0
                    ? "Chưa có điểm dừng nào"
                    : stopCount + " điểm dừng - Giữ và kéo để đổi thứ tự");
            textEmptyDay.setVisibility(stopCount == 0 ? View.VISIBLE : View.GONE);
        }
    }
}
