package app.hybirds.golfpang.util;

import android.content.Context;
import android.content.SharedPreferences;
import app.hybirds.golfpang.data.model.BannerApiResponse;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SharedPreferencesManager {
    private static final String PREF_NAME = "golfpang";
    private static final String KEY_BANNER = "banner";
    private static final String KEY_MAIN_DIALOG = "maindialog";
    public static void saveMainDialogTS(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putLong(KEY_MAIN_DIALOG, System.currentTimeMillis());
        editor.apply();
    }
    public static long getMainDialogTS(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return sharedPreferences.getLong(KEY_MAIN_DIALOG, 0);
    }

    public static void saveBanners(Context context, List<BannerApiResponse> result) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        Gson gson = new Gson();
        String json = gson.toJson(result);
        editor.putString(KEY_BANNER, json);
        editor.apply();
    }

    public static List<BannerApiResponse> getBanners(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Gson gson = new Gson();
        String json = sharedPreferences.getString(KEY_BANNER, null);
        return gson.fromJson(json, new TypeToken<List<BannerApiResponse>>(){}.getType());
    }
    public static List<BannerApiResponse> getBanners(Context context, String cate) {
        List<BannerApiResponse> banners = getBanners(context);

        if(banners != null && !banners.isEmpty()) {
            return banners.stream().filter(b -> cate.equals(b.getCate())).collect(Collectors.toList());
        } else {
            return new ArrayList<>();
        }
    }
}
