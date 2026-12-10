package com.epam.microservices.song.service;

import com.epam.microservices.song.dto.SongRequestDto;
import com.epam.microservices.song.dto.SongResponseDto;
import com.epam.microservices.song.entity.Song;
import com.epam.microservices.song.repository.SongRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class SongService {

    private final SongRepository songRepository;

    public SongService(SongRepository songRepository) {
        this.songRepository = songRepository;
    }

    public Integer createSong(SongRequestDto dto) {
        if (songRepository.existsById(dto.getId())) {
            throw new IllegalStateException(
                    "Metadata for resource ID=" + dto.getId() + " already exists"
            );
        }

        Song song = new Song(
                dto.getId(),
                dto.getName(),
                dto.getArtist(),
                dto.getAlbum(),
                dto.getDuration(),
                dto.getYear()
        );

        return songRepository.save(song).getId();
    }

    public SongResponseDto getSong(String rawId) {
        int id = IdParser.parseId(rawId);

        Song song = songRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Song metadata for ID=" + id + " not found"
                ));

        return new SongResponseDto(
                song.getId(),
                song.getName(),
                song.getArtist(),
                song.getAlbum(),
                song.getDuration(),
                song.getYear()
        );
    }

    public List<Integer> deleteSongs(String csvIds) {
        List<Integer> existingIds = songRepository.findAllById(IdParser.parseCsv(csvIds))
                .stream()
                .map(Song::getId)
                .toList();

        songRepository.deleteAllById(existingIds);

        return existingIds;
    }
}
