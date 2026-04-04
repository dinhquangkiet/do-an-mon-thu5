package com.example.travelling.ui.fragments;

import com.example.travelling.BuildConfig;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.travelling.R;
import com.example.travelling.adapters.AiChatAdapter;
import com.example.travelling.adapters.CustomTourDayAdapter;
import com.example.travelling.adapters.TravelPlanAdapter;
import com.example.travelling.api.ApiClient;
import com.example.travelling.api.GeminiApiService;
import com.example.travelling.api.GeminiRequest;
import com.example.travelling.api.GeminiResponse;
import com.example.travelling.database.entity.TravelPlan;
import com.example.travelling.database.model.CustomTourWithDays;
import com.example.travelling.models.CustomTourDay;
import com.example.travelling.models.CustomTourStop;
import com.example.travelling.models.AiChatMessage;
import com.example.travelling.utils.CustomTourFormatter;
import com.example.travelling.utils.CustomTourMapper;
import com.example.travelling.utils.LocalAiFallback;
import com.example.travelling.utils.PriorityPlaceDraftManager;
import com.example.travelling.utils.PriorityPlaceImportUtils;
import com.example.travelling.utils.SessionManager;
import com.example.travelling.viewmodels.CustomTourViewModel;
import com.example.travelling.viewmodels.TravelPlanViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AiPlanFragment extends Fragment {
    private static final int MAX_CHAT_HISTORY_MESSAGES = 24;
    private static final String[] MODEL_FALLBACKS = new String[]{
            "google/gemini-2.0-flash-exp:free",
            "google/gemini-flash-1.5",
            "meta-llama/llama-3.1-8b-instruct:free",
            "mistralai/mistral-7b-instruct:free"
    };
    private static final String HARD_FALLBACK_MODEL = "qwen/qwen3.6-plus:free";

    private TextInputEditText editDestination;
    private TextInputEditText editDuration;
    private TextInputEditText editBudget;
    private TextInputEditText editInterests;
    private TextInputEditText editTravelers;
    private TextInputEditText editCustomTitle;
    private TextInputEditText editCustomDestination;
    private TextInputEditText editCustomDuration;
    private TextInputEditText editCustomTravelers;
    private MaterialButton btnGeneratePlan;
    private MaterialButton btnSavePlan;
    private MaterialButton btnCreateCustomTour;
    private MaterialButton btnSaveCustomTour;
    private MaterialButton btnResetCustomTour;
    private MaterialButton btnAddDay;
    private MaterialButton btnRemoveDay;
    private LinearLayout layoutLoading;
    private MaterialCardView cardPlanResult;
    private TextView textPlanResult;
    private TextView textEmptyPlans;
    private TextView textCustomEmpty;
    private TextView textCustomStatus;
    private TextView textAiChatEmpty;
    private RecyclerView recyclerViewPlans;
    private RecyclerView recyclerViewCustomDays;
    private RecyclerView recyclerViewAiChat;
    private SwipeRefreshLayout swipeRefresh;
    private TextInputEditText editAiChatMessage;

    private TravelPlanAdapter planAdapter;
    private CustomTourDayAdapter customTourDayAdapter;
    private AiChatAdapter aiChatAdapter;
    private TravelPlanViewModel travelPlanViewModel;
    private CustomTourViewModel customTourViewModel;
    private SessionManager sessionManager;
    private PriorityPlaceDraftManager priorityPlaceDraftManager;
    private LiveData<List<TravelPlan>> userPlansLiveData;

    private final List<CustomTourDay> customTourDays = new ArrayList<>();
    private String currentGeneratedPlan = "";
    private int editingCustomTravelPlanId = -1;
    private long editingCustomTravelPlanCreatedAt = 0L;
    private MaterialButton btnSendAiChat;
    private MaterialButton btnClearAiChat;
    private LinearLayout layoutAiChatLoading;
    private final List<AiChatMessage> aiChatMessages = new ArrayList<>();
    private final List<GeminiRequest.Message> aiChatHistory = new ArrayList<>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ai_plan, container, false);

        initViews(view);
        setupSessionManager();
        setupViewModels();
        setupRecyclerViews();
        setupClickListeners();
        setupAiChatBox();
        setupSwipeRefresh();
        observeSavedPlans();
        resetCustomBuilder(false);

        return view;
    }

    private void initViews(View view) {
        editDestination = view.findViewById(R.id.editDestination);
        editDuration = view.findViewById(R.id.editDuration);
        editTravelers = view.findViewById(R.id.editTravelers);
        editBudget = view.findViewById(R.id.editBudget);
        editInterests = view.findViewById(R.id.editInterests);
        editCustomTitle = view.findViewById(R.id.editCustomTitle);
        editCustomDestination = view.findViewById(R.id.editCustomDestination);
        editCustomDuration = view.findViewById(R.id.editCustomDuration);
        editCustomTravelers = view.findViewById(R.id.editCustomTravelers);
        btnGeneratePlan = view.findViewById(R.id.btnGeneratePlan);
        btnSavePlan = view.findViewById(R.id.btnSavePlan);
        btnCreateCustomTour = view.findViewById(R.id.btnCreateCustomTour);
        btnSaveCustomTour = view.findViewById(R.id.btnSaveCustomTour);
        btnResetCustomTour = view.findViewById(R.id.btnResetCustomTour);
        btnAddDay = view.findViewById(R.id.btnAddDay);
        btnRemoveDay = view.findViewById(R.id.btnRemoveDay);
        layoutLoading = view.findViewById(R.id.layoutLoading);
        cardPlanResult = view.findViewById(R.id.cardPlanResult);
        textPlanResult = view.findViewById(R.id.textPlanResult);
        recyclerViewPlans = view.findViewById(R.id.recyclerViewPlans);
        recyclerViewCustomDays = view.findViewById(R.id.recyclerViewCustomDays);
        textEmptyPlans = view.findViewById(R.id.textEmptyPlans);
        textCustomEmpty = view.findViewById(R.id.textCustomEmpty);
        textCustomStatus = view.findViewById(R.id.textCustomStatus);
        textAiChatEmpty = view.findViewById(R.id.textAiChatEmpty);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        recyclerViewAiChat = view.findViewById(R.id.recyclerViewAiChat);
        editAiChatMessage = view.findViewById(R.id.editAiChatMessage);
        btnSendAiChat = view.findViewById(R.id.btnSendAiChat);
        btnClearAiChat = view.findViewById(R.id.btnClearAiChat);
        layoutAiChatLoading = view.findViewById(R.id.layoutAiChatLoading);
    }

    private void setupSessionManager() {
        sessionManager = new SessionManager(requireContext());
        priorityPlaceDraftManager = new PriorityPlaceDraftManager(requireContext());
    }

    private void setupViewModels() {
        travelPlanViewModel = new ViewModelProvider(this).get(TravelPlanViewModel.class);
        customTourViewModel = new ViewModelProvider(this).get(CustomTourViewModel.class);
    }

    @Override
    public void onResume() {
        super.onResume();
        importPriorityPlacesIfNeeded();
    }

    private void setupRecyclerViews() {
        planAdapter = new TravelPlanAdapter(getContext(), new ArrayList<>());
        recyclerViewPlans.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewPlans.setAdapter(planAdapter);
        planAdapter.setOnTravelPlanActionListener(new TravelPlanAdapter.OnTravelPlanActionListener() {
            @Override
            public void onPlanClick(TravelPlan plan) {
                showPlanDetails(plan);
                loadCustomPlanIntoBuilder(plan);
            }

            @Override
            public void onDeletePlan(TravelPlan plan) {
                deletePlan(plan);
            }
        });

        customTourDayAdapter = new CustomTourDayAdapter(getContext(), customTourDays);
        recyclerViewCustomDays.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewCustomDays.setAdapter(customTourDayAdapter);
        customTourDayAdapter.setOnDayActionListener(new CustomTourDayAdapter.OnDayActionListener() {
            @Override
            public void onAddStop(CustomTourDay day) {
                showAddStopDialog(day);
            }

            @Override
            public void onDayUpdated() {
                updateCustomTourState();
            }
        });

        aiChatAdapter = new AiChatAdapter(requireContext(), aiChatMessages);
        recyclerViewAiChat.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewAiChat.setAdapter(aiChatAdapter);
    }

    private void setupClickListeners() {
        btnGeneratePlan.setOnClickListener(v -> generateAiPlan());
        btnSavePlan.setOnClickListener(v -> saveAiPlan());
        btnCreateCustomTour.setOnClickListener(v -> createCustomTourFramework());
        btnSaveCustomTour.setOnClickListener(v -> saveCustomTour());
        btnResetCustomTour.setOnClickListener(v -> resetCustomBuilder(true));
        btnAddDay.setOnClickListener(v -> addOneDay());
        btnRemoveDay.setOnClickListener(v -> removeOneDay());
    }

    private void setupAiChatBox() {
        btnSendAiChat.setOnClickListener(v -> sendAiChatMessage());
        btnClearAiChat.setOnClickListener(v -> clearAiChat());
        editAiChatMessage.setOnEditorActionListener((textView, actionId, event) -> {
            boolean sendAction = actionId == EditorInfo.IME_ACTION_SEND || actionId == EditorInfo.IME_ACTION_DONE;
            boolean enterAction = event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN
                    && !event.isShiftPressed();
            if (sendAction || enterAction) {
                sendAiChatMessage();
                return true;
            }
            return false;
        });
        updateAiChatEmptyState();
        if (aiChatAdapter.getItemCount() == 0) {
            appendAiChatMessage(
                    "assistant",
                    "Xin chao. Minh la AI Travel Assistant. Ban hay mo ta diem den, so ngay, ngan sach hoac so thich de minh goi y nhanh."
            );
        }
    }

    private void setupSwipeRefresh() {
        swipeRefresh.setColorSchemeResources(
                R.color.primary_blue,
                R.color.secondary_orange,
                R.color.accent_green
        );
        swipeRefresh.setOnRefreshListener(() -> {
            swipeRefresh.setRefreshing(false);
            observeSavedPlans();
        });
    }

    private void observeSavedPlans() {
        if (!sessionManager.isLoggedIn()) {
            swipeRefresh.setRefreshing(false);
            textEmptyPlans.setText("Đăng nhập để lưu và xem lại tour của bạn");
            textEmptyPlans.setVisibility(View.VISIBLE);
            recyclerViewPlans.setVisibility(View.GONE);
            return;
        }

        swipeRefresh.setRefreshing(true);
        if (userPlansLiveData != null) {
            userPlansLiveData.removeObservers(getViewLifecycleOwner());
        }
        userPlansLiveData = travelPlanViewModel.getUserTravelPlans(sessionManager.getUserId());
        userPlansLiveData.observe(getViewLifecycleOwner(), plans -> {
            swipeRefresh.setRefreshing(false);
            if (plans != null && !plans.isEmpty()) {
                planAdapter.updatePlans(plans);
                textEmptyPlans.setVisibility(View.GONE);
                recyclerViewPlans.setVisibility(View.VISIBLE);
            } else {
                textEmptyPlans.setText("Chưa có kế hoạch nào được lưu");
                textEmptyPlans.setVisibility(View.VISIBLE);
                recyclerViewPlans.setVisibility(View.GONE);
            }
        });
    }

    private void generateAiPlan() {
        String destination = getTrimmedText(editDestination);
        String budget = getTrimmedText(editBudget);
        String interests = getTrimmedText(editInterests);
        String travelers = getTrimmedText(editTravelers);

        if (TextUtils.isEmpty(destination)) {
            editDestination.setError("Vui lòng nhập điểm đến");
            return;
        }

        int durationDays = parsePositiveNumber(editDuration, "Vui lòng nhập số ngày");
        if (durationDays <= 0) {
            return;
        }

        int travelerCount = parseTravelers(travelers);
        setLoading(true);
        if (generateAiPlanWithFallback(destination, durationDays, budget, interests, travelerCount)) {
            return;
        }
        callGeminiPlan(destination, durationDays, budget, interests, travelerCount);
    }

    private boolean generateAiPlanWithFallback(String destination, int durationDays, String budget, String interests, int travelers) {
        GeminiApiService apiService;
        try {
            apiService = ApiClient.getGeminiApiService();
        } catch (IllegalStateException exception) {
            setLoading(false);
            Toast.makeText(getContext(), "Thieu OPENROUTER_API_KEY trong local.properties", Toast.LENGTH_LONG).show();
            return true;
        }

        String prompt = buildPrompt(destination, durationDays, budget, interests, travelers);
        GeminiRequest.Message[] messages = new GeminiRequest.Message[]{new GeminiRequest.Message("user", prompt)};
        requestWithModelFallback(
                apiService,
                messages,
                new RequestResultCallback() {
                    @Override
                    public void onSuccess(String text) {
                        if (!isAdded()) {
                            return;
                        }
                        setLoading(false);
                        currentGeneratedPlan = text;
                        textPlanResult.setText(text);
                        cardPlanResult.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        if (!isAdded()) {
                            return;
                        }
                        if (isAuthOrQuotaIssue(errorMessage)) {
                            String offlinePlan = LocalAiFallback.buildOfflinePlan(
                                    destination,
                                    durationDays,
                                    budget,
                                    interests,
                                    travelers
                            );
                            setLoading(false);
                            currentGeneratedPlan = offlinePlan;
                            textPlanResult.setText(offlinePlan);
                            cardPlanResult.setVisibility(View.VISIBLE);
                            Toast.makeText(getContext(), "AI online loi, da chuyen sang che do offline.", Toast.LENGTH_LONG).show();
                            return;
                        }

                        setLoading(false);
                        cardPlanResult.setVisibility(View.GONE);
                        Toast.makeText(getContext(), errorMessage, Toast.LENGTH_LONG).show();
                    }
                }
        );
        return true;
    }

    private boolean sendAiChatMessageWithFallback(String userMessage) {
        editAiChatMessage.setText("");
        appendAiChatMessage("user", userMessage);
        aiChatHistory.add(new GeminiRequest.Message("user", userMessage));
        trimChatHistoryIfNeeded();
        setAiChatLoading(true);

        List<GeminiRequest.Message> requestMessages = new ArrayList<>();
        requestMessages.add(new GeminiRequest.Message(
                "system",
                "Ban la tro ly du lich cho nguoi dung Viet Nam. Tra loi ngan gon, ro rang, thuc te."
        ));
        requestMessages.addAll(aiChatHistory);

        GeminiApiService apiService;
        try {
            apiService = ApiClient.getGeminiApiService();
        } catch (IllegalStateException exception) {
            setAiChatLoading(false);
            appendAiChatMessage("assistant", "Thieu OPENROUTER_API_KEY trong local.properties");
            return true;
        }

        requestWithModelFallback(
                apiService,
                requestMessages.toArray(new GeminiRequest.Message[0]),
                new RequestResultCallback() {
                    @Override
                    public void onSuccess(String text) {
                        if (!isAdded()) {
                            return;
                        }
                        setAiChatLoading(false);
                        appendAiChatMessage("assistant", text);
                        aiChatHistory.add(new GeminiRequest.Message("assistant", text));
                        trimChatHistoryIfNeeded();
                    }

                    @Override
                    public void onError(String errorMessage) {
                        if (!isAdded()) {
                            return;
                        }
                        setAiChatLoading(false);
                        if (isAuthOrQuotaIssue(errorMessage)) {
                            appendAiChatMessage(
                                    "assistant",
                                    "[Offline mode] " + LocalAiFallback.buildOfflineChatReply(userMessage)
                            );
                            return;
                        }
                        appendAiChatMessage("assistant", "Minh dang gap loi ket noi AI: " + errorMessage);
                    }
                }
        );
        return true;
    }

    private void requestWithModelFallback(
            GeminiApiService apiService,
            GeminiRequest.Message[] messages,
            RequestResultCallback callback
    ) {
        String configured = BuildConfig.OPENROUTER_MODEL == null ? "" : BuildConfig.OPENROUTER_MODEL.trim();
        List<String> models = new ArrayList<>();
        if (!TextUtils.isEmpty(configured)) {
            models.add(configured);
        }
        models.add(HARD_FALLBACK_MODEL);
        for (String candidate : MODEL_FALLBACKS) {
            if (!models.contains(candidate)) {
                models.add(candidate);
            }
        }
        requestWithModelAt(apiService, models, 0, messages, callback);
    }

    private void requestWithModelAt(
            GeminiApiService apiService,
            List<String> models,
            int modelIndex,
            GeminiRequest.Message[] messages,
            RequestResultCallback callback
    ) {
        if (modelIndex >= models.size()) {
            callback.onError("Khong tim duoc model AI kha dung.");
            return;
        }

        GeminiRequest request = new GeminiRequest(models.get(modelIndex), messages);
        apiService.generateTravelPlan(request).enqueue(new Callback<GeminiResponse>() {
            @Override
            public void onResponse(@NonNull Call<GeminiResponse> call, @NonNull Response<GeminiResponse> response) {
                if (response.isSuccessful()) {
                    String text = extractPlanText(response.body());
                    if (!TextUtils.isEmpty(text)) {
                        callback.onSuccess(text);
                        return;
                    }
                }

                if (shouldRetryAnotherModel(response.code()) && modelIndex + 1 < models.size()) {
                    requestWithModelAt(apiService, models, modelIndex + 1, messages, callback);
                    return;
                }
                callback.onError(buildAiErrorMessage(response.code()));
            }

            @Override
            public void onFailure(@NonNull Call<GeminiResponse> call, @NonNull Throwable t) {
                if (modelIndex + 1 < models.size()) {
                    requestWithModelAt(apiService, models, modelIndex + 1, messages, callback);
                    return;
                }
                callback.onError(t.getMessage() == null ? "Loi mang" : t.getMessage());
            }
        });
    }

    private boolean shouldRetryAnotherModel(int httpCode) {
        return httpCode == 400 || httpCode == 404 || httpCode == 408 || httpCode == 429 || httpCode >= 500;
    }

    private String buildAiErrorMessage(int httpCode) {
        if (httpCode == 401 || httpCode == 403) {
            return "API key AI khong hop le hoac da het han. Kiem tra OPENROUTER_API_KEY.";
        }
        if (httpCode == 402) {
            return "Tai khoan API het credit/quota. Vui long nap them hoac doi model free.";
        }
        if (httpCode == 429) {
            return "API tam het quota. Thu lai sau it phut.";
        }
        return "AI loi " + httpCode + ". Thu lai sau.";
    }

    private boolean isAuthOrQuotaIssue(String message) {
        if (TextUtils.isEmpty(message)) {
            return false;
        }
        String lower = message.toLowerCase();
        return lower.contains("api key")
                || lower.contains("401")
                || lower.contains("403")
                || lower.contains("402")
                || lower.contains("credit")
                || lower.contains("quota");
    }

    private interface RequestResultCallback {
        void onSuccess(String text);

        void onError(String errorMessage);
    }

    private void callGeminiPlan(String destination, int durationDays, String budget, String interests, int travelers) {
        GeminiApiService apiService;
        try {
            apiService = ApiClient.getGeminiApiService();
        } catch (IllegalStateException exception) {
            setLoading(false);
            Toast.makeText(getContext(), "Thieu OPENROUTER_API_KEY trong local.properties", Toast.LENGTH_LONG).show();
            return;
        }
        GeminiRequest request = new GeminiRequest(buildPrompt(destination, durationDays, budget, interests, travelers));

        apiService.generateTravelPlan(request).enqueue(new Callback<GeminiResponse>() {
            @Override
            public void onResponse(@NonNull Call<GeminiResponse> call, @NonNull Response<GeminiResponse> response) {
                if (!isAdded()) {
                    return;
                }

                setLoading(false);
                if (response.isSuccessful()) {
                    String aiPlan = extractPlanText(response.body());
                    if (TextUtils.isEmpty(aiPlan)) {
                        Toast.makeText(getContext(), "AI không trả về nội dung. Thử lại sau.", Toast.LENGTH_SHORT).show();
                        cardPlanResult.setVisibility(View.GONE);
                        return;
                    }

                    currentGeneratedPlan = aiPlan;
                    textPlanResult.setText(aiPlan);
                    cardPlanResult.setVisibility(View.VISIBLE);
                    return;
                }

                String errorMessage;
                if (response.code() == 429) {
                    errorMessage = "API tạm hết quota. Chờ một lúc rồi thử lại.";
                } else if (response.code() == 404) {
                    errorMessage = "Model AI không khả dụng. Kiểm tra cấu hình API.";
                } else {
                    errorMessage = "Không tạo được kế hoạch (lỗi " + response.code() + ")";
                }
                Toast.makeText(getContext(), errorMessage, Toast.LENGTH_LONG).show();
                cardPlanResult.setVisibility(View.GONE);
            }

            @Override
            public void onFailure(@NonNull Call<GeminiResponse> call, @NonNull Throwable t) {
                if (!isAdded()) {
                    return;
                }

                setLoading(false);
                cardPlanResult.setVisibility(View.GONE);
                Toast.makeText(getContext(), "Lỗi gọi AI: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendAiChatMessage() {
        String userMessage = getTrimmedText(editAiChatMessage);
        if (TextUtils.isEmpty(userMessage)) {
            editAiChatMessage.setError("Nhap noi dung truoc khi gui");
            return;
        }
        if (userMessage.length() > 1200) {
            editAiChatMessage.setError("Tin nhan toi da 1200 ky tu");
            return;
        }
        if (sendAiChatMessageWithFallback(userMessage)) {
            return;
        }

        editAiChatMessage.setText("");
        appendAiChatMessage("user", userMessage);
        aiChatHistory.add(new GeminiRequest.Message("user", userMessage));
        trimChatHistoryIfNeeded();
        setAiChatLoading(true);

        List<GeminiRequest.Message> requestMessages = new ArrayList<>();
        requestMessages.add(new GeminiRequest.Message(
                "system",
                "Ban la tro ly du lich cho nguoi dung Viet Nam. Tra loi ngan gon, ro rang, thuc te."
        ));
        requestMessages.addAll(aiChatHistory);

        GeminiApiService apiService;
        try {
            apiService = ApiClient.getGeminiApiService();
        } catch (IllegalStateException exception) {
            setAiChatLoading(false);
            Toast.makeText(getContext(), "Thieu OPENROUTER_API_KEY trong local.properties", Toast.LENGTH_LONG).show();
            return;
        }
        GeminiRequest request = new GeminiRequest(requestMessages.toArray(new GeminiRequest.Message[0]));
        apiService.generateTravelPlan(request).enqueue(new Callback<GeminiResponse>() {
            @Override
            public void onResponse(@NonNull Call<GeminiResponse> call, @NonNull Response<GeminiResponse> response) {
                if (!isAdded()) {
                    return;
                }

                setAiChatLoading(false);
                if (!response.isSuccessful()) {
                    Toast.makeText(
                            getContext(),
                            "Khong gui duoc tin nhan toi AI (loi " + response.code() + ")",
                            Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                String aiReply = extractPlanText(response.body());
                if (TextUtils.isEmpty(aiReply)) {
                    aiReply = "Minh chua nhan duoc noi dung tra loi. Ban thu lai giup minh.";
                }
                appendAiChatMessage("assistant", aiReply);
                aiChatHistory.add(new GeminiRequest.Message("assistant", aiReply));
                trimChatHistoryIfNeeded();
            }

            @Override
            public void onFailure(@NonNull Call<GeminiResponse> call, @NonNull Throwable t) {
                if (!isAdded()) {
                    return;
                }

                setAiChatLoading(false);
                Toast.makeText(getContext(), "Loi chat AI: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void clearAiChat() {
        aiChatHistory.clear();
        aiChatAdapter.clearAll();
        appendAiChatMessage(
                "assistant",
                "Da xoa lich su chat. Ban co the bat dau hoi cau moi."
        );
        updateAiChatEmptyState();
    }

    private void appendAiChatMessage(String role, String content) {
        aiChatAdapter.append(new AiChatMessage(role, content));
        updateAiChatEmptyState();
        recyclerViewAiChat.post(() -> recyclerViewAiChat.scrollToPosition(Math.max(aiChatAdapter.getItemCount() - 1, 0)));
    }

    private void setAiChatLoading(boolean loading) {
        layoutAiChatLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSendAiChat.setEnabled(!loading);
        editAiChatMessage.setEnabled(!loading);
        btnClearAiChat.setEnabled(!loading);
    }

    private void updateAiChatEmptyState() {
        textAiChatEmpty.setVisibility(aiChatAdapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private String buildPrompt(String destination, int durationDays, String budget, String interests, int travelers) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Bạn là chuyên gia tư vấn du lịch tại Việt Nam. ")
                .append("Hãy gợi ý lịch trình trong ").append(durationDays).append(" ngày tại ")
                .append(destination).append(" cho ").append(travelers).append(" người. ");

        if (!TextUtils.isEmpty(budget)) {
            prompt.append("Tổng ngân sách dự kiến: ").append(budget).append(" VND. ");
        } else {
            prompt.append("Ngân sách linh hoạt. ");
        }

        if (!TextUtils.isEmpty(interests)) {
            prompt.append("Sở thích ưu tiên: ").append(interests).append(". ");
        }

        prompt.append("Trả về lịch trình từng ngày, có gợi ý sáng chiều tối, món ăn nên thử, ")
                .append("chi phí ước tính mỗi ngày và viết ngắn gọn bằng tiếng Việt.");
        return prompt.toString();
    }

    private String extractPlanText(GeminiResponse response) {
        if (response == null) {
            return null;
        }

        if (response.getChoices() != null && response.getChoices().length > 0) {
            GeminiResponse.Choice choice = response.getChoices()[0];
            if (choice != null && choice.getMessage() != null && !TextUtils.isEmpty(choice.getMessage().getContent())) {
                return choice.getMessage().getContent().trim();
            }
        }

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

    private void trimChatHistoryIfNeeded() {
        while (aiChatHistory.size() > MAX_CHAT_HISTORY_MESSAGES) {
            aiChatHistory.remove(0);
        }
    }

    private void setLoading(boolean loading) {
        layoutLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnGeneratePlan.setEnabled(!loading);
        if (loading) {
            cardPlanResult.setVisibility(View.GONE);
        }
    }

    private void saveAiPlan() {
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(getContext(), "Bạn cần đăng nhập để lưu kế hoạch", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(currentGeneratedPlan)) {
            Toast.makeText(getContext(), "Chưa có kế hoạch AI để lưu", Toast.LENGTH_SHORT).show();
            return;
        }

        String destination = getTrimmedText(editDestination);
        int durationDays = safePositiveValue(editDuration, 1);
        int travelerCount = parseTravelers(getTrimmedText(editTravelers));
        String title = TextUtils.isEmpty(destination)
                ? "Kế hoạch AI"
                : "Kế hoạch " + destination + " (" + durationDays + " ngày)";

        TravelPlan plan = buildTravelPlan(title, destination, durationDays, travelerCount, currentGeneratedPlan, new Date().getTime());
        travelPlanViewModel.insertTravelPlan(plan);

        Toast.makeText(getContext(), "Đã lưu kế hoạch AI", Toast.LENGTH_SHORT).show();
        clearAiForm();
    }

    private void createCustomTourFramework() {
        String title = getTrimmedText(editCustomTitle);
        String destination = getTrimmedText(editCustomDestination);

        if (TextUtils.isEmpty(title)) {
            editCustomTitle.setError("Vui lòng nhập tên tour");
            return;
        }
        if (TextUtils.isEmpty(destination)) {
            editCustomDestination.setError("Vui lòng nhập điểm đến");
            return;
        }

        int durationDays = parsePositiveNumber(editCustomDuration, "Vui lòng nhập số ngày");
        if (durationDays <= 0) {
            return;
        }

        int travelerCount = parseTravelers(getTrimmedText(editCustomTravelers));
        if (TextUtils.isEmpty(getTrimmedText(editCustomTravelers))) {
            editCustomTravelers.setText(String.valueOf(travelerCount));
        }

        customTourDays.clear();
        for (int dayNumber = 1; dayNumber <= durationDays; dayNumber++) {
            customTourDays.add(new CustomTourDay(dayNumber));
        }
        customTourDayAdapter.updateDays(customTourDays);
        updateCustomTourState();

        Toast.makeText(
                getContext(),
                "Đã tạo " + durationDays + " ngày cho tour " + title,
                Toast.LENGTH_SHORT
        ).show();
    }

    private void addOneDay() {
        if (customTourDays.isEmpty()) {
            Toast.makeText(getContext(), "Tao khung tour truoc khi them ngay", Toast.LENGTH_SHORT).show();
            return;
        }

        customTourDays.add(new CustomTourDay(customTourDays.size() + 1));
        customTourDayAdapter.updateDays(customTourDays);
        editCustomDuration.setText(String.valueOf(customTourDays.size()));
        updateCustomTourState();
    }

    private void removeOneDay() {
        if (customTourDays.isEmpty()) {
            Toast.makeText(getContext(), "Khong con ngay de bot", Toast.LENGTH_SHORT).show();
            return;
        }

        int lastIndex = customTourDays.size() - 1;
        CustomTourDay lastDay = customTourDays.get(lastIndex);
        if (!lastDay.getStops().isEmpty()) {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Bot ngay cuoi")
                    .setMessage("Ngay cuoi dang co diem dung. Ban co chac chan xoa ngay nay?")
                    .setNegativeButton("Huy", null)
                    .setPositiveButton("Xoa", (dialog, which) -> removeLastDay(lastIndex))
                    .show();
            return;
        }

        removeLastDay(lastIndex);
    }

    private void removeLastDay(int lastIndex) {
        customTourDays.remove(lastIndex);
        customTourDayAdapter.updateDays(customTourDays);
        editCustomDuration.setText(customTourDays.isEmpty() ? "" : String.valueOf(customTourDays.size()));
        updateCustomTourState();
    }

    private void showAddStopDialog(CustomTourDay day) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_tour_stop, null, false);
        TextInputEditText editStopTitle = dialogView.findViewById(R.id.editStopTitle);
        TextInputEditText editStopTime = dialogView.findViewById(R.id.editStopTime);
        TextInputEditText editStopNote = dialogView.findViewById(R.id.editStopNote);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Thêm điểm dừng")
                .setView(dialogView)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Thêm", null)
                .create();

        dialog.setOnShowListener(ignored -> dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(buttonView -> {
                    String stopTitle = getTrimmedText(editStopTitle);
                    if (TextUtils.isEmpty(stopTitle)) {
                        editStopTitle.setError("Nhập tên điểm dừng");
                        return;
                    }

                    day.getStops().add(new CustomTourStop(
                            stopTitle,
                            getTrimmedText(editStopTime),
                            getTrimmedText(editStopNote)
                    ));
                    customTourDayAdapter.notifyDataSetChanged();
                    updateCustomTourState();
                    dialog.dismiss();
                }));

        dialog.show();
    }

    private void saveCustomTour() {
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(getContext(), "Bạn cần đăng nhập để lưu tour", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = getTrimmedText(editCustomTitle);
        String destination = getTrimmedText(editCustomDestination);
        if (TextUtils.isEmpty(title)) {
            editCustomTitle.setError("Vui lòng nhập tên tour");
            return;
        }
        if (TextUtils.isEmpty(destination)) {
            editCustomDestination.setError("Vui lòng nhập điểm đến");
            return;
        }
        if (customTourDays.isEmpty()) {
            Toast.makeText(getContext(), "Tạo khung tour trước khi lưu", Toast.LENGTH_SHORT).show();
            return;
        }

        int durationDays = safePositiveValue(editCustomDuration, customTourDays.size());
        int travelerCount = parseTravelers(getTrimmedText(editCustomTravelers));
        String planContent = CustomTourFormatter.buildPlanContent(title, destination, travelerCount, customTourDays);
        TravelPlan plan = buildTravelPlan(
                title,
                destination,
                durationDays,
                travelerCount,
                planContent,
                editingCustomTravelPlanCreatedAt > 0 ? editingCustomTravelPlanCreatedAt : new Date().getTime()
        );

        setCustomSaveState(false);
        List<CustomTourDay> snapshotDays = snapshotCustomTourDays();

        if (editingCustomTravelPlanId > 0) {
            customTourViewModel.updateCustomTour(editingCustomTravelPlanId, plan, snapshotDays, new CustomTourViewModel.OnTourSavedListener() {
                @Override
                public void onSuccess(long travelPlanId) {
                    setCustomSaveState(true);
                    currentGeneratedPlan = planContent;
                    textPlanResult.setText(planContent);
                    cardPlanResult.setVisibility(View.VISIBLE);
                    enterEditingMode((int) travelPlanId, plan.getCreatedAt());
                    Toast.makeText(getContext(), "Đã cập nhật tour kéo-thả", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String error) {
                    setCustomSaveState(true);
                    Toast.makeText(getContext(), normalizeError(error, "Không cập nhật được tour"), Toast.LENGTH_SHORT).show();
                }
            });
            return;
        }

        customTourViewModel.saveCustomTour(plan, snapshotDays, new CustomTourViewModel.OnTourSavedListener() {
            @Override
            public void onSuccess(long travelPlanId) {
                setCustomSaveState(true);
                currentGeneratedPlan = planContent;
                textPlanResult.setText(planContent);
                cardPlanResult.setVisibility(View.VISIBLE);
                enterEditingMode((int) travelPlanId, plan.getCreatedAt());
                Toast.makeText(
                        getContext(),
                        "Đã lưu tour tự thiết kế (" + CustomTourFormatter.buildPreviewText(snapshotDays) + ")",
                        Toast.LENGTH_SHORT
                ).show();
            }

            @Override
            public void onError(String error) {
                setCustomSaveState(true);
                Toast.makeText(getContext(), normalizeError(error, "Không lưu được tour"), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCustomPlanIntoBuilder(TravelPlan plan) {
        customTourViewModel.loadCustomTour(plan.getId(), new CustomTourViewModel.OnTourLoadedListener() {
            @Override
            public void onLoaded(CustomTourWithDays customTour) {
                if (!isAdded() || customTour == null) {
                    return;
                }
                populateCustomBuilder(plan, customTour);
                Toast.makeText(getContext(), "Đã nạp tour kéo-thả vào builder", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                if (isAdded() && !TextUtils.isEmpty(error)) {
                    Toast.makeText(getContext(), normalizeError(error, "Không tải được tour"), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void importPriorityPlacesIfNeeded() {
        if (priorityPlaceDraftManager == null) {
            return;
        }

        java.util.List<com.example.travelling.models.PriorityPlaceDraftItem> priorityPlaces =
                priorityPlaceDraftManager.consumeDraft();
        if (priorityPlaces.isEmpty()) {
            return;
        }

        resetCustomBuilder(false);
        customTourDays.clear();
        customTourDays.addAll(PriorityPlaceImportUtils.buildDays(priorityPlaces));
        customTourDayAdapter.updateDays(customTourDays);

        editCustomTitle.setText(PriorityPlaceImportUtils.buildTitle(priorityPlaces));
        editCustomDestination.setText(PriorityPlaceImportUtils.buildDestinationLabel(priorityPlaces));
        editCustomDuration.setText(String.valueOf(customTourDays.size()));
        if (TextUtils.isEmpty(getTrimmedText(editCustomTravelers))) {
            editCustomTravelers.setText("1");
        }

        textCustomStatus.setText("Đã nhập từ danh sách ưu tiên");
        updateCustomTourState();
        Toast.makeText(
                getContext(),
                "Đã tạo tour nháp từ danh sách ưu tiên. Bạn có thể chỉnh tiếp rồi lưu.",
                Toast.LENGTH_LONG
        ).show();
    }

    private void populateCustomBuilder(TravelPlan plan, CustomTourWithDays customTour) {
        List<CustomTourDay> mappedDays = CustomTourMapper.toUiDays(customTour);
        if (mappedDays.isEmpty()) {
            int fallbackDuration = Math.max(plan.getDuration(), 1);
            for (int i = 1; i <= fallbackDuration; i++) {
                mappedDays.add(new CustomTourDay(i));
            }
        }

        editCustomTitle.setText(plan.getTitle());
        editCustomDestination.setText(plan.getDestination());
        editCustomDuration.setText(String.valueOf(Math.max(plan.getDuration(), mappedDays.size())));
        editCustomTravelers.setText(String.valueOf(Math.max(plan.getNumberOfPeople(), 1)));

        customTourDays.clear();
        customTourDays.addAll(mappedDays);
        customTourDayAdapter.updateDays(customTourDays);
        updateCustomTourState();
        enterEditingMode(plan.getId(), plan.getCreatedAt());
    }

    private void enterEditingMode(int travelPlanId, long createdAt) {
        editingCustomTravelPlanId = travelPlanId;
        editingCustomTravelPlanCreatedAt = createdAt;
        textCustomStatus.setText("Đang chỉnh sửa tour đã lưu");
        btnSaveCustomTour.setText("Cập nhật tour");
    }

    private void exitEditingMode() {
        editingCustomTravelPlanId = -1;
        editingCustomTravelPlanCreatedAt = 0L;
        textCustomStatus.setText("Đang tạo tour mới");
        btnSaveCustomTour.setText("Lưu tour");
    }

    private void resetCustomBuilder(boolean showMessage) {
        exitEditingMode();
        editCustomTitle.setText("");
        editCustomDestination.setText("");
        editCustomDuration.setText("");
        editCustomTravelers.setText("");
        customTourDays.clear();
        if (customTourDayAdapter != null) {
            customTourDayAdapter.updateDays(customTourDays);
        }
        updateCustomTourState();

        if (showMessage && isAdded()) {
            Toast.makeText(getContext(), "Đã đặt lại builder tour", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateCustomTourState() {
        boolean hasFramework = !customTourDays.isEmpty();
        textCustomEmpty.setVisibility(hasFramework ? View.GONE : View.VISIBLE);
        recyclerViewCustomDays.setVisibility(hasFramework ? View.VISIBLE : View.GONE);
        btnSaveCustomTour.setEnabled(hasFramework);
        btnSaveCustomTour.setAlpha(hasFramework ? 1f : 0.65f);
        btnRemoveDay.setEnabled(hasFramework);
        btnRemoveDay.setAlpha(hasFramework ? 1f : 0.65f);
        btnAddDay.setEnabled(true);
    }

    private void setCustomSaveState(boolean enabled) {
        btnCreateCustomTour.setEnabled(enabled);
        btnSaveCustomTour.setEnabled(enabled && !customTourDays.isEmpty());
        btnResetCustomTour.setEnabled(enabled);
        btnAddDay.setEnabled(enabled);
        btnRemoveDay.setEnabled(enabled && !customTourDays.isEmpty());
        btnSaveCustomTour.setAlpha(enabled && !customTourDays.isEmpty() ? 1f : 0.65f);
        btnRemoveDay.setAlpha(enabled && !customTourDays.isEmpty() ? 1f : 0.65f);
    }

    private TravelPlan buildTravelPlan(String title, String destination, int durationDays, int travelerCount, String content, long createdAt) {
        TravelPlan plan = new TravelPlan();
        plan.setUserId(sessionManager.getUserId());
        plan.setTitle(title);
        plan.setDestination(destination);
        plan.setDuration(durationDays);
        plan.setNumberOfPeople(travelerCount);
        plan.setGeneratedPlan(content);
        plan.setCreatedAt(createdAt);
        return plan;
    }

    private List<CustomTourDay> snapshotCustomTourDays() {
        List<CustomTourDay> snapshot = new ArrayList<>();
        for (CustomTourDay day : customTourDays) {
            CustomTourDay copiedDay = new CustomTourDay(day.getDayNumber());
            for (CustomTourStop stop : day.getStops()) {
                copiedDay.getStops().add(new CustomTourStop(
                        stop.getTitle(),
                        stop.getTimeLabel(),
                        stop.getNote()
                ));
            }
            snapshot.add(copiedDay);
        }
        return snapshot;
    }

    private void clearAiForm() {
        editDestination.setText("");
        editDuration.setText("");
        editTravelers.setText("");
        editBudget.setText("");
        editInterests.setText("");
        cardPlanResult.setVisibility(View.GONE);
        currentGeneratedPlan = "";
    }

    private void showPlanDetails(TravelPlan plan) {
        textPlanResult.setText(plan.getGeneratedPlan());
        cardPlanResult.setVisibility(View.VISIBLE);
        currentGeneratedPlan = plan.getGeneratedPlan();
    }

    private void deletePlan(TravelPlan plan) {
        if (plan.getId() == editingCustomTravelPlanId) {
            resetCustomBuilder(false);
        }
        travelPlanViewModel.deleteTravelPlan(plan);
        Toast.makeText(getContext(), "Đã xóa kế hoạch", Toast.LENGTH_SHORT).show();
    }

    private int parseTravelers(String travelers) {
        try {
            int value = Integer.parseInt(travelers);
            return value > 0 ? value : 1;
        } catch (Exception exception) {
            return 1;
        }
    }

    private int parsePositiveNumber(TextInputEditText input, String emptyErrorMessage) {
        String value = getTrimmedText(input);
        if (TextUtils.isEmpty(value)) {
            input.setError(emptyErrorMessage);
            return -1;
        }

        try {
            int parsed = Integer.parseInt(value);
            if (parsed <= 0) {
                input.setError("Giá trị phải lớn hơn 0");
                return -1;
            }
            return parsed;
        } catch (NumberFormatException exception) {
            input.setError("Nhập số hợp lệ");
            return -1;
        }
    }

    private int safePositiveValue(TextInputEditText input, int fallback) {
        try {
            int parsed = Integer.parseInt(getTrimmedText(input));
            return parsed > 0 ? parsed : fallback;
        } catch (Exception exception) {
            return fallback;
        }
    }

    private String getTrimmedText(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private String normalizeError(String error, String fallback) {
        return TextUtils.isEmpty(error) ? fallback : error;
    }
}
