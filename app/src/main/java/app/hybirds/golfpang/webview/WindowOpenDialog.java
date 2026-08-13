package app.hybirds.golfpang.webview;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout.LayoutParams;
import android.widget.RelativeLayout;
import android.widget.TextView;

import app.hybirds.golfpang.R;
import app.hybirds.golfpang.base.BaseApplication;
import app.hybirds.golfpang.manager.WindowPopupManager;


public class WindowOpenDialog extends Dialog implements WindowPopupManager.OnPopupWebViewListener {

	private Context context;
	private BaseApplication app;

	private View transView;
	private TextView textViewTitle;
	private GWebView webView;
	private WebViewWrapper wrapper;
	private ImageButton btnClose;

	private RelativeLayout layout;

	public WindowOpenDialog(Context context) {
		super(context, R.style.AppThemeTranslucentAndBackround);
		this.context = context;
		setContentView(R.layout.window_open_dialog);

		initApp();
		initView();
		regEvent();
		
	}
	
	@Override
	public void onBackPressed() {
		if(webView.canGoBack()) {
			webView.goBack();
			return;
		}
		
		super.onBackPressed();
	}

	private void initApp() {
		app = (BaseApplication) context.getApplicationContext();
		

	}

	private void initView() {
		layout = (RelativeLayout) findViewById(R.id.layout);
		transView = findViewById(R.id.trns);
		textViewTitle = (TextView) findViewById(R.id.title);
		btnClose = (ImageButton) findViewById(R.id.btn_close);
	}
	


	private void regEvent() {

		btnClose.setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View v) {
				dismiss();
			}
		});

	}

	public void setWebView(GWebView webview) {

		this.webView = webview;
		layout.addView(webView);
		textViewTitle.setText(webView.getTitle());
		wrapper = new WebViewWrapper(context, null, webView,null);

		wrapper.setOnWebViewLodingEndListener(new WebViewWrapper.OnWebViewPageFinishedListener() {

			@Override
			public void finished() {
				textViewTitle.setText(webView.getTitle());
			}
		});
		
		wrapper.setOnCloseListener(new WebViewWrapper.OnCloseListener() {
			
			@Override
			public void onClose() {
				dismiss();
				
			}
		});
	}

	private void setTitleWidth() {
		LayoutParams params = (LayoutParams) transView.getLayoutParams();
		params.weight = app.getWindowPopupManager().getOpenedPopupSize();
	}
	
	public void sendData(int resultCode, Intent data) {
		wrapper.sendData(resultCode, data);
	}

	@Override
	public void show() {
		app.getWindowPopupManager().addCallback(this);
		setTitleWidth();
		super.show();
	}

	@Override
	public void dismiss() {
		webView.loadUrl("javascript:window.close()");
		app.getWindowPopupManager().removeCallback(this);
		super.dismiss();
	}

	@Override
	public void onResumeTimers() {
		wrapper.resumeTimers();
	}

	@Override
	public void onPauseTimers() {
		wrapper.pauseTimers();
	}

}
