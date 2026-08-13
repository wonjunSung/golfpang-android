package app.hybirds.golfpang.webview;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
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
import android.view.View;
import android.view.ViewGroup.LayoutParams;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;

import java.util.Collections;

import app.hybirds.golfpang.base.BaseApplication;
import app.hybirds.golfpang.common.Constants;
import app.hybirds.golfpang.manager.WindowPopupManager;
import app.hybirds.golfpang.util.NaraePreference;
import app.hybirds.golfpang.util.Utils;
import pyxis.uzuki.live.richutilskt.impl.F1;
import pyxis.uzuki.live.richutilskt.utils.RPermission;


public class WebViewWrapper0829 {
    private static final int SHOW_TOP_HEIGTH = 100;

    private BaseApplication app;
    public static final int FILECHOOSER_RESULTCODE = 1;
    private ValueCallback<Uri> uploadMessage = null;
    private ValueCallback<Uri[]> uploadMessages = null;

    private Context context;
    private GWebView webView;
    private Button btnShared;
    private WindowPopupManager popupManager;

    private OnWebViewPageFinishedListener pageFinishListener;

    public WebViewWrapper0829(Context context, GWebView webView, Button btnShared) {
        this.context = context;
        this.webView = webView;
        this.btnShared = btnShared;
        this.btnShared.setVisibility(View.GONE);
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


    public void loadUrl(String url) {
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

        webView.setWebViewClient(new CustomWebViewClient());
        webView.setWebChromeClient(new ChromeClient());


    }

    String shareUrl = "";

    private void nativeCall(String url) {
        Uri uri = Uri.parse(url);
        if (uri.getHost().equals(Constants.HOST)) {
            String actionParam = uri.getQueryParameter(Constants.ACTION_PARAM);

            if (actionParam.equals(Constants.GET_APP_INFO)) {
                //webView.loadUrl(String.format("javascript:deviceInfo('%s', '%s', '%s')", app.getPrefManager().getRegistrationId(), Constants.DEVICE_TYPE_ANDROID, Utils.androidId(context)));
                Log.d("GET_APP_INFO", app.getPrefManager().getRegistrationId() + Constants.DEVICE_TYPE_ANDROID + Utils.androidId(context) + "versionName-> " + Utils.versionName(context));
                webView.loadUrl(String.format("javascript:deviceInfo('%s', '%s', '%s','%s')", app.getPrefManager().getRegistrationId(), Constants.DEVICE_TYPE_ANDROID, Utils.androidId(context), Utils.versionName(context)));
            }

            if (actionParam.equals(Constants.GET_PHONE_NUM)) {
                //webView.loadUrl(String.format("javascript:deviceInfo('%s', '%s', '%s')", app.getPrefManager().getRegistrationId(), Constants.DEVICE_TYPE_ANDROID, Utils.androidId(context)));
                getPhoneNumber(phone -> webView.loadUrl(String.format("javascript:bindPhone('%s')", phone)));
            }

            if (actionParam.equals(Constants.SET_SHARE_URL)) {
                shareUrl = uri.getQueryParameter("url");
                String subject = "메시지 제목";
                String text = "메시지 내용은\n다음줄에서..";
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_SUBJECT, subject);
                intent.putExtra(Intent.EXTRA_TEXT, shareUrl);
                context.startActivity(intent);
            }

            if (actionParam.equals("clickBtn")) {
                getPhoneNumber(phone -> webView.loadUrl(String.format("javascript:clickEvent('%s')", phone)));
            }
        } else {
            switch (uri.getHost()) {
                case "closePopup":
                    String close = uri.getQueryParameter("isClose");
                    boolean isClose = Boolean.parseBoolean(close);
                    if (isClose) {
                        android.os.Process.killProcess(android.os.Process.myPid());
                    }
                    break;
            }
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
        public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture,
                                      final android.os.Message resultMsg) {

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

        ;

        @Override
        public void onCloseWindow(WebView window) {


            if (closeListener != null) {
                closeListener.onClose();
            }

            //super.onCloseWindow(window);
        }

        @Override
        public boolean onJsAlert(WebView view, String url, String message, final android.webkit.JsResult result) {
            new AlertDialog.Builder(context).setMessage(message)
                    .setPositiveButton(android.R.string.ok, new AlertDialog.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {
                            result.confirm();
                        }
                    }).setCancelable(false).create().show();

            return true;
        }

        @Override
        public boolean onJsConfirm(WebView view, String url, String message, final android.webkit.JsResult result) {

            new AlertDialog.Builder(context).setMessage(message)
                    .setPositiveButton(android.R.string.ok, new AlertDialog.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {
                            result.confirm();
                        }
                    }).setNegativeButton(android.R.string.no, new AlertDialog.OnClickListener() {
                public void onClick(DialogInterface dialog, int which) {
                    result.cancel();
                }
            }).setCancelable(false).create().show();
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


    final CookieManager cookieManager = CookieManager.getInstance();

    private class CustomWebViewClient extends WebViewClient {

        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            Log.d("urlEEonPageStarted", url);

            if (CookieManager.getInstance().getCookie(url) != null) {
                Log.d("getCookie", CookieManager.getInstance().getCookie(url).toString());
                NaraePreference.getInstance(context).put("loginCookie", CookieManager.getInstance().getCookie(url).toString());
                String loginCookie = NaraePreference.getInstance(context).getValue("loginCookie", "");
                if (!TextUtils.isEmpty(loginCookie)) {
                    CookieManager.getInstance().setCookie(url, loginCookie);
                    Log.d("CustomWebViewNull", "CookieEmpty" + " url:" + url + " loginCookie:" + loginCookie);
                } else {
                    Log.d("CustomWebViewNull", "empty");
                }
            } else {
                String loginCookie = NaraePreference.getInstance(context).getValue("loginCookie", "");
                if (!TextUtils.isEmpty(loginCookie)) {
                    CookieManager.getInstance().setCookie(url, loginCookie);
                    Log.d("CustomWebViewClient", "CookieEmpty" + " url:" + url + " loginCookie:" + loginCookie);
                } else {
                    Log.d("CustomWebViewClient", "empty");
                }
            }

            if (btnShared != null) {
                if (url.contains("special_list_view")) {
                    Log.d("special_list_view", "visible");
                    if (shareUrl.equals("")) {
                        shareUrl = "URL을 불러오지 못했습니다.";
                    }
                    btnShared.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            String subject = "메시지 제목";
                            String text = "메시지 내용은\n다음줄에서..";
                            Intent intent = new Intent(Intent.ACTION_SEND);
                            intent.setType("text/plain");
                            intent.putExtra(Intent.EXTRA_SUBJECT, subject);
                            intent.putExtra(Intent.EXTRA_TEXT, shareUrl);
                            context.startActivity(intent);
                        }
                    });
                } else {
                    Log.d("special_list_view", "gone");
                    btnShared.setVisibility(View.GONE);
                }
            }
        }


        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            Log.d("urlEEShould", url);

           /* if (CookieManager.getInstance().getCookie(url) != null) {
                Log.d("getCookie", CookieManager.getInstance().getCookie(url).toString());
                NaraePreference.getInstance(context).put("loginCookie", CookieManager.getInstance().getCookie(url).toString());
            }else{
                String loginCookie = NaraePreference.getInstance(context).getValue("loginCookie", "");
                if(!TextUtils.isEmpty(loginCookie)){
                    CookieManager.getInstance().setCookie(url, loginCookie);
                    Log.d("CustomWebViewClient", "CookieEmpty" + " url:" + url + " loginCookie:" + loginCookie);
                }else{
                    Log.d("CustomWebViewClient", "empty");
                }
            }*/
            Uri uri = Uri.parse(url);
            String scheme = uri.getScheme();


