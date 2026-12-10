package com.epam.microservices.resource.service;

import com.epam.microservices.resource.dto.SongMetadataDto;
import org.apache.tika.metadata.Metadata;
import org.springframework.stereotype.Component;

@Component
public class SongMetadataMapper {

    private final Mp3MetadataExtractor metadataExtractor;

    public SongMetadataMapper(Mp3MetadataExtractor metadataExtractor) {
        this.metadataExtractor = metadataExtractor;
    }

    public SongMetadataDto toDto(Integer id, Metadata metadata) {
        return new SongMetadataDto(
                id,
                metadataExtractor.getTitle(metadata),
                metadataExtractor.getArtist(metadata),
                metadataExtractor.getAlbum(metadata),
                metadataExtractor.getDuration(metadata),
                metadataExtractor.getYear(metadata)
        );
    }
}