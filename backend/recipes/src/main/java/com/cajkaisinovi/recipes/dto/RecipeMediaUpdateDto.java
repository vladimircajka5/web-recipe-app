package com.cajkaisinovi.recipes.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public class RecipeMediaUpdateDto {

    @NotNull
    private Boolean keepMainPhoto;

    @NotNull
    @Size(max = 10)
    private List<@NotNull String> retainedAdditionalPhotoUrls;

    @NotNull
    private Boolean keepUploadedVideo;

    @Size(max = 2048)
    private String videoUrl;

    public Boolean getKeepMainPhoto() {
        return keepMainPhoto;
    }

    public void setKeepMainPhoto(Boolean keepMainPhoto) {
        this.keepMainPhoto = keepMainPhoto;
    }

    public List<String> getRetainedAdditionalPhotoUrls() {
        return retainedAdditionalPhotoUrls;
    }

    public void setRetainedAdditionalPhotoUrls(List<String> retainedAdditionalPhotoUrls) {
        this.retainedAdditionalPhotoUrls = retainedAdditionalPhotoUrls;
    }

    public Boolean getKeepUploadedVideo() {
        return keepUploadedVideo;
    }

    public void setKeepUploadedVideo(Boolean keepUploadedVideo) {
        this.keepUploadedVideo = keepUploadedVideo;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }
}