//            if (btnShared != null) {
//                if (url.contains("special_list_view")) {
//                    Log.d("special_list_view", "visible");
//                    btnShared.setVisibility(View.VISIBLE);
//                } else {
//                    Log.d("special_list_view", "gone");
//                    btnShared.setVisibility(View.GONE);
//                }
//            }


            if (scheme.equals(Constants.SCHEME)) {
                nativeCall(url);
                return true;
            } else if (scheme.equals(Constants.SCHEME_TEL)) {
                Intent tel = new Intent(Intent.ACTION_DIAL, Uri.parse(url));
                context.startActivity(tel);
                return true;
            } else if (scheme.equals(Constants.SCHEME_MAIL)) {
                MailTo mt = MailTo.parse(url);
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.putExtra(Intent.EXTRA_EMAIL, new String[]{mt.getTo()});
                intent.putExtra(Intent.EXTRA_TEXT, mt.getBody());
                intent.putExtra(Intent.EXTRA_SUBJECT, mt.getSubject());
                intent.putExtra(Intent.EXTRA_CC, mt.getCc());
                intent.setType("message/rfc822");
                context.startActivity(intent);
                return true;
            } else if (scheme.equals(Constants.SCHEME_SMS)) {
                Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse(url));
                context.startActivity(intent);
                return true;
            } else if (scheme.equals(Constants.SCHEME_GEO) || scheme.equals(Constants.SCHEME_MARKET)) {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    context.startActivity(intent);

                } catch (Exception e) {

                }
                return true;
            }

            return super.shouldOverrideUrlLoading(view, url);
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            if (pageFinishListener != null) {
                pageFinishListener.finished();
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
