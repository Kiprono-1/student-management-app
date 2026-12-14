package com.example.stdmanagement;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {

    // IMPORTANT IP ADDRESS GUIDELINES:
    // 1. Android Emulator testing: "http://10.0.2.2:3000/" (10.0.2.2 points to host PC localhost)
    // 2. Physical Phone testing on Wi-Fi: "http://10.10.177.138:3000/"
    // 3. Online Deployed Cloud Server: "https://your-api.onrender.com/"
    
    public static String BASE_URL = "http://10.0.2.2:3000/";

    private static Retrofit retrofit = null;

    public static ApiService getApiService() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }
        return retrofit.create(ApiService.class);
    }

    public static void setBaseUrl(String newUrl) {
        if (!newUrl.endsWith("/")) {
            newUrl = newUrl + "/";
        }
        BASE_URL = newUrl;
        retrofit = null;
    }
}
