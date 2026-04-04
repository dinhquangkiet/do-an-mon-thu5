package com.example.travelling.api;

import com.example.travelling.BuildConfig;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class ApiClient {

    private static final String BASE_URL = "https://openrouter.ai/api/";
    private static final String API_KEY = BuildConfig.OPENROUTER_API_KEY == null
            ? ""
            : BuildConfig.OPENROUTER_API_KEY.trim();

    private static Retrofit retrofit;

    public static GeminiApiService getGeminiApiService() {
        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            throw new IllegalStateException("OPENROUTER_API_KEY is missing. Configure it in local.properties or environment.");
        }

        if (retrofit == null) {

            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(BuildConfig.DEBUG
                    ? HttpLoggingInterceptor.Level.BODY
                    : HttpLoggingInterceptor.Level.NONE);

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(20, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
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
