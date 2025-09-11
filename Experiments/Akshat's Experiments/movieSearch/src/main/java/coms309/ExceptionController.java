package coms309;

/**
 * Controller used to showcase what happens when an exception is thrown, Reference to Jurassic Park
 *
 * @author Akshat Sachin Valse
 */

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ExceptionController {

    @RequestMapping(method = RequestMethod.GET, path = "/oops")
    public String triggerException() {
        throw new RuntimeException("Ah ah ah! You didn't say the magic word");
    }

}
