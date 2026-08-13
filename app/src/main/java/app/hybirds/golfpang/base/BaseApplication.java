package app.hybirds.golfpang.base;

import android.app.Application;

import app.hybirds.golfpang.manager.SharedPreferenceManager;
import app.hybirds.golfpang.manager.WindowPopupManager;


/**
 * BaseApplication.java
 * <p>
 * - 클래스 설명 코멘트
 *
 * @author exception
 * @기능설명 - 기능설명 코멘트...
 * @history 2016-05-19 Create : exception
 */
public class BaseApplication extends Application {
    private SharedPreferenceManager prefManager;
    private WindowPopupManager popupManager;

    @Override
    public void onCreate() {
        super.onCreate();

        prefManager = new SharedPreferenceManager(this);
        popupManager = new WindowPopupManager();

    }

    public SharedPreferenceManager getPrefManager() {
        if (prefManager == null) {
            prefManager = new SharedPreferenceManager(this);
        }
        return this.prefManager;
    }

    public WindowPopupManager getWindowPopupManager(){
        if (popupManager == null) {
            popupManager = new WindowPopupManager();
        }
        return this.popupManager;
    }
}
