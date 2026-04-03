package com.example.travelling.api;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.HttpUrl;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.io.IOException;

public class ApiClient {

    private static final String BASE_URL = "https://openrouter.ai/api/";

    private static final String API_KEY = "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";

    private static Retrofit retrofit;

    public static GeminiApiService getGeminiApiService() {

        if (retrofit == null) {

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .addInterceptor(new Interceptor() {
                        @Override
                        public okhttp3.Response intercept(Chain chain) throws IOException {
                            Request original = chain.request();

                            Request newRequest = original.newBuilder()
                                    .header("Authorization", "Bearer " + API_KEY)
                                    .header("HTTP-Referer", "https://travelling.app")
                                    .header("X-Title", "Travelling App")
                                    .build();

                            return chain.proceed(newRequest);
                        }
                    })
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit.create(GeminiApiService.class);
    }
}
