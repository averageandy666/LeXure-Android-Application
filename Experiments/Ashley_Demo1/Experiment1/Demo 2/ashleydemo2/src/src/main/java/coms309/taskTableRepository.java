package src.main.java.coms309;

import org.springframework.data.repository.CrudRepository;

// CRUD refers Create, Read, Update, Delete

public interface taskTableRepository extends CrudRepository<taskTable, Integer> {

}
