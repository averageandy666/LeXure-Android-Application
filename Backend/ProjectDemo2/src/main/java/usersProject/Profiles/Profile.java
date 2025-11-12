package usersProject.Profiles;

import jakarta.persistence.*;
import usersProject.Tasks.Task;
import usersProject.Users.User;

import java.awt.*;
import java.util.*;

/**
 *
 *
 * @author Ashley Beagle
 *
 */
@Entity
@Table(name = "Profile")
public class Profile {
    /*
     * The annotation @ID marks the field below as the primary key for the table created by springboot
     * The @GeneratedValue generates a value if not already present, The strategy in this case is to start from 1 and increment for each table
     */

    @GeneratedValue(strategy = GenerationType.IDENTITY)

    @Id
    @Column(name = "profile_id")
    private int id;

    @Column(name = "name")
    private String name;

    @Column(name = "bio")
    private String bio;

    @Column(name = "days")
    private String attending;

    private Image profilePic;

    private Image profileBanner;

    @OneToOne(mappedBy = "userProfile", cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id")
    private User userProfile;

    //(orphanRemoval = true)

    /*
     * @OneToOne creates a relation between the current entity/table(Laptop) with the entity/table defined below it(User)
     * cascade is responsible propagating all changes, even to children of the class Eg: changes made to laptop within a user object will be reflected
     * in the database (more info : https://www.baeldung.com/jpa-cascade-types)
     * @JoinColumn defines the ownership of the foreign key i.e. the user table will have a field called laptop_id
     */
    //@OneToOne(cascade = CascadeType.ALL)
    //@JoinColumn(name = "laptop_id")
    //private Laptop laptop;

    public Profile(String bio, String attending) {
        this.bio = bio;
        this.attending = attending;
    }

    public Profile() {}

    // =============================== Getters and Setters for each field ================================== //

    public int getId(){
        return id;
    }

    public void setId(int id){
        this.id = id;
    }

    public String getName(){
        return name;
    }

    public void setName(String name){
        this.name = name;
    }

    public User getUser(){
        return userProfile;
    }

    public void setUser(User userProfile){
        this.userProfile = userProfile;
    }

    public String getBio(){
        return bio;
    }

    public void setBio(String name){
        this.bio = name;
    }

    public String getAttending(){
        return attending;
    }

    public void setAttending(String attending){
        this.attending = attending;
    }

    public Image getProfilePic(){
        return profilePic;
    }

    public void setProfilePic(Image profilePic){
        this.profilePic = profilePic;
    }

    public Image getProfileBanner(){
        return profileBanner;
    }

    public void setProfileBanner(Image profileBanner){
        this.profileBanner = profileBanner;
    }

    public void setUserProfile(User userProfile) {
        if(this.userProfile == userProfile){
            return;
        }
        this.userProfile = userProfile;

        if(userProfile != null){
            userProfile.setProfile(this);
        }
    }

    public User getUserProfile(){
        return userProfile;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        usersProject.Courses.Course other = (usersProject.Courses.Course) obj;
        if(id != other.getId()){
            return false;
        }
        return true;
    }
}


