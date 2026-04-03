package com.example.travelling.ui.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.example.travelling.R;
import com.example.travelling.api.ApiClient;
import com.example.travelling.api.GeminiApiService;
import com.example.travelling.api.GeminiRequest;
import com.example.travelling.api.GeminiResponse;
import com.example.travelling.adapters.TravelPlanAdapter;
import com.example.travelling.database.entity.TravelPlan;
import com.example.travelling.utils.SessionManager;
import com.example.travelling.viewmodels.TravelPlanViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.Date;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AiPlanFragment extends Fragment {
    private TextInputEditText editDestination, editDuration, editBudget, editInterests, editTravelers;
    private MaterialButton btnGeneratePlan, btnSavePlan;
    private LinearLayout layoutLoading;
    private MaterialCardView cardPlanResult;
    private TextView textPlanResult, textEmptyPlans;
    private RecyclerView recyclerViewPlans;
    private SwipeRefreshLayout swipeRefresh;
    
    private TravelPlanAdapter planAdapter;
    private TravelPlanViewModel viewModel;
    private SessionManager sessionManager;
    
    private String currentGeneratedPlan = "";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ai_plan, container, false);
        
        initViews(view);
        setupSessionManager();
        setupViewModel();
        setupRecyclerView();
        setupClickListeners();
        setupSwipeRefresh();
        loadSavedPlans();
        
        return view;
    }

    private void initViews(View view) {
        editDestination = view.findViewById(R.id.editDestination);
        editDuration = view.findViewById(R.id.editDuration);
        editTravelers = view.findViewById(R.id.editTravelers);
        editBudget = view.findViewById(R.id.editBudget);
        editInterests = view.findViewById(R.id.editInterests);
        btnGeneratePlan = view.findViewById(R.id.btnGeneratePlan);
        btnSavePlan = view.findViewById(R.id.btnSavePlan);
        layoutLoading = view.findViewById(R.id.layoutLoading);
        cardPlanResult = view.findViewById(R.id.cardPlanResult);
        textPlanResult = view.findViewById(R.id.textPlanResult);
        recyclerViewPlans = view.findViewById(R.id.recyclerViewPlans);
        textEmptyPlans = view.findViewById(R.id.textEmptyPlans);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
    }
    
    private void setupSessionManager() {
        sessionManager = new SessionManager(requireContext());
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(TravelPlanViewModel.class);
    }

    private void setupRecyclerView() {
        planAdapter = new TravelPlanAdapter(getContext(), new ArrayList<>());
        recyclerViewPlans.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewPlans.setAdapter(planAdapter);

        planAdapter.setOnTravelPlanActionListener(new TravelPlanAdapter.OnTravelPlanActionListener() {
            @Override
            public void onPlanClick(TravelPlan plan) {
                // Show plan details
                showPlanDetails(plan);
            }

            @Override
            public void onDeletePlan(TravelPlan plan) {
                deletePlan(plan);
            }
        });
    }

    private void setupClickListeners() {
        btnGeneratePlan.setOnClickListener(v -> generateAiPlan());
        btnSavePlan.setOnClickListener(v -> savePlan());
    }

    private void setupSwipeRefresh() {
        swipeRefresh.setOnRefreshListener(this::loadSavedPlans);
        swipeRefresh.setColorSchemeResources(
            R.color.primary_blue,
            R.color.secondary_orange,
            R.color.accent_green
        );
    }

    private void generateAiPlan() {
        String destination = editDestination.getText().toString().trim();
        String duration = editDuration.getText().toString().trim();
        String budget = editBudget.getText().toString().trim();
        String interests = editInterests.getText().toString().trim();
        String travelers = editTravelers.getText().toString().trim();

        if (TextUtils.isEmpty(destination)) {
            editDestination.setError("Vui lòng nhập điểm đến");
            return;
        }

        if (TextUtils.isEmpty(duration)) {
            editDuration.setError("Vui lòng nhập số ngày");
            return;
        }

        int durationDays;
        try {
            durationDays = Integer.parseInt(duration);
            if (durationDays <= 0) {
                editDuration.setError("Số ngày phải lớn hơn 0");
                return;
            }
        } catch (NumberFormatException e) {
            editDuration.setError("Số ngày không hợp lệ");
            return;
        }

        int travelerCount = parseTravelers(travelers);

        setLoading(true);
        callGeminiPlan(destination, durationDays, budget, interests, travelerCount);
    }

    private int parseTravelers(String travelers) {
        try {
            int value = Integer.parseInt(travelers);
            return value > 0 ? value : 1;
        } catch (Exception e) {
            return 1;
        }
    }

    private void callGeminiPlan(String destination, int durationDays, String budget, String interests, int travelers) {
        GeminiApiService apiService = ApiClient.getGeminiApiService();
        String prompt = buildPrompt(destination, durationDays, budget, interests, travelers);
        GeminiRequest request = new GeminiRequest(prompt);

        apiService.generateTravelPlan(request).enqueue(new Callback<GeminiResponse>() {
            @Override
            public void onResponse(@NonNull Call<GeminiResponse> call, @NonNull Response<GeminiResponse> response) {
                setLoading(false);

                if (response.isSuccessful()) {
                    String aiPlan = extractPlanText(response.body());
                    if (TextUtils.isEmpty(aiPlan)) {
                        Toast.makeText(getContext(), "AI không trả về nội dung, thử lại sau.", Toast.LENGTH_SHORT).show();
                        cardPlanResult.setVisibility(View.GONE);
                        return;
                    }

                    currentGeneratedPlan = aiPlan;
                    textPlanResult.setText(aiPlan);
                    cardPlanResult.setVisibility(View.VISIBLE);
                } else {
                    String errorMsg;
                    if (response.code() == 429) {
                        errorMsg = "API đã hết quota. Vui lòng đợi 1 phút hoặc thử lại sau.";
                    } else if (response.code() == 404) {
                        errorMsg = "Model AI không khả dụng. Vui lòng kiểm tra cấu hình API.";
                    } else {
                        errorMsg = "Không tạo được kế hoạch (Lỗi " + response.code() + ")";
                    }
                    Toast.makeText(getContext(), errorMsg, Toast.LENGTH_LONG).show();
                    cardPlanResult.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(@NonNull Call<GeminiResponse> call, @NonNull Throwable t) {
                setLoading(false);
                cardPlanResult.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Lỗi gọi AI: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String buildPrompt(String destination, int durationDays, String budget, String interests, int travelers) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Bạn là chuyên gia tư vấn tour du lịch tại Việt Nam. ")
                .append("Hãy gợi ý lịch trình/tour phù hợp trong ").append(durationDays).append(" ngày đến ")
                .append(destination).append(" cho ").append(travelers).append(" người. ");

        if (!TextUtils.isEmpty(budget)) {
            prompt.append("Tổng ngân sách dự kiến: ").append(budget).append(" VND. ");
        } else {
            prompt.append("Ngân sách linh hoạt. ");
        }

        if (!TextUtils.isEmpty(interests)) {
            prompt.append("Ưu tiên sở thích: ").append(interests).append(". ");
        }

        prompt.append("Trả về danh sách từng ngày với gợi ý buổi sáng/chiều/tối, món ăn nên thử, chi phí ước tính mỗi ngày ")
                .append("và đề xuất tour/hành trình phù hợp với ngân sách. Viết ngắn gọn bằng tiếng Việt.");

        return prompt.toString();
    }

    private String extractPlanText(GeminiResponse response) {
        if (response == null || response.getCandidates() == null || response.getCandidates().length == 0) {
            return null;
        }

        GeminiResponse.Candidate candidate = response.getCandidates()[0];
        if (candidate == null || candidate.getContent() == null || candidate.getContent().getParts() == null) {
            return null;
        }

        GeminiResponse.Part[] parts = candidate.getContent().getParts();
        if (parts.length > 0 && parts[0] != null) {
            return parts[0].getText();
        }

        return null;
    }

    private void setLoading(boolean loading) {
        layoutLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnGeneratePlan.setEnabled(!loading);
        if (loading) {
            cardPlanResult.setVisibility(View.GONE);
        }
    }

    private void savePlan() {
        if (TextUtils.isEmpty(currentGeneratedPlan)) {
            Toast.makeText(getContext(), "Không có kế hoạch để lưu", Toast.LENGTH_SHORT).show();
            return;
        }

        String destination = editDestination.getText().toString().trim();
        int durationDays = 0;
        try {
            durationDays = Integer.parseInt(editDuration.getText().toString().trim());
        } catch (Exception ignored) {
        }
        int travelerCount = parseTravelers(editTravelers.getText().toString().trim());
        String title = "Kế hoạch " + destination + " (" + durationDays + " ngày)";
        
        TravelPlan plan = new TravelPlan();
        plan.setUserId(sessionManager.getUserId()); // Current user ID
        plan.setTitle(title);
        plan.setDestination(destination);
        plan.setDuration(durationDays);
        plan.setNumberOfPeople(travelerCount);
        plan.setGeneratedPlan(currentGeneratedPlan);
        plan.setCreatedAt(new Date().getTime());

        viewModel.insertTravelPlan(plan);
        
        Toast.makeText(getContext(), "Đã lưu kế hoạch", Toast.LENGTH_SHORT).show();
        loadSavedPlans();
        
        // Clear form
        clearForm();
    }

    private void clearForm() {
        editDestination.setText("");
        editDuration.setText("");
        editTravelers.setText("");
        editBudget.setText("");
        editInterests.setText("");
        cardPlanResult.setVisibility(View.GONE);
        currentGeneratedPlan = "";
    }

    private void loadSavedPlans() {
        if (!sessionManager.isLoggedIn()) {
            swipeRefresh.setRefreshing(false);
            textEmptyPlans.setVisibility(View.VISIBLE);
            recyclerViewPlans.setVisibility(View.GONE);
            return;
        }
        
        swipeRefresh.setRefreshing(true);
        
        viewModel.getUserTravelPlans(sessionManager.getUserId()).observe(getViewLifecycleOwner(), plans -> {
            swipeRefresh.setRefreshing(false);
            
            if (plans != null && !plans.isEmpty()) {
                planAdapter.updatePlans(plans);
                textEmptyPlans.setVisibility(View.GONE);
                recyclerViewPlans.setVisibility(View.VISIBLE);
            } else {
                textEmptyPlans.setVisibility(View.VISIBLE);
                recyclerViewPlans.setVisibility(View.GONE);
            }
        });
    }

    private void showPlanDetails(TravelPlan plan) {
        // For now, just show in result card
        textPlanResult.setText(plan.getGeneratedPlan());
        cardPlanResult.setVisibility(View.VISIBLE);
        currentGeneratedPlan = plan.getGeneratedPlan();
    }

    private void deletePlan(TravelPlan plan) {
        viewModel.deleteTravelPlan(plan);
        Toast.makeText(getContext(), "Đã xóa kế hoạch", Toast.LENGTH_SHORT).show();
        loadSavedPlans();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Functionality implemented in onCreateView
    }
}
