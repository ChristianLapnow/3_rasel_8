package coms309.people;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/*
 * Defines the structure of a body request to update the first name only of any person
 */
@Getter
@Setter
@NoArgsConstructor
public class FirstNameUpdate {

    private String oldFirstName;

    private String newFirstName;

    public FirstNameUpdate(String oldFirstName, String newFirstName){
        this.oldFirstName = oldFirstName;
        this.newFirstName = newFirstName;
    }


    // Comments in 'People' class definition says that the getters and setters
    // are redundant, but when I remove them here, I get 'symbol not found' errros
    // (since the compiler cannoct find definitions for the referenced member functions)
    
    public String getOldFirstName() {
        return this.oldFirstName;
    }

    public String getNewFirstName() {
        return this.newFirstName;
    }

    @Override
    public String toString() {
        return "updating " + oldFirstName + " to " + newFirstName;
    }
}
