package app.hybirds.golfpang.fcm;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;

import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.FirebaseInstanceIdService;

import app.hybirds.golfpang.base.BaseApplication;

public class FCMService extends FirebaseInstanceIdService {

    @Override
    public void onCreate() {
        super.onCreate();
        String token = FirebaseInstanceId.getInstance().getToken();
        if (token != null && !token.isEmpty()) {
            registerToken(token);
        }
    }

    @Override
    public void onTokenRefresh() {
        super.onTokenRefresh();
        String token = FirebaseInstanceId.getInstance().getToken();
        if (token != null && !token.isEmpty()) {
            registerToken(token);
        }
    }

    private void registerToken(String token) {
        Log.d("FCM", String.format("Refreshed Token: %s", token));
        ((BaseApplication) getApplication()).getPrefManager().setRegistrationId(token);
    }

    public static void startService(Activity activity) {
        Intent intent = new Intent(activity, FCMService.class);
        activity.startService(intent);
    }
}
