package usersProject.Tasks;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import usersProject.Courses.Course;

import java.util.ArrayList;

public interface TaskRepository extends JpaRepository<Task, Long>{

    Task findById(int id);
    Task findByName(String name);
    Task findTask(Task task);
    Task findAllTasks(ArrayList<Task> tasks);

    @Transactional
    void deleteById(int id);
    @Transactional
    void deleteByName(String name);
    @Transactional
    void deleteAllTasks(ArrayList<Task> tasks);
}
