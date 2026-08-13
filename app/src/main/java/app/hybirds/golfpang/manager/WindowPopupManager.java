package app.hybirds.golfpang.manager;

import android.os.Handler;
import android.os.Message;

import java.util.ArrayList;


/**
 * WindowPopupManager.java
 * 
 *	- PopupManager
 *
 * @author exception
 *
 * @기능설명
 *	- window.open 등으로 열린 화면 처리
 *
 * @history
 * 2016. 1. 21. Create : exception
 */
public class WindowPopupManager {
	private Object lockObject = new Object();
	private ArrayList<OnPopupWebViewListener> callbacks = new ArrayList<OnPopupWebViewListener>();
	
	private static final int CALLBACK_MSG_RESUME = 1000;
	private static final int CALLBACK_MSG_PAUSE = 1001;
	
	private static final int POPUP_MAXSIZE = 3;
	
	private Handler callbackHandler = new Handler() {
		
		@Override
		public void handleMessage(Message msg) {
			switch( msg.what ){
				case CALLBACK_MSG_RESUME :
					((OnPopupWebViewListener) msg.obj).onResumeTimers();
					break;
					
					
				case CALLBACK_MSG_PAUSE :
					((OnPopupWebViewListener) msg.obj).onPauseTimers();
					break;
				
			}
		}
	};
	
	public WindowPopupManager(){
		
	}
	
	public void addCallback(OnPopupWebViewListener callback){
		synchronized (lockObject) {
			callbacks.add(callback);
		}
	}
	
	public void removeCallback(OnPopupWebViewListener callback){
		synchronized (lockObject) {
			callbacks.remove(callback);
		}
	}
	
	public int getOpenedPopupSize(){
		return callbacks.size();
	}
	
	public boolean isOpenAble(){
		return callbacks.size() < POPUP_MAXSIZE;
	}
	
	public void onResume() {
		synchronized (lockObject) {
			for (OnPopupWebViewListener callback : callbacks) {
				resume(CALLBACK_MSG_RESUME, callback);
			}
		}
	}

	
	private void resume(int what, OnPopupWebViewListener callback) {
		final Message msg = callbackHandler.obtainMessage(what, callback);
		callbackHandler.sendMessage(msg);
	}
	
	
	public void onPause() {
		synchronized (lockObject) {
			for (OnPopupWebViewListener callback : callbacks) {
				pause(CALLBACK_MSG_PAUSE, callback);
			}
		}
	}

	
	private void pause(int what, OnPopupWebViewListener callback) {
		final Message msg = callbackHandler.obtainMessage(what, callback);
		callbackHandler.sendMessage(msg);
	}

	
	public interface OnPopupWebViewListener{
		public void onResumeTimers();
		public void onPauseTimers();
	}
}
