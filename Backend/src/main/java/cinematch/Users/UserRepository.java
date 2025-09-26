package cinematch.Persons;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * 
 * @author Trevor
 * 
 */ 

public interface UserRepository extends JpaRepository<Person, Long> {
    
    User findById(int id);

    void deleteById(int id);

    User findByName(String name);
}
