package app.hybirds.golfpang.data.api;

import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import static app.hybirds.golfpang.data.api.TrustOkHttpClientUtil.getUnsafeOkHttpClient;

public class RetrofitFactory {
    private static String BASE_URL = "https://m.golfpang.com/";

    public static ApiService create() {

        // Retrofit 객체 생성
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(getUnsafeOkHttpClient().build())
                .build();

        return retrofit.create(ApiService.class);
    }
}
