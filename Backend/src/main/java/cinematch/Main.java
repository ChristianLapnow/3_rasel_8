package cinematch;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import cinematch.Laptops.Laptop;
import cinematch.Laptops.LaptopRepository;
import cinematch.Persons.Person;
import cinematch.Persons.PersonRepository;

/**
 * 
 * @author Trevor and Akshat
 * 
 */ 

@SpringBootApplication
class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

}
