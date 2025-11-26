package com.melodix.artist_service.Mapper;

import com.melodix.artist_service.DTO.SpotifyArtistDto;
import com.melodix.artist_service.entite.Artist;
import org.springframework.stereotype.Component;

@Component
public class ArtistMapper {

    public Artist fromSpotifyDto(SpotifyArtistDto dto) {
        return Artist.builder()
                .spotifyId(dto.getId())
                .name(dto.getName())
                .imageUrl(dto.getImageUrl()) // SpotifyArtistDto.getImageUrl() renvoie déjà la première image
                .popularity(dto.getPopularity())
                .build();
    }

    public SpotifyArtistDto toSpotifyDto(Artist artist) {
        SpotifyArtistDto dto = new SpotifyArtistDto();
        dto.setId(artist.getSpotifyId());
        dto.setName(artist.getName());
        dto.setPopularity(artist.getPopularity());

        // Transformer l'image en liste pour correspondre au DTO Spotify
        if (artist.getImageUrl() != null) {
            SpotifyArtistDto.Image image = new SpotifyArtistDto.Image();
            image.setUrl(artist.getImageUrl());
            dto.setImages(java.util.List.of(image));
        }

        return dto;
    }
}
