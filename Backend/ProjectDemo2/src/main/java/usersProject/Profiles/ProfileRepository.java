package usersProject.Profiles;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import usersProject.Users.User;

public interface ProfileRepository extends JpaRepository<Profile, Long>{
    Profile findById(int id);
    Profile findByEmail(String email);

    @Transactional
    void deleteById(int id);
}
