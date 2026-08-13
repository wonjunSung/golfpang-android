package app.hybirds.golfpang.data.api;

import app.hybirds.golfpang.data.model.BannerApiResponse;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;

public interface ApiService {
    @GET("WEB-INF/views/event/bannerAPI.htm")
    Call<Response<List<BannerApiResponse>>> getBannerApi();

    @GET("m/event/updateBannerClickCnt.do")
    Call<String> updateBannerClickCnt(@Query("idx") String idx);
}
