package cinematch.Messages;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 
 * @author Akshat Valse
 * 
 */

public interface ChatRepository extends JpaRepository<Chat, Long> {
    Chat findByFriendshipId(Long id);
}

