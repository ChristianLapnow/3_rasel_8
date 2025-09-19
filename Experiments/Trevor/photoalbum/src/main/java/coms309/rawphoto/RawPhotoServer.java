package coms309.rawphoto;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import coms309.services.PhotoStorage;

@RestController
public class RawPhotoServer {

    @GetMapping("/rawphoto/{filename}")
    public ResponseEntity<Resource> serveRawFile(@PathVariable String filename) throws IOException
    {
        Path rawPhotoPath = PhotoStorage.getTempDir().resolve(filename).normalize();
        Resource resource;

        try
        {
            resource = new UrlResource(rawPhotoPath.toUri());
            if (!resource.exists())
                return ResponseEntity.notFound().build();

        } catch (MalformedURLException e)
        {
            return ResponseEntity.badRequest().build();
        }

        String contentType = Files.probeContentType(rawPhotoPath);

        if (contentType == null) 
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }
}

