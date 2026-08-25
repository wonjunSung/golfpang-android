package app.hybirds.golfpang.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.net.UrlQuerySanitizer;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.CookieSyncManager;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.*;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import app.hybirds.golfpang.R;
import app.hybirds.golfpang.adapter.SliderAdapter;
import app.hybirds.golfpang.base.ui.BaseActivity;
import app.hybirds.golfpang.common.Constants;
import app.hybirds.golfpang.data.api.ApiService;
import app.hybirds.golfpang.data.api.RetrofitFactory;
import app.hybirds.golfpang.data.model.BannerApiResponse;
import app.hybirds.golfpang.data.model.SliderData;
import app.hybirds.golfpang.util.SharedPreferencesManager;
import app.hybirds.golfpang.webview.GWebView;
import app.hybirds.golfpang.webview.WebViewWrapper;
import app.hybirds.golfpang.webview.WindowOpenDialog;
import com.bumptech.glide.Glide;
import com.smarteist.autoimageslider.SliderView;
import pyxis.uzuki.live.richutilskt.utils.RichUtils;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MainActivity extends BaseActivity {

    private final ActivityResultLauncher<String> requestPermissionLauncher =
        registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
            if (isGranted) {
                android.util.Log.d("Permission", "알림 권한이 허용되었습니다.");
            } else {
                android.util.Log.d("Permission", "알림 권한이 거부되었습니다.");
            }
        });

    private GWebView webView;
    private WebViewWrapper wrapper;
    public Button btnShared;
    private static final int MSG_FINISH = 1;
    private static final int DELAY = 3000;
    private static final String TAG = MainActivity.class.getSimpleName();
    private ApiService apiService = RetrofitFactory.create();

    private boolean isFinishFlag = false;
    @SuppressLint("HandlerLeak")
    private Handler handler = new Handler() {
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case MSG_FINISH:
                    isFinishFlag = false;
                    break;
                default:
                    break;
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        btnShared = (Button) findViewById(R.id.btnShared);
        initView();
        regEvent();
        openMainPopup();
        askNotificationPermission();

        //앱이 꺼져있을 때 푸쉬메시지 받기
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            linkUrl = extras.getString("link");

            // ★ [핵심 수정] linkUrl이 비어있지 않을 때만 검사하도록 안전장치를 추가했습니다.
            if (linkUrl != null) {
                if (linkUrl.contains("m.golfpang.com")) {
                    final String finalLinkUrl = UrlQuerySanitizer.getUrlAndSpaceLegal().sanitize(linkUrl);
                    loadUrl(finalLinkUrl);
                } else {
                    if (app.getWindowPopupManager().isOpenAble()) {
                        GWebView childView = new GWebView(this);

                        childView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                        final String finalLinkUrl = UrlQuerySanitizer.getUrlAndSpaceLegal().sanitize(linkUrl);
                        childView.loadUrl(finalLinkUrl);
                        openDialog = new WindowOpenDialog(this);
                        openDialog.setWebView(childView);
                        openDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                            @Override
                            public void onDismiss(DialogInterface dialog) {
                                if (openDialog != null) {
                                    openDialog = null;
                                }
                            }
                        });
                        openDialog.show();
                    }
                }
            }
        }

        // null 일 때도 크래시 나지 않고 로그만 안전하게 찍히도록 처리됩니다.
        Log.d(TAG, "onCreate, received link: " + linkUrl);

        if (android.os.Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                    new android.window.OnBackInvokedCallback() {
                        @Override
                        public void onBackInvoked() {
                            customBackLogic(); // 우리가 만든 로직 실행!
                        }
                    }
            );
        }
    }

    private boolean isLoaded = false;
    private boolean isLinkFlag = false;
    private String linkUrl = "";

    private WindowOpenDialog openDialog;

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
//        GCMIntentService.updateInconBadgeCount(this, 0);
        linkUrl = intent.getStringExtra("link");
        if (linkUrl != null) {
            isLinkFlag = true;
            if (linkUrl.contains("m.golfpang.com") && isLoaded) {
                final String finalLinkUrl = UrlQuerySanitizer.getUrlAndSpaceLegal().sanitize(linkUrl);
                loadUrl(finalLinkUrl);
//                                loadUrl(linkUrl);
            } else {
                if (app.getWindowPopupManager().isOpenAble() && isLoaded) { //isLoaded가 뭔지는 모르겠으나 일단 해보자
                    GWebView childView = new GWebView(this);

                    childView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                    final String finalUrl = UrlQuerySanitizer.getUrlAndSpaceLegal().sanitize(linkUrl);
                    childView.loadUrl(finalUrl);
//                    childView.loadUrl(linkUrl);
                    openDialog = new WindowOpenDialog(this);
                    openDialog.setWebView(childView);
                    openDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                        @Override
                        public void onDismiss(DialogInterface dialog) {
                            if (openDialog != null) {
                                openDialog = null;
                            }
                        }
                    });
                    openDialog.show();
                }
            }
            if (isLoaded) {
                final String finalUrl = UrlQuerySanitizer.getUrlAndSpaceLegal().sanitize(linkUrl);
                webView.loadUrl(finalUrl);
            }
        }
    }

    /*@Override
    public void onBackPressed() {
        //FIXME 2018-02-20 서동길 / history.back() 대신 history_back() 호출
        String url = webView.getUrl();
        url = url.replaceFirst("\\?.*$", "");
        if (url.equals("https://m.golfpang.com/") || url.equals("https://m.golfpang.com/m/index.do") ||
                url.equals("https://m_dev.golfpang.com/") || url.equals("https://m_dev.golfpang.com/m/index.do") || url.equals("https://m.golfpang.co.kr/")) {
            if (!isFinishFlag) {
                isFinishFlag = true;

                openClosePopup();
            } else {
                android.os.Process.killProcess(android.os.Process.myPid());
            }
        } else {
            webView.loadUrl("javascript:history_back()");
        }
    }*/

    private void customBackLogic() {
        if (webView == null) {
            moveTaskToBack(true);
            return;
        }

        String url = webView.getUrl();
        if (url == null) {
            webView.loadUrl("javascript:history_back()");
            return;
        }

        url = url.replaceFirst("\\?.*$", "");

        if (url.equals("https://m.golfpang.com/") ||
                url.equals("https://m.golfpang.com/m/index.do") ||
                url.equals("https://m_dev.golfpang.com/") ||
                url.equals("https://m_dev.golfpang.com/m/index.do") ||
                url.equals("https://m.golfpang.co.kr/")) {

            if (!isFinishFlag) {
                isFinishFlag = true;
                openClosePopup(); // 종료 팝업 띄우기
            } else {
                finishAffinity(); // 진짜 종료
            }
        } else {
            webView.loadUrl("javascript:history_back()");
        }
    }

    @Override
    public void onBackPressed() {
        customBackLogic();
    }

    @Override
    protected void onResume() {
        super.onResume();
        app.getWindowPopupManager().onResume();

        //CookieSyncManager.getInstance().startSync();     deprecated and no longer need

        wrapper.resumeTimers();

        // 8.0 미만에서만 처리하면 OK
        if (Build.VERSION.SDK_INT < 26) {
            RichUtils.applyUnReadCount(this, 0);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        app.getWindowPopupManager().onPause();
        //CookieSyncManager.getInstance().stopSync();       deprecated and no longer need
        wrapper.pauseTimers();
    }

    private void initView() {
        webView = (GWebView) findViewById(R.id.webview);
        wrapper = new WebViewWrapper(this, this, webView, null);
        final String finalLinkUrl = UrlQuerySanitizer.getUrlAndSpaceLegal().sanitize(Constants.BASE_URL);
        loadUrl(finalLinkUrl);
        //loadUrl(Constants.BASE_URL);
    }

    private void regEvent() {
        wrapper.setOnWebViewLodingEndListener(new WebViewWrapper.OnWebViewPageFinishedListener() {
            @Override
            public void finished() {
                if (isLinkFlag) {

                    final String finalUrl = UrlQuerySanitizer.getUrlAndSpaceLegal().sanitize(linkUrl);
                    webView.loadUrl(finalUrl);
                    //webView.loadUrl(linkUrl);
                    linkUrl = null;
                    isLinkFlag = false;
                }
                isLoaded = true;
            }
        });
    }

    //bjs: cross scripting 방지
    private void loadUrl(final String url) {
        wrapper.loadUrl(url);
    }

    private void openMainPopup() {
        int after = 1000 * 60 * 60 * 24;
        long ts = SharedPreferencesManager.getMainDialogTS(this);
        Log.d(TAG, ""+ts);
        if(ts + after < System.currentTimeMillis()) {
            List<BannerApiResponse> banners = SharedPreferencesManager.getBanners(this, "mainpop");
            if(!banners.isEmpty()) {
                Dialog dialog = new Dialog(this);
                dialog.setContentView(R.layout.dialog_mainbanner);
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_background);
                ArrayList<SliderData> sliderDataArrayList = new ArrayList<>();
                SliderView sliderView = dialog.findViewById(R.id.slider);
                for(int i = 0; i < Math.min(banners.size(), 5); i++) {
                    sliderDataArrayList.add(new SliderData(banners.get(i).getImg()));
                }
                SliderAdapter adapter = new SliderAdapter(this, sliderDataArrayList);
                adapter.setOnItemClickListener(new SliderAdapter.OnItemClickEventListener() {
                    @Override
                    public void onItemClick(View a_view, int a_position) {
                        clickBanner(banners.get(a_position).getUrlLink(), banners.get(a_position).getIdx());
                        dialog.dismiss();
                    }
                });

                sliderView.setAutoCycleDirection(SliderView.AUTO_CYCLE_DIRECTION_RIGHT);
                sliderView.setSliderAdapter(adapter);
                sliderView.setScrollTimeInSec(3);
                sliderView.setAutoCycle(true);
                sliderView.startAutoCycle();

                TextView btnClose= dialog.findViewById(R.id.btn_close);
                btnClose.setOnClickListener(view -> dialog.dismiss());
                TextView btnOneday= dialog.findViewById(R.id.btn_dontwatch);
                btnOneday.setOnClickListener(view -> {
                    SharedPreferencesManager.saveMainDialogTS(this);
                    dialog.dismiss();
                });
                ImageView imgOneday = dialog.findViewById(R.id.img_dontwatch);
                imgOneday.setOnClickListener(view -> {
                    SharedPreferencesManager.saveMainDialogTS(this);
                    dialog.dismiss();
                });

                ImageButton btnLeft = dialog.findViewById(R.id.btn_slider_left);
                ImageButton btnRight = dialog.findViewById(R.id.btn_slider_right);
                btnLeft.setOnClickListener(v -> {
                    sliderView.setAutoCycle(false);
                    sliderView.slideToPreviousPosition();
                    sliderView.setAutoCycle(true);
                });
                btnRight.setOnClickListener(v -> {
                    sliderView.setAutoCycle(false);
                    sliderView.slideToNextPosition();
                    sliderView.setAutoCycle(true);
                });
                dialog.show();
            }
        }
    }
    public void openClosePopup() {
        List<BannerApiResponse> banners = SharedPreferencesManager.getBanners(this, "endpop");
        if(!banners.isEmpty()) {
            Dialog dialog = new Dialog(this);
            dialog.setContentView(R.layout.dialog_closebanner);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_background);
            ImageView iv = dialog.findViewById(R.id.dialog_image);
            Glide.with(this).load(banners.get(0).getImg()).into(iv);
            iv.setOnClickListener(v -> {
                clickBanner(banners.get(0).getUrlLink(), banners.get(0).getIdx());
                dialog.dismiss();
            });
            TextView btnCancel = dialog.findViewById(R.id.btn_cancel);
            btnCancel.setOnClickListener(view -> dialog.dismiss());
            TextView btnAppExit = dialog.findViewById(R.id.btn_appexit);
            btnAppExit.setOnClickListener(view -> exit());
            dialog.show();
            handler.sendEmptyMessageDelayed(MSG_FINISH, 0);
        } else {
            Toast.makeText(this, R.string.main_finish_msg, Toast.LENGTH_SHORT).show();
            handler.sendEmptyMessageDelayed(MSG_FINISH, DELAY);
        }
    }

    private void askNotificationPermission() {
        // 1. 안드로이드 13 (API 33) 이상 기기인지 꼼꼼하게 체크합니다.
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {

            // 2. 이미 알림 권한을 허용했는지 먼저 확인합니다.
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {

                // ★ 3. 과거 방식(Handler 딜레이 등)은 모두 지우고, 오직 새 런처만 실행합니다!
                requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS);

            }
        }
    }

    private void exit() {
        if (Build.VERSION.SDK_INT >= 21) {
            finishAndRemoveTask();
        } else {
            finish();
        }
        System.exit(0);
    }

    private void clickBanner(String url, String idx) {
        if(url != null) {
            if(url.startsWith("https://m.golfpang.com")) {
                loadUrl(url);
            } else {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(browserIntent);
            }
        }
        apiService.updateBannerClickCnt(idx)
                .enqueue(new Callback<String>() {

                    @Override
                    public void onResponse(Call<String> call, Response<String> response) {
                        Log.d("TAG", response.body());
                    }

                    @Override
                    public void onFailure(Call<String> call, Throwable throwable) {
                        Log.e("TAG", throwable.getLocalizedMessage());
                    }
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == WebViewWrapper.FILECHOOSER_RESULTCODE) {
            wrapper.onActivityResult(requestCode, resultCode, data);
        }
    }

    private class WebClient extends WebViewClient {
        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
        }

        public void onPageFinished(WebView view, String Url) {
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            Log.d("WebClient", url);
            Uri uri = Uri.parse(url);
            return super.shouldOverrideUrlLoading(view, url);
        }
    }

    @Override
    protected void onDestroy() {
        // 앱이 종료될 때 웹뷰 엔진을 완전히 청소해서 네이티브 메모리 누수를 막습니다.
        if (webView != null) {
            webView.clearHistory();
            webView.clearCache(true);
            webView.loadUrl("about:blank"); // 빈 페이지를 띄워서 기존 메모리 해제
            webView.onPause();
            webView.removeAllViews();
            webView.destroy(); // 웹뷰 엔진 강제 종료
            webView = null;
        }
        super.onDestroy();
    }
}
