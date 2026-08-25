package app.hybirds.golfpang.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

import app.hybirds.golfpang.R;
import app.hybirds.golfpang.data.api.ApiService;
import app.hybirds.golfpang.data.api.Response;
import app.hybirds.golfpang.data.api.RetrofitFactory;
import app.hybirds.golfpang.data.model.BannerApiResponse;
import app.hybirds.golfpang.fcm.FCMService;
import app.hybirds.golfpang.util.SharedPreferencesManager;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import retrofit2.Call;
import retrofit2.Callback;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


public class IntroActivity extends AppCompatActivity {

    private static final int DELAY = 1000;
    private static final String TAG = IntroActivity.class.getSimpleName();
    private ApiService apiService = RetrofitFactory.create();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro);

        // ★ 안드로이드 8.0 이상 백그라운드 제한(IllegalStateException) 크래시 방어
        try {
            FCMService.startService(this);
        } catch (IllegalStateException e) {
            android.util.Log.e("IntroActivity", "FCM 서비스 구동 제한 우회: " + e.getMessage());
        } catch (Exception e) {
            android.util.Log.e("IntroActivity", "FCM 서비스 오류 방어: " + e.getMessage());
        }

        getBanner();
    }

    private void startDelay() {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                startMain();
            }
        }, DELAY);
    }

    private void startMain(){
        Intent intent = new Intent(IntroActivity.this, MainActivity.class);
        // ★ [추가할 코드] OS 단에서 애니메이션을 원천 차단하는 가장 강력한 플래그
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);

        startActivity(intent);
        overridePendingTransition(0, 0); // 혹시 모를 구버전 대비용

        //기존 코드 부분
        /*startActivity(intent);*/
        finish();
    }

    private void openIntroPopup() {
        List<BannerApiResponse> banners = SharedPreferencesManager.getBanners(this, "intro");
        ImageView introImage = findViewById(R.id.introImage);
        if(!banners.isEmpty()) {
            Glide.with(this)
                    .load(banners.get(0).getImg())
                    .into(introImage);
            startDelay();
        } else {
            introImage.setBackground(getResources().getDrawable(R.drawable.intro));
            startDelay();
        }
    }

    private void getBanner() {
        apiService.getBannerApi()
                .enqueue(new Callback<Response<List<BannerApiResponse>>>() {
                    @Override
                    public void onResponse(Call<Response<List<BannerApiResponse>>> call, retrofit2.Response<Response<List<BannerApiResponse>>> response) {
                        if(response.isSuccessful()) {
                            List<BannerApiResponse> result = response.body().result;
                            var test = new BannerApiResponse();
                            test.setCate("mainpop");
                            test.setImg("https://admin.golfpang.com/uploadFiles/bannerImages/ab6870c376074e9cb80426cee4e0be02.JPG");
                            test.setUrlLink("http://www.ayutthayagolf.com/");
                            //result.add(test);
                            var test2 = new BannerApiResponse();
                            test2.setCate("endpop");
                            test2.setImg("https://admin.golfpang.com/uploadFiles/bannerImages/ab6870c376074e9cb80426cee4e0be02.JPG");
                            test.setUrlLink("http://www.ayutthayagolf.com/");
                            //result.add(test2);
                            Log.i(TAG, new Gson().toJson(result));
                            SharedPreferencesManager.saveBanners(IntroActivity.this, result);
                            openIntroPopup();
                        }
                    }

                    @Override
                    public void onFailure(Call<Response<List<BannerApiResponse>>> call, Throwable t) {
                        t.printStackTrace();
                        SharedPreferencesManager.saveBanners(IntroActivity.this, new ArrayList<>());
                    }
                });
    }
}
