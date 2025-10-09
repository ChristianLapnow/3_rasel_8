package cinematch.Friends;

import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class FriendRequestCreation {
    private int friendshipId;
    private int senderId;
    private int recipientId;
}
