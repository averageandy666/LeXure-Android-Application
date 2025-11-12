package usersProject.Courses;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface CourseRepository extends JpaRepository<usersProject.Courses.Course, Long>{

    Course findById(int id);
    Course findByName(String name);

    @Transactional
    void deleteById(int id);
    @Transactional
    void deleteByName(String name);
}