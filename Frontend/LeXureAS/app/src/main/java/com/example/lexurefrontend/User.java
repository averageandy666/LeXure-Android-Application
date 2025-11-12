package com.example.lexurefrontend;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private int id;
    private String firstname;
    private String lastname;
    private String username;
    private String email;
    private String role;
    private List<Post> posts;
    private List<AppNotification> notifications;
    private List<Course> courses;
    private String profilePicture;
    private String profileBanner;
}
