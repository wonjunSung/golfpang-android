package app.hybirds.golfpang.webview;

import android.content.Context;
import android.util.AttributeSet;
import android.webkit.WebView;


/**
 * GWebView.java
 * 
 *	- ScrollEvent 를 위한 WebView
 *
 * @author exception
 *
 * @기능설명
 *	- 기능설명 코멘트...
 *
 * @history
 * 2016. 1. 15. Create : exception
 */
public class GWebView extends WebView {
	
	private OnScrollChangeListener scrollChangeListener;

	public GWebView(Context context) {
		super(context);
	}

	public GWebView(Context context, AttributeSet attrs) {
		super(context, attrs);
	}
	
	@Override
	protected void onScrollChanged(int l, int t, int oldl, int oldt) {
		if(scrollChangeListener != null){
			scrollChangeListener.onScoll(l, t, oldl, oldt);
		}
		super.onScrollChanged(l, t, oldl, oldt);
	}
	
	public void setOnScrollChangeListener(OnScrollChangeListener listener){
		this.scrollChangeListener = listener;
	}
	
	public interface OnScrollChangeListener{
		public void onScoll(int l, int t, int oldl, int oldt);
	}


}
