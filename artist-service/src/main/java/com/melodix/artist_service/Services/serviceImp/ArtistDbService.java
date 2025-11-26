package com.melodix.artist_service.Services.serviceImp;

import com.melodix.artist_service.Services.service.SpotifyService;
import com.melodix.artist_service.entite.Artist;
import com.melodix.artist_service.repository.ArtistRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
@Service
public class ArtistDbService {

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private SpotifyService spotifyService; // ton service qui appelle Spotify

    // Méthode pour mapper Spotify JSON en entité Artist
    public Artist mapToArtistEntity(Map<String, Object> spotifyData) {
        Artist artist = new Artist();
        artist.setSpotifyId((String) spotifyData.get("spotifyId"));
        artist.setName((String) spotifyData.get("name"));
        artist.setImageUrl((String) spotifyData.get("imageUrl")); // optionnel, tu peux récupérer l'image depuis Spotify si null
        artist.setPopularity((Integer) spotifyData.get("popularity"));
        return artist;
    }

    // Méthode pour sauvegarder un artiste en vérifiant les doublons
    public Artist saveArtist(Artist artist) {
        Optional<Artist> existing = artistRepository.findBySpotifyId(artist.getSpotifyId());
        if (existing.isPresent()) {
            return existing.get();
        }
        return artistRepository.save(artist);
    }

    // Exemple : remplir la base avec des artistes Spotify
    public void enrichDatabase(String query) {
        List<Artist> spotifyArtists = spotifyService.searchArtists(query);

        for (Artist artist : spotifyArtists) {
            saveArtist(artist); // pas besoin de mapToArtistEntity
        }
    }

}
