package com.melodix.artist_service.Services.serviceImp;

import com.melodix.artist_service.DTO.SpotifyArtistDto;
import com.melodix.artist_service.Exceptions.ArtistNotFoundException;
import com.melodix.artist_service.Mapper.ArtistMapper;
import com.melodix.artist_service.Services.service.SpotifyService;
import com.melodix.artist_service.entite.Artist;
import com.melodix.artist_service.repository.ArtistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpotifyServiceImpl implements SpotifyService {

    private final RestTemplate restTemplate;
    private final ArtistMapper artistMapper;
    private final ArtistRepository artistRepository;
    private final SpotifyAuthService spotifyAuthService;


    private final String SPOTIFY_API_BASE = "https://api.spotify.com/v1";

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(spotifyAuthService.getAccessToken());
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    @Override
    public Artist getArtistBySpotifyId(String spotifyId) {
        String url = SPOTIFY_API_BASE + "/artists/" + spotifyId;
        HttpEntity<Void> entity = new HttpEntity<>(buildHeaders());

        ResponseEntity<SpotifyArtistDto> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, SpotifyArtistDto.class
        );

        SpotifyArtistDto dto = response.getBody();
        if (dto == null) {
            throw new ArtistNotFoundException("Artiste Spotify non trouvé: " + spotifyId);
        }

        // Vérifie si l'artiste existe déjà
        Artist artist = artistRepository.findBySpotifyId(dto.getId())
                .orElse(artistMapper.fromSpotifyDto(dto));

        return artistRepository.save(artist);
    }

    @Override
    public List<Artist> searchArtists(String keyword) {
        String url = SPOTIFY_API_BASE + "/search?q=" + keyword + "&type=artist";
        HttpEntity<Void> entity = new HttpEntity<>(buildHeaders());

        ResponseEntity<SpotifySearchResponse> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, SpotifySearchResponse.class
        );

        List<SpotifyArtistDto> dtos = response.getBody().getArtists().getItems();

        return dtos.stream()
                .map(dto -> artistRepository.findBySpotifyId(dto.getId())
                        .orElse(artistMapper.fromSpotifyDto(dto)))
                .map(artistRepository::save)
                .collect(Collectors.toList());
    }

    // Exemple de tâche planifiée pour récupérer des artistes toutes les heures
    @Scheduled(cron = "0 0 * * * ?")
    public void fetchTopArtists() {
        List<String> topArtistsSpotifyIds = List.of("1Xyo4u8uXC1ZmMpatF05PJ", "66CXWjxzNUsdJxJ2JdwvnR");
        topArtistsSpotifyIds.forEach(id -> {
            try {
                Artist artist = getArtistBySpotifyId(id);
                log.info("Artiste {} importé avec succès", artist.getName());
            } catch (Exception e) {
                log.error("Erreur lors de l'import de l'artiste {}: {}", id, e.getMessage());
            }
        });
    }

    // Classe interne pour gérer la structure de réponse Spotify Search
    private static class SpotifySearchResponse {
        private Artists artists;

        public Artists getArtists() { return artists; }
        public void setArtists(Artists artists) { this.artists = artists; }

        static class Artists {
            private List<SpotifyArtistDto> items;
            public List<SpotifyArtistDto> getItems() { return items; }
            public void setItems(List<SpotifyArtistDto> items) { this.items = items; }
        }
    }
}

