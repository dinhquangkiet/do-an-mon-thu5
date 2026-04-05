package com.example.travelling.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.travelling.R;
import com.example.travelling.database.entity.TravelPlan;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class TravelPlanAdapter extends RecyclerView.Adapter<TravelPlanAdapter.TravelPlanViewHolder> {
    private Context context;
    private List<TravelPlan> travelPlans;
    private OnTravelPlanActionListener listener;
    private SimpleDateFormat dateFormat;

    public interface OnTravelPlanActionListener {
        void onPlanClick(TravelPlan plan);
        void onDeletePlan(TravelPlan plan);
    }

    public TravelPlanAdapter(Context context, List<TravelPlan> travelPlans) {
        this.context = context;
        this.travelPlans = travelPlans;
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    }

    public void setOnTravelPlanActionListener(OnTravelPlanActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public TravelPlanViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_travel_plan, parent, false);
        return new TravelPlanViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TravelPlanViewHolder holder, int position) {
        TravelPlan plan = travelPlans.get(position);
        holder.bind(plan);
    }

    @Override
    public int getItemCount() {
        return travelPlans != null ? travelPlans.size() : 0;
    }

    public void updatePlans(List<TravelPlan> newPlans) {
        this.travelPlans = newPlans;
        notifyDataSetChanged();
    }

    class TravelPlanViewHolder extends RecyclerView.ViewHolder {
        TextView textPlanTitle, textPlanDate, textPlanContent;
        MaterialButton btnDeletePlan;

        public TravelPlanViewHolder(@NonNull View itemView) {
            super(itemView);
            textPlanTitle = itemView.findViewById(R.id.textPlanTitle);
            textPlanDate = itemView.findViewById(R.id.textPlanDate);
            textPlanContent = itemView.findViewById(R.id.textPlanContent);
            btnDeletePlan = itemView.findViewById(R.id.btnDeletePlan);

            itemView.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onPlanClick(travelPlans.get(getAdapterPosition()));
                }
            });

            btnDeletePlan.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onDeletePlan(travelPlans.get(getAdapterPosition()));
                }
            });
        }

        public void bind(TravelPlan plan) {
            textPlanTitle.setText(plan.getTitle());
            textPlanDate.setText(dateFormat.format(new java.util.Date(plan.getCreatedAt())));
            textPlanContent.setText(plan.getGeneratedPlan());
        }
    }
}