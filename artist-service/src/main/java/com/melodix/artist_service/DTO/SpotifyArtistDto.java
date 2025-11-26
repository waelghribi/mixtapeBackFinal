package com.melodix.artist_service.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SpotifyArtistDto {
    private String id;
    private String name;
    private Integer popularity;
    private List<Image> images;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Image {
        private String url;
        private int height;
        private int width;
    }

    public String getImageUrl() {
        if (images != null && !images.isEmpty()) {
            return images.get(0).getUrl(); // prend la première image
        }
        return null;
    }
}
