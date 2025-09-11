package coms309.people;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Provides the Definition/Structure for the people row
 *
 * @author Akshat Sachin Valse
 */
@Getter // Lombok Shortcut for generating getter methods (Matches variable names set ie firstName -> getFirstName)
@Setter // Similarly for setters as well

@AllArgsConstructor // Switched to this instead to save code
public class Movie {

    private String movieName;

    private String genre;

    private String rating;

    private String director;

    private String year;

    @Override
    public String toString() {
        return movieName + " "
               + genre + " "
               + rating + " "
               + director + " "
                + year;
    }
}
