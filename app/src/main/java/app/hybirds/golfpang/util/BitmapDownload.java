package app.hybirds.golfpang.util;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class BitmapDownload {
    public static Bitmap download(final String imageUrl){
        Bitmap bmp = null;
        try{
            URL url = new URL(imageUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            if (conn != null) {
                conn.setConnectTimeout(10000);
                conn.setRequestMethod("GET");


                int resCode = conn.getResponseCode();

                if (resCode == HttpURLConnection.HTTP_OK) {

                    InputStream inputStream = conn.getInputStream();

                    try {
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);


                        bmp = bitmap;


                    } finally {
                        if (inputStream != null) {
                            inputStream.close();
                        }
                        conn.disconnect();
                    }

                }
            }
        }catch (Exception e){
            System.out.println("****************Exception******************");
            System.out.println(e.toString());
        }

        System.out.println("return before");
        return bmp;
    }


}
