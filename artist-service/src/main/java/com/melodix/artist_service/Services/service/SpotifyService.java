package com.melodix.artist_service.Services.service;


import com.melodix.artist_service.entite.Artist;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public interface SpotifyService {
    Artist getArtistBySpotifyId(String spotifyId);
    List<Artist> searchArtists(String keyword);
}