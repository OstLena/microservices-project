package com.epam.microservices.resource.service;

import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.metadata.XMPDM;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@Component
public class Mp3MetadataExtractor {

    public Metadata extract(byte[] data) {
        Metadata metadata = new Metadata();

        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(data)) {
            new AutoDetectParser().parse(
                    inputStream,
                    new BodyContentHandler(-1),
                    metadata,
                    new ParseContext()
            );
        } catch (IOException | TikaException | SAXException exception) {
            throw new IllegalArgumentException("Invalid MP3 file", exception);
        }

        String contentType = metadata.get(Metadata.CONTENT_TYPE);
        if (contentType == null || !contentType.startsWith("audio/mpeg")) {
            throw new IllegalArgumentException("Invalid MP3 file");
        }

        return metadata;
    }

    public String getTitle(Metadata metadata) {
        return metadata.get(TikaCoreProperties.TITLE);
    }

    public String getArtist(Metadata metadata) {
        return metadata.get(XMPDM.ARTIST);
    }

    public String getAlbum(Metadata metadata) {
        return metadata.get(XMPDM.ALBUM);
    }

    public String getDuration(Metadata metadata) {
        String durationValue = metadata.get(XMPDM.DURATION);

        if (durationValue == null) {
            throw new IllegalArgumentException(
                    "MP3 duration metadata is missing"
            );
        }

        long totalSeconds = Math.round(Double.parseDouble(durationValue));

        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        return String.format("%02d:%02d", minutes, seconds);
    }

    public String getYear(Metadata metadata) {
        return metadata.get(XMPDM.RELEASE_DATE);
    }
}
