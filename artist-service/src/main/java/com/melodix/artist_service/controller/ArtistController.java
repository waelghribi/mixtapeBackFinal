package com.melodix.artist_service.controller;

import com.melodix.artist_service.Services.service.SpotifyService;
import com.melodix.artist_service.Services.serviceImp.ArtistDbService;
import com.melodix.artist_service.entite.Artist;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/artists")
@RequiredArgsConstructor
public class ArtistController {

    private final SpotifyService spotifyService;

    @Autowired
    private ArtistDbService artistDbService;
    // Récupérer un artiste par son Spotify ID
    @GetMapping("/spotify/{id}")
    public Artist getArtistBySpotifyId(@PathVariable("id") String spotifyId) {
        return spotifyService.getArtistBySpotifyId(spotifyId);
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchArtists(@RequestParam(name = "q", required = false) String query) {
        if (query == null || query.isBlank()) {
            query = "a"; // valeur par défaut pour Spotify
        }
        try {
            return ResponseEntity.ok(spotifyService.searchArtists(query));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de la recherche Spotify : " + e.getMessage());
        }
    }

    @GetMapping("/fill")
    public ResponseEntity<String> fillDatabase(@RequestParam String query) {
        artistDbService.enrichDatabase(query);
        return ResponseEntity.ok("Base enrichie avec succès !");
    }
}
