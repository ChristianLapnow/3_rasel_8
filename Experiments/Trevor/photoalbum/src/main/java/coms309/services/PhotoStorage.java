package coms309.services;

import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;

@Service
public class PhotoStorage
{

    static Path tempDir;

    static public Path getTempDir()
    {
        if (tempDir == null)
        {
            try
            {
                tempDir = Files.createTempDirectory("photo-storage-");
            } catch (IOException e)
            {
                throw new RuntimeException("error: could not allocate a temporary directory on the backend");
            }
        }

        return tempDir;
    }
}
