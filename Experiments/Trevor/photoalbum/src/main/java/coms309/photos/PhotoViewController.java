package coms309.photos;

import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Stream;

import org.springframework.web.bind.annotation.*;

import coms309.services.PhotoStorage;

@RestController
public class PhotoViewController
{

    String imageElement(String srcPath) {
        return "<img src=\"" + srcPath + "\">";
    }

    @GetMapping("/photos/view/{filename}")
    public String viewFile(@PathVariable String filename)
    {
        return imageElement("/rawphoto/" + filename);
    }
}

