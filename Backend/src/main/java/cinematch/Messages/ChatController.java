package cinematch.Messages;

import cinematch.Users.User;
import cinematch.Users.UserRepository;
import cinematch.Friends.Friendship;
import cinematch.Friends.FriendshipRepository;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/chats")
public class ChatController {

    private final UserRepository userRepo;
    private final FriendshipRepository friendshipRepo;
    private final ChatRepository chatRepo;
    private final MessageRepository msgRepo;

    public ChatController(UserRepository userRepo,
                          FriendshipRepository friendshipRepo,
                          ChatRepository chatRepo,
                          MessageRepository msgRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        this.chatRepo = chatRepo;
        this.msgRepo = msgRepo;
    }

    // READ all chats for a user
    @GetMapping("/user/{userId}")
    public List<Chat> getUserChats(@PathVariable Long userId) {
        User u = userRepo.findById(userId).orElseThrow();
        List<Friendship> fs = friendshipRepo.findAllByUsersContaining(u);

        List<Chat> chats = new ArrayList<>();

        for (Friendship f : fs) {
            Chat c = f.getChat();
            if (c == null) {
                c = new Chat();
                c.setFriendship(f);
                chatRepo.save(c);
                f.setChat(c);
                friendshipRepo.save(f);
            }
            chats.add(c);
        }

        return chats;
    }


    // READ one chat
    @GetMapping("/{chatId}")
    public Chat getChat(@PathVariable Long chatId) {
        return chatRepo.findById(chatId).orElseThrow();
    }

    // CREATE chat for friendship
    @PostMapping("/friendship/{friendshipId}")
    public Chat createChat(@PathVariable Long friendshipId) {
        Friendship f = friendshipRepo.findById(friendshipId).orElseThrow();
        Chat c = new Chat();
        c.setFriendship(f);
        return chatRepo.save(c);
    }

    // DELETE chat
    @DeleteMapping("/{chatId}")
    public void deleteChat(@PathVariable Long chatId) {
        chatRepo.deleteById(chatId);
    }

    // ----- messages -----

    // READ messages for chat
    @GetMapping("/{chatId}/messages")
    public List<Message> getMessages(@PathVariable Long chatId) {
        return msgRepo.findByChat_Id(chatId);
    }

    // CREATE message
    @PostMapping("/{chatId}/messages")
    public Message createMessage(@PathVariable Long chatId,
                                 @RequestParam String username,
                                 @RequestParam String content) {

        Chat c = chatRepo.findById(chatId).orElseThrow();
        Message m = new Message(username, content, c);
        return msgRepo.save(m);
    }

    // UPDATE message text
    @PutMapping("/messages/{messageId}")
    public Message updateMessage(@PathVariable Long messageId,
                                 @RequestParam String content) {

        Message m = msgRepo.findById(messageId).orElseThrow();
        m.setContent(content);
        return msgRepo.save(m);
    }

    // DELETE message
    @DeleteMapping("/messages/{messageId}")
    public void deleteMessage(@PathVariable Long messageId) {
        msgRepo.deleteById(messageId);
    }
}

