package app.hybirds.golfpang.webview;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.DialogInterface.OnDismissListener;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.MailTo;
import android.net.Uri;
import android.os.Build;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.util.Log;
import android.view.ViewGroup.LayoutParams;
import android.webkit.ConsoleMessage;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;

import java.io.UnsupportedEncodingException;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

import app.hybirds.golfpang.base.BaseApplication;
import app.hybirds.golfpang.common.Constants;
import app.hybirds.golfpang.manager.WindowPopupManager;
import app.hybirds.golfpang.ui.MainActivity;
import app.hybirds.golfpang.util.NaraePreference;
import app.hybirds.golfpang.util.Utils;
import pyxis.uzuki.live.richutilskt.impl.F1;
import pyxis.uzuki.live.richutilskt.utils.RPermission;

public class WebViewWrapper {
    private static final int SHOW_TOP_HEIGTH = 100;
    private static final String PREF_ID = "42dc48bd-daca-4b1e-91ca-0acb9a9437a6";
    private static final String PREF_PW = "9bb60da3-03f3-4433-b87c-c3d78d52ee7f";

    private BaseApplication app;
    public static final int FILECHOOSER_RESULTCODE = 1;
    private ValueCallback<Uri> uploadMessage = null;
    private ValueCallback<Uri[]> uploadMessages = null;

    private Context context;
    private MainActivity mainActivity;
    private GWebView webView;
    private Button btnShared;
    private WindowPopupManager popupManager;

    private OnWebViewPageFinishedListener pageFinishListener;

    public WebViewWrapper(Context context, MainActivity mainActivity, GWebView webView, Button btnShared) {
        this.context = context;
        this.mainActivity = mainActivity;
        this.webView = webView;
        app = (BaseApplication) context.getApplicationContext();
        initSetting();
    }

    public void resumeTimers() {
        webView.resumeTimers();
    }

    public void pauseTimers() {
        webView.pauseTimers();
    }

    private void initSetting() {
        initWebView();
    }

