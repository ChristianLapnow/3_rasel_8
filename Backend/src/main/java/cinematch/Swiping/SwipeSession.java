package cinematch.Swiping;

import cinematch.Friends.Friendship;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Entity
@NoArgsConstructor
@Getter
@Setter
public class SwipeSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "friendship_id", nullable = false, unique = true)
    private Friendship friendship;

    private boolean completed = false;

    //Needs its own constructor
    public SwipeSession(Friendship friendship, boolean completed) {
        this.friendship = friendship;
        this.completed = completed;
    }
}
