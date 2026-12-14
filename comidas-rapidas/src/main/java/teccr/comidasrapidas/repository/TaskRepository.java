package teccr.comidasrapidas.repository;
import org.springframework.data.repository.ListCrudRepository; import org.springframework.stereotype.Repository;
import teccr.comidasrapidas.data.Task; import java.util.*;
@Repository public interface TaskRepository extends ListCrudRepository<Task,Long> { List<Task> findByUserId(Long userId); }