    //bjs: 교차앱스크립팅 대응
    public void loadUrl(final String url) {
        webView.loadUrl(url);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void initWebView() {
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setJavaScriptCanOpenWindowsAutomatically(true);
        webView.getSettings().setUseWideViewPort(true);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.getSettings().setSupportMultipleWindows(true);
        webView.getSettings().setSupportZoom(true);
        webView.getSettings().setBuiltInZoomControls(true);
        webView.getSettings().setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        WebView.setWebContentsDebuggingEnabled(true);

        webView.setWebViewClient(new CustomWebViewClient());
        webView.setWebChromeClient(new ChromeClient());

        //boo: 돋보기 없애고 쿠키허용
        webView.getSettings().setDisplayZoomControls(false);
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        //cookieManager.removeAllCookie();
        //cookieManager.setCookie(Constants.BASE_URL ,cookieManager.getCookie(Constants.BASE_URL));
        cookieManager.setAcceptThirdPartyCookies(webView, true);
        webView.getSettings().setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

    }

    String shareUrl = "";

    private void nativeCall(String url) {
        Uri uri = Uri.parse(url);
        if (uri.getHost().equals(Constants.HOST)) {
            String actionParam = uri.getQueryParameter(Constants.ACTION_PARAM);
            Log.d("WebViewWrapper", String.format("nativeCall: uri : %s", url));

            if (actionParam.equals(Constants.GET_APP_INFO)) {
                webView.loadUrl(String.format("javascript:deviceInfo('%s', '%s', '%s','%s')",
                        app.getPrefManager().getRegistrationId(), Constants.DEVICE_TYPE_ANDROID, Utils.androidId(context), Utils.versionName(context)));
            }

            if (actionParam.equals(Constants.GET_PHONE_NUM)) {
                getPhoneNumber(phone -> webView.loadUrl(String.format("javascript:bindPhone('%s')", phone)));
            }

            if (actionParam.equals(Constants.BROWSE)) {
                String browseUrl = uri.getQueryParameter("url");
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(browseUrl));
                context.startActivity(browserIntent);
            }

            if (actionParam.equals(Constants.SET_SHARE_URL)) {
                shareUrl = uri.getQueryParameter("url");
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_TEXT, shareUrl);
                context.startActivity(Intent.createChooser(intent, "공유하기"));
            }

            if (actionParam.equals("clickBtn")) {
                getPhoneNumber(phone -> webView.loadUrl(String.format("javascript:clickEvent('%s')", phone)));
            }

            if (actionParam.equals("saveLoginInfo")) {
                String id = decodeURLEncode(uri.getQueryParameter("id"));
                String pw = decodeURLEncode(uri.getQueryParameter("pw"));
                NaraePreference.getInstance(context).put(PREF_ID, id);
                NaraePreference.getInstance(context).put(PREF_PW, pw);
            }

            if (actionParam.equals("getLoginInfo")) {
                String id = NaraePreference.getInstance(context).getValue(PREF_ID, "");
                String pw = NaraePreference.getInstance(context).getValue(PREF_PW, "");
                webView.loadUrl(String.format("javascript:getLoginInfoCallback('%s', '%s')", id, pw));
            }

            if (actionParam.equals("clearLoginInfo")) {
                NaraePreference.getInstance(context).put(PREF_ID, "");
                NaraePreference.getInstance(context).put(PREF_PW, "");
            }

            if (actionParam.equals("sendSMS")) {
                String phone = decodeURLEncode(uri.getQueryParameter("phone"));
                String body = decodeURLEncode(uri.getQueryParameter("body"));
                Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + phone));
                intent.putExtra("sms_body", body);
                context.startActivity(intent);
            }

        } else {
            switch (uri.getHost()) {
                case "closePopup":
                    String close = uri.getQueryParameter("isClose");
                    boolean isClose = Boolean.parseBoolean(close);
                    if (isClose) {
                        if(mainActivity != null) {
                            mainActivity.openClosePopup();
                        } else {
                            android.os.Process.killProcess(android.os.Process.myPid());
                        }
                    }
                    break;
            }
        }
    }

    public String decodeURLEncode(String origin) {
        try {
            return URLDecoder.decode(origin, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return "";
        }
    }

    private void getPhoneNumber(final F1<String> callback) {
        RPermission.instance.checkPermission(context,
                Collections.singletonList(Manifest.permission.READ_PHONE_STATE), (object, object1) -> {
                    TelephonyManager mgr = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
                    callback.invoke(mgr.getLine1Number());
                });
    }

    /**
     * 파일 선택창이 뜬다
     */
    private void showFileChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        ((Activity) context).startActivityForResult(Intent.createChooser(intent, "File Chooser"),
                FILECHOOSER_RESULTCODE);
    }

    private WindowOpenDialog openDialog;

    private class ChromeClient extends WebChromeClient {

        @Override
        public boolean onConsoleMessage(ConsoleMessage cm) {
            Log.e(WebViewWrapper.class.getSimpleName(), String.format("%s @ %d: %s", cm.message(),
                    cm.lineNumber(), cm.sourceId()));
            return true;
        }

        @Override
        public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture,
                                      final android.os.Message resultMsg) {
            Log.d("WebViewWrapper", "onCreateWindow: " + app.getWindowPopupManager().isOpenAble());
            if (app.getWindowPopupManager().isOpenAble()) {
                GWebView childView = new GWebView(context);

                childView.setLayoutParams(new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
                WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(childView);
                resultMsg.sendToTarget();

                openDialog = new WindowOpenDialog(context);
                openDialog.setWebView(childView);
                openDialog.setOnDismissListener(new OnDismissListener() {

                    @Override
                    public void onDismiss(DialogInterface dialog) {


                        if (openDialog != null) {
                            openDialog = null;
                        }


                    }
                });
                openDialog.show();

            } else {

                GWebView childView = new GWebView(context);
                childView.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView view, String url) {
                        webView.loadUrl(view.getUrl());
                        return true;
                    }
                });
                WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(childView);
                resultMsg.sendToTarget();
            }
            return true;

            //return super.onCreateWindow(view, isDialog, isUserGesture, resultMsg);
        }

        @Override
        public void onCloseWindow(WebView window) {


            if (closeListener != null) {
                closeListener.onClose();
            }

            //super.onCloseWindow(window);
        }

        public boolean onJsAlert(WebView view, String url, String message, final android.webkit.JsResult result) {
            // 1. context가 Activity인지 확인하여 형변환(Casting) 준비
            if (context instanceof android.app.Activity) {
                android.app.Activity activity = (android.app.Activity) context;

                // ★ 2. 핵심 안전장치: 화면이 정상적으로 살아있을 때만 창을 띄웁니다.
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    new AlertDialog.Builder(context).setMessage(message)
                            .setPositiveButton(android.R.string.ok, new AlertDialog.OnClickListener() {
                                public void onClick(DialogInterface dialog, int which) {
                                    result.confirm();
                                }
                            }).setCancelable(false).create().show();

                    return true;
                }
            }

            // 3. 만약 화면이 죽고 있는 상태라면 창을 띄우지 않고 그냥 자바스크립트를 취소(cancel) 처리합니다.
            // (이 부분이 없으면 팝업은 안 뜨는데 앱이 굳어버리는 프리징 현상이 생길 수 있습니다.)
            result.cancel();
            return true;
        }

        @Override
        public boolean onJsConfirm(WebView view, String url, String message, final android.webkit.JsResult result) {
            // 1. context가 Activity인지 확인
            if (context instanceof android.app.Activity) {
                android.app.Activity activity = (android.app.Activity) context;

                // ★ 2. 핵심 안전장치: 화면이 정상적으로 살아있을 때만 confirm 창을 띄웁니다.
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    new AlertDialog.Builder(context)
                        .setMessage(message)
                        .setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                result.confirm();
                            }
                        })
                        .setNegativeButton(android.R.string.no, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                result.cancel();
                            }
                        })
                        .setCancelable(false)
                        .create()
                        .show();

                    return true;
                }
            }

            // 3. 만약 화면이 죽고 있는 상태라면 창을 띄우지 않고 자바스크립트를 취소(cancel) 처리하여 프리징 방지
            result.cancel();
            return true;
        }

        public void openFileChooser(ValueCallback<Uri> uploadMsg) {

            uploadMessage = uploadMsg;
            showFileChooser();

        }

        public void openFileChooser(ValueCallback uploadMsg, String acceptType) {
            uploadMessage = uploadMsg;
            showFileChooser();
        }

        public void openFileChooser(ValueCallback<Uri> uploadMsg, String acceptType, String capture) {
            uploadMessage = uploadMsg;
            showFileChooser();

        }

        @TargetApi(Build.VERSION_CODES.LOLLIPOP)
        @Override
        public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback,
                                         FileChooserParams fileChooserParams) {

            uploadMessages = filePathCallback;
            showFileChooser();
            return true;
        }
    }

    //final CookieManager cookieManager = CookieManager.getInstance();

    private class CustomWebViewClient extends WebViewClient {

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            Log.d("WebViewWrapper", "shouldOverrideUrlLoading: " + url);

            // 1. 일반 웹페이지 (http, https, javascript)
            if (url.startsWith("http://") || url.startsWith("https://") || url.startsWith("javascript:")) {
                return false;
            }

            // 2. 기본 특수 스킴 처리 (전화, 메일, SMS 등)
            Uri uri = Uri.parse(url);
            String scheme = uri.getScheme();

            if (scheme != null) {
                if (scheme.equals(Constants.SCHEME)) {
                    nativeCall(url);
                    return true;

                } else if (scheme.equals(Constants.SCHEME_TEL)) {
                    try { // ★ 전화 걸기 예외 처리
                        context.startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse(url)));
                    } catch (Exception e) {
                        android.util.Log.e("WebViewWrapper", "TEL 실행 실패: " + e.getMessage());
                    }
                    return true;

                } else if (scheme.equals(Constants.SCHEME_MAIL)) {
                    try { // ★ 메일 쓰기 예외 처리
                        MailTo mt = MailTo.parse(url);
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{mt.getTo()});
                        intent.putExtra(Intent.EXTRA_TEXT, mt.getBody());
                        intent.putExtra(Intent.EXTRA_SUBJECT, mt.getSubject());

                        // 기존 mt.getCc()는 String인데 EXTRA_CC는 String 배열[]을 요구하여 수정한 부분
                        if (mt.getCc() != null && !mt.getCc().isEmpty()) {
                            intent.putExtra(Intent.EXTRA_CC, new String[]{mt.getCc()});
                        }
                        intent.setType("message/rfc822");
                        context.startActivity(intent);
                    } catch (Exception e) {
                        android.util.Log.e("WebViewWrapper", "MAIL 실행 실패: " + e.getMessage());
                    }
                    return true;

                } else if (scheme.equals(Constants.SCHEME_SMS)) {
                    try { // ★ 범인이었던 SMS 예외 처리 (411번 줄)
                        context.startActivity(new Intent(Intent.ACTION_SENDTO, Uri.parse(url)));
                    } catch (Exception e) {
                        android.util.Log.e("WebViewWrapper", "SMS 실행 실패: " + e.getMessage());
                    }
                    return true;

                } else if (scheme.equals(Constants.SCHEME_GEO) || scheme.equals(Constants.SCHEME_MARKET)) {
                    try {
                        context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (Exception e) {
                        android.util.Log.e("WebViewWrapper", "GEO/MARKET 실행 실패: " + e.getMessage());
                    }
                    return true;
                }
            }

            // 3. 결제 모듈(PG) 및 외부 앱 연동 (intent://, ispmobile://, 앱카드 등)
            try {
                Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);

                // 1단계: 무조건 기기에 앱이 있는지 실행부터 시도합니다.
                context.startActivity(intent);
                return true;

            } catch (ActivityNotFoundException e) {
                // ★ 2단계: 폰에 앱이 설치되어 있지 않을 때 (이곳으로 넘어옵니다)
                Log.e("WebViewWrapper", "앱 미설치, 마켓/웹 유도 처리 시작");

                try {
                    Intent intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME);

                    // 2-1. ISP 모바일 결제앱 (설치 안 된 경우 지정된 웹페이지로 유도)
                    if (url.startsWith("ispmobile://")) {
                        String ispUrl = "http://mobile.vpay.co.kr/jsp/MISP/andown.jsp";
                        view.post(new Runnable() {
                            @Override
                            public void run() {
                                view.loadUrl(ispUrl);
                            }
                        });
                        return true;
                    }

                    // 2-2. 대체 주소(fallback_url)가 있는 경우 (최신 크롬 표준)
                    String fallbackUrl = intent.getStringExtra("browser_fallback_url");
                    if (fallbackUrl != null) {
                        view.post(new Runnable() {
                            @Override
                            public void run() {
                                view.loadUrl(fallbackUrl);
                            }
                        });
                        return true;
                    }

                    // 2-3. 구형 백신(DroidX 등) 특별 처리
                    String dataString = intent.getDataString();
                    if (dataString != null && dataString.startsWith("droidxantivirusweb")) {
                        Intent marketIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=net.nshc.droidxantivirus"));
                        context.startActivity(marketIntent);
                        return true;
                    }

                    // 2-4. 그 외의 모든 PG/앱카드 -> 플레이스토어의 해당 앱 다운로드 페이지로 꽂아줍니다.
                    String packageName = intent.getPackage();
                    if (packageName != null) {
                        Intent marketIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + packageName));
                        context.startActivity(marketIntent);
                        return true;
                    }

                } catch (URISyntaxException ex) {
                    Log.e("WebViewWrapper", "URI 파싱 오류: " + ex.getMessage());
                }
            } catch (URISyntaxException e) {
                Log.e("WebViewWrapper", "Intent 파싱 오류: " + e.getMessage());
            }

            return true; // 외부 앱 처리 흐름이므로 웹뷰 자체 이동은 막습니다.
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            Log.d("urlOnPageFinished", url);
            super.onPageFinished(view, url);
            if (pageFinishListener != null) {
                pageFinishListener.finished();
            }
        }

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            if (CookieManager.getInstance().getCookie(url) != null) {
                NaraePreference.getInstance(context).put("loginCookie", CookieManager.getInstance().getCookie(url).toString());
                String loginCookie = NaraePreference.getInstance(context).getValue("loginCookie", "");
                if (!TextUtils.isEmpty(loginCookie)) {
                    CookieManager.getInstance().setCookie(url, loginCookie);
                }
            } else {
                String loginCookie = NaraePreference.getInstance(context).getValue("loginCookie", "");
                if (!TextUtils.isEmpty(loginCookie)) {
                    CookieManager.getInstance().setCookie(url, loginCookie);
                }
            }
        }
    }

    public void sendData(int resultCode, Intent data) {
        if (openDialog != null) {
            openDialog.sendData(resultCode, data);
        } else {
            Uri result = data == null || resultCode != Activity.RESULT_OK ? null : data.getData();
            if (uploadMessage != null) {
                uploadMessage.onReceiveValue(result);
                uploadMessage = null;
            }

            if (uploadMessages != null) {
                if (data != null) {
                    Uri[] results = null;
                    String dataString = data.getDataString();

                    if (dataString != null) {
                        results = new Uri[]{Uri.parse(dataString)};
                    }

                    uploadMessages.onReceiveValue(results);

                } else {
                    uploadMessages.onReceiveValue(null);
                }

                uploadMessages = null;
            }
        }

    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == FILECHOOSER_RESULTCODE) {
            sendData(resultCode, data);
        }
    }

    public void setOnWebViewLodingEndListener(OnWebViewPageFinishedListener pageFinishListener) {
        this.pageFinishListener = pageFinishListener;
    }

    public interface OnWebViewPageFinishedListener {
        public void finished();
    }

    private OnCloseListener closeListener;

    public void setOnCloseListener(OnCloseListener closeListener) {

        this.closeListener = closeListener;
    }

    public interface OnCloseListener {
        public void onClose();
    }
}
