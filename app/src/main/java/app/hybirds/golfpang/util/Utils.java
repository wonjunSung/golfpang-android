package app.hybirds.golfpang.util;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager.NameNotFoundException;
import android.net.Uri;
import android.provider.Settings;
import android.util.TypedValue;

/**
 * Utils.java
 * 
 * - Util 클래스
 *
 * @author exception
 *
 * @기능설명 - 기능설명 코멘트...
 *
 * @history 2016. 1. 14. Create : exception
 */
public class Utils {

	/**
	 * 버전코드 가져오기
	 * 
	 * @param context
	 * @return
	 */
	public static int versionCode(Context context) {
		try {
			PackageInfo pi = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
			return pi.versionCode;
		} catch (NameNotFoundException e) {
			return 0;
		}
	}

	/**
	 * 버전 이름 가져오기
	 * 
	 * @param context
	 * @return
	 */
	public static String versionName(Context context) {
		try {
			PackageInfo pi = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
			return pi.versionName;
		} catch (NameNotFoundException e) {
			return "";
		}
	}

	/**
	 * 널 검사
	 * 
	 * @param str
	 * @return
	 */
	public static String getTrimmedString(String str) {
		if (str == null || str.equals("")) {
			return "";
		} else {
			return str.trim();
		}
	}

	/**
	 * 인터넷 브라우져로 넘기기
	 * 
	 * @param context
	 * @param url
	 */
	public static void gotoUrl(Context context, String url) {
		try{
			Intent intent = new Intent(Intent.ACTION_VIEW);
			intent.setData(Uri.parse(url));
			context.startActivity(intent);
		}catch(Exception e){
			
		}
		
	}

	/**
	 * dip -> pixel 변환
	 * 
	 * @param context
	 * @param dip
	 * @return
	 */
	public static float dipToPixel(Context context, float dip) {
		return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dip, context.getResources().getDisplayMetrics());
	}

	/**
	 * android id
	 * @param context
	 * @return
	 */
	public static String androidId(Context context) {
		String androidId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
		if (androidId == null)
			androidId = "";

		return androidId;
	}
}
