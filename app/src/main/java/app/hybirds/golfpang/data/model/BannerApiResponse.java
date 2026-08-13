package app.hybirds.golfpang.data.model;

import com.google.gson.annotations.SerializedName;
public class BannerApiResponse {
    @SerializedName("CATE")
    private String cate;
    @SerializedName("URL_LINK")
    private String urlLink;
    @SerializedName("IMG")
    private String img;
    @SerializedName("IDX")
    private String idx;

    public String getCate() {
        return cate;
    }

    public void setCate(String cate) {
        this.cate = cate;
    }

    public String getUrlLink() {
        return urlLink;
    }

    public void setUrlLink(String urlLink) {
        this.urlLink = urlLink;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public String getIdx() {
        return idx;
    }

    public void setIdx(String idx) {
        this.idx = idx;
    }

    @Override
    public String toString() {
        return "BannerApiResponse{" +
                "cate='" + cate + '\'' +
                ", urlLink='" + urlLink + '\'' +
                ", img='" + img + '\'' +
                ", idx='" + idx + '\'' +
                '}';
    }
}
