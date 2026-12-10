package com.epam.microservices.resource.service;

import com.epam.microservices.resource.entity.Resource;
import com.epam.microservices.resource.repository.ResourceRepository;
import org.apache.tika.metadata.Metadata;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;
    private final Mp3MetadataExtractor metadataExtractor;
    private final SongMetadataMapper metadataMapper;
    private final SongServiceClient songServiceClient;

    public ResourceService(
            ResourceRepository resourceRepository,
            Mp3MetadataExtractor metadataExtractor,
            SongMetadataMapper metadataMapper,
            SongServiceClient songServiceClient) {

        this.resourceRepository = resourceRepository;
        this.metadataExtractor = metadataExtractor;
        this.metadataMapper = metadataMapper;
        this.songServiceClient = songServiceClient;
    }

    /**
     * Transactional so that the resource is not kept when its metadata cannot be saved.
     */
    @Transactional
    public Integer saveResource(byte[] data) {
        Metadata metadata = metadataExtractor.extract(data);

        Resource resource = resourceRepository.save(new Resource(data));

        songServiceClient.createSong(metadataMapper.toDto(resource.getId(), metadata));

        return resource.getId();
    }

    @Transactional(readOnly = true)
    public byte[] getResource(String rawId) {
        int id = IdParser.parseId(rawId);

        return resourceRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Resource with ID=" + id + " not found"
                ))
                .getData();
    }

    @Transactional
    public List<Integer> deleteResources(String csvIds) {
        List<Resource> resources = resourceRepository.findAllById(IdParser.parseCsv(csvIds));

        List<Integer> deletedIds = resources.stream()
                .map(Resource::getId)
                .toList();

        if (!deletedIds.isEmpty()) {
            songServiceClient.deleteSongs(deletedIds);
            resourceRepository.deleteAll(resources);
        }

        return deletedIds;
    }
}
