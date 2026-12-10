package com.epam.microservices.resource.service;

import com.epam.microservices.resource.dto.ErrorResponseDto;
import com.epam.microservices.resource.dto.SongMetadataDto;
import com.epam.microservices.resource.exception.InvalidSongMetadataException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class SongServiceClient {

    private final RestClient restClient;

    public SongServiceClient(
            RestClient.Builder builder,
            @Value("${song-service.url}") String songServiceUrl) {

        this.restClient = builder
                .baseUrl(songServiceUrl)
                .build();
    }

    public void createSong(SongMetadataDto songMetadata) {
        try {
            restClient.post()
                    .uri("/songs")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(songMetadata)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.BadRequest exception) {
            ErrorResponseDto error = exception.getResponseBodyAs(ErrorResponseDto.class);
            throw new InvalidSongMetadataException(error == null ? null : error.details());
        }
    }

    public void deleteSongs(List<Integer> ids) {
        String idsParameter = ids.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        restClient.delete()
                .uri(uriBuilder -> uriBuilder
                        .path("/songs")
                        .queryParam("id", idsParameter)
                        .build())
                .retrieve()
                .toBodilessEntity();
    }
}
