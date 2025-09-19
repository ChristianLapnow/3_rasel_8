package coms309.addphoto;

import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import coms309.services.PhotoStorage;

/**
 * Add photo controller
 *
 * @author Trevor Braico
 */

@RestController
class AddPhotoController {

    @PostMapping("/addphoto/{filename}")
    public String addphoto(@PathVariable String filename, @RequestBody byte[] photo) {
        if (!filename.endsWith(".jpg")) {
            throw new RuntimeException("Sorry! The application only supports .jpg files!");
        }

        Path tempDir = PhotoStorage.getTempDir();
        Path imagePath = tempDir.resolve(filename);

        try 
        {
            OutputStream out = Files.newOutputStream(imagePath);
            out.write(photo);
            return "Successfully stored photo: " + filename + " !";
        }
        catch (IOException e)
        {
            throw new RuntimeException("error: failed to store image on the server"); }
    }
}
