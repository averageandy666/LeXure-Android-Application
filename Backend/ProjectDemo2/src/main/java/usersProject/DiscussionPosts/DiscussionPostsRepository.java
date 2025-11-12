package usersProject.DiscussionPosts;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import usersProject.Users.User;

/**
 * 
 * @author Chris Hausner
 * 
 */ 

public interface DiscussionPostsRepository extends JpaRepository<DiscussionPosts, Long> {
    DiscussionPosts findById(int id);

    DiscussionPosts findByTimestamp(String timestamp);

    @Transactional
    void deleteById(int id);
}