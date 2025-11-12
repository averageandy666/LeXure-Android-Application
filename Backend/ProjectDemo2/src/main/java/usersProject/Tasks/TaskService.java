package usersProject.Tasks;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    private final String success = "{\"message\":\"success\"}";
    private final String failure = "{\"message\":\"failure\"}";

    @Autowired
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task createTask(String description, String dueDate) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Task name cannot be empty.");
        }

        if (dueDate == null || dueDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Due date must be provided.");
        }

        Task task = new Task();
        task.setName(description);
        task.setDescription(description);
        task.setDueDate(LocalDateTime.parse(dueDate));

        return taskRepository.save(task);
    }

    public Optional<Task> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    public Iterable<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task updateTaskDueDate(Long id, String newDueDate) {
        Optional<Task> optionalTask = taskRepository.findById(id);

        if (optionalTask.isEmpty()) {
            throw new IllegalArgumentException("Task not found with ID: " + id);
        }

        Task task = optionalTask.get();
        task.setDueDate(LocalDateTime.parse(newDueDate));

        return taskRepository.save(task);
    }

    public Task updateTask(Long id, String taskName, String description, String dueDate) {
        Optional<Task> optionalTask = taskRepository.findById(id);

        if (optionalTask.isEmpty()) {
            throw new IllegalArgumentException("Task not found with ID: " + id);
        }

        Task task = optionalTask.get();
        if (taskName != null && !taskName.trim().isEmpty()) {
            task.setName(taskName);
        }
        if (description != null && !description.trim().isEmpty()) {
            task.setDescription(description);
        }
        if (dueDate != null && !dueDate.trim().isEmpty()) {
            task.setDueDate(LocalDateTime.parse(dueDate));
        }

        return taskRepository.save(task);
    }

    public void deleteTask(Long id) {
        Optional<Task> optionalTask = taskRepository.findById(id);
        if (optionalTask.isPresent()) {
            taskRepository.delete(optionalTask.get());
        } else {
            throw new IllegalArgumentException("Task not found with ID: " + id);
        }
    }

}
