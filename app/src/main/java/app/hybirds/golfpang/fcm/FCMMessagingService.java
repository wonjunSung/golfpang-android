package app.hybirds.golfpang.fcm;

import android.os.Build;
import android.text.TextUtils;
import android.util.Log;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import java.util.HashMap;
import java.util.Map;

import app.hybirds.golfpang.notification.NotificationTool;
import pyxis.uzuki.live.richutilskt.utils.RichUtils;

public class FCMMessagingService extends FirebaseMessagingService {
    public static String TAG = FCMMessagingService.class.getSimpleName();

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        Log.d(TAG, "onMessageReceived: ");
        if (remoteMessage.getData().isEmpty()) {
            return;
        }

        Log.d("FCM", String.format("Message data payload: %s", remoteMessage.getData().toString()));

        // 8.0 미만에서만 처리하면 OK
        if (Build.VERSION.SDK_INT < 26) {
            RichUtils.applyUnReadCount(this, 1);
        }

        String title = remoteMessage.getData().get("title");
        String content = remoteMessage.getData().get("body");
        String link = remoteMessage.getData().get("link");
        String imgUrl = remoteMessage.getData().get("imgUrl");

        Map<String, Object> extrasMap = new HashMap<>();
        extrasMap.put("link", link);


        if (!TextUtils.isEmpty(imgUrl)) {
            NotificationTool.downloadBitmap(imgUrl, (bitmap) -> NotificationTool.show(this, content, title, bitmap, extrasMap));
        } else {
            NotificationTool.show(this, content, title, extrasMap);
        }
    }
}