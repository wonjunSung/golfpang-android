package app.hybirds.golfpang.manager;

import android.content.Context;
import android.content.SharedPreferences;

import app.hybirds.golfpang.util.Utils;


/**
 * SharedPreferenceManager.java
 * 
 * - SharedPreference 관리객체
 *
 * @author exception
 *
 * @기능설명 - 기능설명 코멘트...
 *
 * @history 2016. 1. 14. Create : exception
 */
public class SharedPreferenceManager {

	private static final String	SYSTEM_PREF_NAME	= "systemPrefName";

	private static final String	GCM_REG_ID			= "registration_id";
	private static final String	GCM_APP_VERSION		= "appVersion";

	private static final String	LOCK_SCREEN_USE		= "lockScreenUse";
	private static final String	EVENT_POP_USE		= "eventPopUse";
	private static final String	PUSH_SEQ			= "pushSeq";

	private Context				context;
	private SharedPreferences	systemPref;

	public SharedPreferenceManager(Context context) {
		this.context = context;
		systemPref = this.context.getSharedPreferences(SYSTEM_PREF_NAME, Context.MODE_PRIVATE);
	}

	/**
	 * GCM regId 가져오기
	 * 
	 * @return
	 */
	public String getRegistrationId() {
		int registeredVersion = getRegAppVersion();
		int currentVersion = Utils.versionCode(context);

		if(registeredVersion != currentVersion) {
			return "";
		}
		return systemPref.getString(GCM_REG_ID, "");
	}

	/**
	 * GCM regId 저장
	 * 
	 * @param value
	 */
	public void setRegistrationId(String value) {

		setRegAppVersion(Utils.versionCode(context));
		systemPref.edit().putString(GCM_REG_ID, value).commit();
	}

	/**
	 * GCM regId 등록된 app버전
	 * 
	 * @return
	 */
	public int getRegAppVersion() {
		return systemPref.getInt(GCM_APP_VERSION, 0);
	}

	/**
	 * GCM regId 등록후 app버전 저장
	 * 
	 * @return
	 */
	public void setRegAppVersion(int value) {
		systemPref.edit().putInt(GCM_APP_VERSION, value).commit();
	}

	/**
	 * local 에서 lockscreen 사용여부 가져오기
	 * 
	 * @return
	 */
	public boolean isLockScreen() {
		return systemPref.getBoolean(LOCK_SCREEN_USE, false);
	}

	/**
	 * local 에서 lockscreen 사용여부 저장
	 * 
	 * @param flag
	 */
	public void setLockScreen(boolean flag) {
		systemPref.edit().putBoolean(LOCK_SCREEN_USE, flag).commit();
	}

	/**
	 * local 에서 eventPop 노출여부 가져오기
	 * 
	 * @return
	 */
	public String getEventPop() {
		return systemPref.getString(EVENT_POP_USE, "");
	}

	/**
	 * local 에서 eventPop 노출여부 저장
	 * 
	 * @param flag
	 */
	public void setEventPop(String data) {
		systemPref.edit().putString(EVENT_POP_USE, data).commit();
	}

	public int getPushSeq() {
		return systemPref.getInt(PUSH_SEQ, 0);
	}

	public void setPushSeq(int seq) {
		systemPref.edit().putInt(PUSH_SEQ, seq).commit();
	}

}
