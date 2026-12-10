package com.epam.microservices.resource.controller;

import com.epam.microservices.resource.service.ResourceService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/resources")
public class ResourceController {

    private static final String AUDIO_MPEG = "audio/mpeg";

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @PostMapping(consumes = AUDIO_MPEG)
    public ResponseEntity<Map<String, Integer>> uploadResource(@RequestBody byte[] data) {
        return ResponseEntity.ok(Map.of("id", resourceService.saveResource(data)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> getResource(@PathVariable String id) {
        byte[] data = resourceService.getResource(id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(AUDIO_MPEG))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"resource-" + id + ".mp3\""
                )
                .body(data);
    }

    @DeleteMapping
    public ResponseEntity<Map<String, List<Integer>>> deleteResources(@RequestParam String id) {
        return ResponseEntity.ok(Map.of("ids", resourceService.deleteResources(id)));
    }
}
