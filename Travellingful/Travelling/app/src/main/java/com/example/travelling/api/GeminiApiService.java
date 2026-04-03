package com.example.travelling.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import com.example.travelling.api.GeminiRequest;
import com.example.travelling.api.GeminiResponse;

public interface GeminiApiService {
    
@Headers({
    "Content-Type: application/json"
})
@POST("v1/chat/completions")
Call<GeminiResponse> generateTravelPlan(@Body GeminiRequest request);
}
