package com.example.travelling.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.travelling.R;
import com.example.travelling.database.entity.User;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.UserViewHolder> {
    private Context context;
    private List<User> users;
    private OnUserActionListener listener;
    private SimpleDateFormat dateFormat;

    public interface OnUserActionListener {
        void onEditUser(User user);
        void onToggleUserStatus(User user);
        void onDeleteUser(User user);
    }

    public AdminUserAdapter(Context context, List<User> users) {
        this.context = context;
        this.users = users;
        this.dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    }

    public void setOnUserActionListener(OnUserActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = users.get(position);
        holder.bind(user);
    }

    @Override
    public int getItemCount() {
        return users != null ? users.size() : 0;
    }

    public void updateUsers(List<User> newUsers) {
        this.users = newUsers;
        notifyDataSetChanged();
    }

    class UserViewHolder extends RecyclerView.ViewHolder {
        TextView textUserName, textUserEmail, textUserRole, textUserPhone;
        TextView textUserStatus, textCreatedAt;
        MaterialButton btnEditUser, btnToggleStatus, btnDeleteUser;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            textUserName = itemView.findViewById(R.id.textUserName);
            textUserEmail = itemView.findViewById(R.id.textUserEmail);
            textUserRole = itemView.findViewById(R.id.textUserRole);
            textUserPhone = itemView.findViewById(R.id.textUserPhone);
            textUserStatus = itemView.findViewById(R.id.textUserStatus);
            textCreatedAt = itemView.findViewById(R.id.textCreatedAt);
            btnEditUser = itemView.findViewById(R.id.btnEditUser);
            btnToggleStatus = itemView.findViewById(R.id.btnToggleStatus);
            btnDeleteUser = itemView.findViewById(R.id.btnDeleteUser);

            btnEditUser.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onEditUser(users.get(getAdapterPosition()));
                }
            });

            btnToggleStatus.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onToggleUserStatus(users.get(getAdapterPosition()));
                }
            });

            btnDeleteUser.setOnClickListener(v -> {
                if (listener != null && getAdapterPosition() != RecyclerView.NO_POSITION) {
                    listener.onDeleteUser(users.get(getAdapterPosition()));
                }
            });
        }

        public void bind(User user) {
            textUserName.setText(user.getFullName());
            textUserEmail.setText(user.getEmail());
            textUserPhone.setText(user.getPhoneNumber());
            textCreatedAt.setText(dateFormat.format(new java.util.Date(user.getCreatedAt())));

            // Set role
            if (user.isAdmin()) {
                textUserRole.setText("ADMIN");
                textUserRole.setBackgroundResource(R.drawable.bg_status_confirmed);
            } else if (user.isVip()) {
                textUserRole.setText("VIP");
                textUserRole.setBackgroundResource(R.drawable.bg_status_confirmed);
            } else {
                textUserRole.setText("USER");
                textUserRole.setBackgroundResource(R.drawable.bg_status_pending);
            }

            // Set status
            if (user.isActive()) {
                textUserStatus.setText("Hoạt động");
                textUserStatus.setBackgroundResource(R.drawable.bg_status_confirmed);
                btnToggleStatus.setText("Khóa");
                btnToggleStatus.setIcon(context.getDrawable(R.drawable.ic_lock_outline));
            } else {
                textUserStatus.setText("Vô hiệu hóa");
                textUserStatus.setBackgroundResource(R.drawable.bg_status_cancelled);
                btnToggleStatus.setText("Mở khóa");
                btnToggleStatus.setIcon(context.getDrawable(R.drawable.ic_lock_open));
            }
        }
    }
}
