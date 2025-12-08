package cinematch;

import cinematch.Users.*;
import cinematch.Friends.*;

import org.junit.Before;
import org.junit.Test;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TrevorSystemTest {

    @Mock
    private UserRepository UserRepository;

    @Mock
    private FriendshipRepository FriendshipRepository;

    @Mock
    private FriendRequestRepository FriendRequestRepository;

    @InjectMocks
    private FriendRequestController controller;

    @Test
    public void createFriendRequest_whenSenderEqualsRecipient_shouldThrowException() {
        // Setup
        User user = new User(); // Assume User is properly set up with necessary attributes
        Friendship friendship = new Friendship(); // Assume Friendship is properly set up
        
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            new FriendRequest(friendship, user, user); // Self-request should throw an exception
        });

        // Verify
        assertEquals("cannot create a FriendRequest where the sender is the same as the reciever", thrown.getMessage());

    }
    
    @Test
    public void createFriendRequest_whenSenderAndRecipientAreValid_shouldCreateFriendRequest() {
        FriendRequestCreation creation = new FriendRequestCreation(1, 2, -1); // Assume 1 and 2 are valid user IDs
        User sender = new User(); // Mock or create User objects as needed
        User recipient = new User();
        Friendship friendship = new Friendship(); // Mock or create Friendship object if necessary

        when(UserRepository.findById(1)).thenReturn(sender);
        when(UserRepository.findById(2)).thenReturn(recipient);
        
        FriendRequest request = controller.createFriendRequest(creation);

        assertNotNull(request);
        assertEquals(sender, request.getSender());
        assertEquals(recipient, request.getRecipient());
    }

    @Test
    public void createFriendRequest_whenSenderNotFound_shouldThrowException() {
        FriendRequestCreation creation = new FriendRequestCreation(-1, 2, -1);

        when(UserRepository.findById(-1)).thenReturn(null);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            controller.createFriendRequest(creation);
        });

        assertEquals("Could not find valid sender for FriendRequest - user of id: -1 not found", thrown.getMessage());
    }

    @Test
    public void createFriendRequest_whenRecipientNotFound_shouldThrowException() {
        FriendRequestCreation creation = new FriendRequestCreation(1, -1, -1);
        User sender = new User();

        when(UserRepository.findById(1)).thenReturn(sender);
        when(UserRepository.findById(-1)).thenReturn(null);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            controller.createFriendRequest(creation);
        });

        assertEquals("Could not find valid recipient for FriendRequest - user of id: -1 not found", thrown.getMessage());
    }

    @Test
    public void createFriendRequest_whenFriendshipNotFound_shouldThrowException() {
        FriendRequestCreation creation = new FriendRequestCreation(1, 2, 3);
        User sender = new User();
        User recipient = new User();

        when(UserRepository.findById(1)).thenReturn(sender);
        when(UserRepository.findById(2)).thenReturn(recipient);
        when(FriendshipRepository.findById(3)).thenReturn(null);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            controller.createFriendRequest(creation);
        });

        assertEquals("Could not find valid Friendship entity when creating FriendRequest. Could not find Friendship of id: 3", thrown.getMessage());
    }

    @Test
    public void listFriendRequestsRecieved_whenUserExists_shouldReturnFriendRequests() {
        int userId = 1;
        User user = new User(); // Assume it's populated with FriendRequests
        List<FriendRequest> requests = List.of(new FriendRequest(), new FriendRequest());

        when(UserRepository.findById(userId)).thenReturn(user);
        when(user.getRecievedFriendRequests()
                .stream()
                .collect(Collectors.toList())).thenReturn(requests);

        List<FriendRequest> result = controller.listFriendRequestsRecieved(userId);

        assertEquals(2, result.size());
    }

    @Test
    public void listFriendRequestsRecieved_whenUserNotFound_shouldThrowException() {
        int userId = -1;

        when(UserRepository.findById(userId)).thenReturn(null);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            controller.listFriendRequestsRecieved(userId);
        });

        assertEquals("User not found", thrown.getMessage()); // Customize error message as needed
    }

    @Test
    public void listFriendRequestsSent_whenUserExists_shouldReturnFriendRequests() {
        int userId = 1;
        User user = new User(); // Assume populated with FriendRequests
        List<FriendRequest> requests = List.of(new FriendRequest(), new FriendRequest());
        
        when(UserRepository.findById(userId)).thenReturn(user);

        when(user.getSentFriendRequests()
                .stream()
                .collect(Collectors.toList())).thenReturn(requests);

        List<FriendRequest> result = controller.listFriendRequestsSent(userId);

        assertEquals(2, result.size());
    }

    @Test
    public void listFriendRequestsSent_whenUserNotFound_shouldThrowException() {
        int userId = -1;

        when(UserRepository.findById(userId)).thenReturn(null);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            controller.listFriendRequestsSent(userId);
        });

        assertEquals("User not found", thrown.getMessage()); // Customize error message as needed
    }

    @Test
    public void deleteFriendRequest_whenFriendRequestExists_shouldDeleteRequest() {
        long requestId = 1;
        
        when(FriendRequestRepository.findById(requestId)).thenReturn(Optional.of(new FriendRequest()));

        String result = controller.deleteFriendRequest(requestId);

        assertEquals("{\"message\":\"success\"}", result);
    }
}
