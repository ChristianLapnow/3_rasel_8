package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
class WelcomeController {

    @GetMapping("/")
    public String welcome() {
        return "Hello and welcome to COMS 3090! Did you know cats have 32 muscles in their ear?";
    }
    
    @GetMapping("/{name}/{sec}/{majors}")
    public String welcome(@PathVariable String name, @PathVariable String sec, @PathVariable String majors) {
        return "Hello and welcome to COMS 3090: " + name +" you are in section " + sec + " and majoring in " + majors;
    }
}
