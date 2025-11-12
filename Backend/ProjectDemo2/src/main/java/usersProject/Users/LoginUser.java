package usersProject.Users;

import jakarta.persistence.Entity;


public class LoginUser {
    String email;
    String password;

    public LoginUser(String email, String password){
        this.email = email;
        this.password = password;
    }

    public String getEmail(){
        return email;
    }

    public void setEmail(String email){
        this.email = email;
    }

    public String getPassword(){
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
