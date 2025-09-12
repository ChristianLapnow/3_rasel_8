package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.stream.Stream;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;

import coms309.services.PhotoStorage;

/**
 * Welcome page controller for the Photo album
 *
 * @author Trevor Braico
 */

@RestController
class FrontPageController {

    String linkElement(String link) {
        return "<a href='" + link + "' >" + link + "</a>";
    }

    @GetMapping("/")
    public String welcome()
    {
        if (PhotoStorage.getTempDir() == null)
            throw new RuntimeException("error: no temp dir allocated to webserver");

        var wrapper = new Object(){ int count = 0; };
        StringBuilder output = new StringBuilder("Current photos:<br><br>");
        try (Stream<Path> stream = Files.list(PhotoStorage.getTempDir()))
        {
            stream.forEach(path -> {
                System.out.println("PATH: " + path);
                String filename = path.getFileName().toString();
                output.append(linkElement("photos/view/" + filename) + "<br>");
                wrapper.count++;
            });
        }
        catch (IOException e)
        {
            throw new RuntimeException("error: could not list currently stored photos");
        }

        if (wrapper.count == 0)
        {
            return """
                Welcome to the Photo Album! <br><br>
                To start, make a POST request to the addphoto/{filename} endpoint
                and put the image in the request body in binary format.
                """;
        } else
        {
            return output.toString();
        }
    }
}
