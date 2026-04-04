package com.example.travelling.adapters;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.travelling.R;
import com.example.travelling.models.CustomTourStop;
import com.google.android.material.button.MaterialButton;

import java.util.Collections;
import java.util.List;

public class CustomTourStopAdapter extends RecyclerView.Adapter<CustomTourStopAdapter.StopViewHolder> {
    public interface OnStartDragListener {
        void onStartDrag(RecyclerView.ViewHolder viewHolder);
    }

    public interface OnStopActionListener {
        void onRemoveStop(int position);
        void onStopsReordered();
    }

    private final Context context;
    private List<CustomTourStop> stops;
    private OnStopActionListener listener;
    private OnStartDragListener dragListener;

    public CustomTourStopAdapter(Context context, List<CustomTourStop> stops) {
        this.context = context;
        this.stops = stops;
    }

    public void setOnStopActionListener(OnStopActionListener listener) {
        this.listener = listener;
    }

    public void setOnStartDragListener(OnStartDragListener dragListener) {
        this.dragListener = dragListener;
    }

    public void bindStops(List<CustomTourStop> updatedStops) {
        this.stops = updatedStops;
        notifyDataSetChanged();
    }

    public void moveItem(int fromPosition, int toPosition) {
        if (stops == null || fromPosition < 0 || toPosition < 0
                || fromPosition >= stops.size() || toPosition >= stops.size()) {
            return;
        }
        Collections.swap(stops, fromPosition, toPosition);
        notifyItemMoved(fromPosition, toPosition);
        notifyItemRangeChanged(Math.min(fromPosition, toPosition),
                Math.abs(fromPosition - toPosition) + 1);
        if (listener != null) {
            listener.onStopsReordered();
        }
    }

    @NonNull
    @Override
    public StopViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_custom_tour_stop, parent, false);
        return new StopViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StopViewHolder holder, int position) {
        holder.bind(stops.get(position), position);
    }

    @Override
    public int getItemCount() {
        return stops != null ? stops.size() : 0;
    }

    class StopViewHolder extends RecyclerView.ViewHolder {
        private final TextView textStopOrder;
        private final TextView textStopTitle;
        private final TextView textStopTime;
        private final TextView textStopNote;
        private final TextView textDragHandle;
        private final MaterialButton btnDeleteStop;

        StopViewHolder(@NonNull View itemView) {
            super(itemView);
            textStopOrder = itemView.findViewById(R.id.textStopOrder);
            textStopTitle = itemView.findViewById(R.id.textStopTitle);
            textStopTime = itemView.findViewById(R.id.textStopTime);
            textStopNote = itemView.findViewById(R.id.textStopNote);
            textDragHandle = itemView.findViewById(R.id.textDragHandle);
            btnDeleteStop = itemView.findViewById(R.id.btnDeleteStop);

            btnDeleteStop.setOnClickListener(v -> {
                if (listener != null && getBindingAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onRemoveStop(getBindingAdapterPosition());
                }
            });

            textDragHandle.setOnTouchListener((v, event) -> {
                if (event.getActionMasked() == MotionEvent.ACTION_DOWN
                        && dragListener != null
                        && getBindingAdapterPosition() != RecyclerView.NO_POSITION) {
                    dragListener.onStartDrag(this);
                    return true;
                }
                return false;
            });
        }

        void bind(CustomTourStop stop, int position) {
            textStopOrder.setText(String.valueOf(position + 1));
            textStopTitle.setText(stop.getTitle());

            boolean hasTime = !TextUtils.isEmpty(stop.getTimeLabel());
            textStopTime.setVisibility(hasTime ? View.VISIBLE : View.GONE);
            textStopTime.setText(hasTime ? stop.getTimeLabel() : "");

            boolean hasNote = !TextUtils.isEmpty(stop.getNote());
            textStopNote.setVisibility(hasNote ? View.VISIBLE : View.GONE);
            textStopNote.setText(hasNote ? stop.getNote() : "");
        }
    }
}
