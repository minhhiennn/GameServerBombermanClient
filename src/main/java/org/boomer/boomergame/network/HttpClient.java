package org.boomer.boomergame.network;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.*;
import org.boomer.boomergame.objects.lobby.logic.SessionUser;

public class HttpClient {
    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .addInterceptor(chain -> {
                Request original = chain.request();
                Request.Builder requestBuilder = original.newBuilder();

                // Nếu user đã login, thêm header
                if (SessionUser.getUser() != null) {
                    System.out.println("Adding Authorization header for user: " + SessionUser.getUser().getUsername());
                    requestBuilder.addHeader("Authorization", SessionUser.getUser().getUsername());
                }

                Request request = requestBuilder.build();
                return chain.proceed(request);
            })
            .build();

    private static final String BASE_URL = "http://146.190.92.30:8080";

    // ================= GET =================
    public static String get(String endpoint) throws IOException {
        Request request = new Request.Builder()
                .url(BASE_URL + endpoint)
                .build();

        try (Response response = client.newCall(request).execute()) {
            System.out.println(response.code());
            if (response.code() != 200) {
                throw new IOException(response.body().string());
            }
            return response.body().string();
        }
    }

    // ================= POST JSON =================
    public static String post(String endpoint, String json) throws IOException {
        RequestBody body = RequestBody.create(
                MediaType.get("application/json"), json
        );

        Request request = new Request.Builder()
                .url(BASE_URL + endpoint)
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (response.code() != 200) {
                throw new IOException(response.body().string());
            }
            return response.body().string();
        }
    }
}
