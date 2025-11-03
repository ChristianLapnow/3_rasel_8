package cinematch.Users;

import cinematch.Users.User;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonIgnore;

@AllArgsConstructor
@NoArgsConstructor
class SetAvatarUrlRequest
{
    public User user;
    public String newAvatarUrl;
}
