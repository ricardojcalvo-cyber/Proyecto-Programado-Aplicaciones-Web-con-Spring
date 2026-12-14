package teccr.comidasrapidas.repository;
import org.springframework.data.repository.ListCrudRepository; import org.springframework.stereotype.Repository;
import teccr.comidasrapidas.data.User; import java.util.*;
@Repository public interface UserRepository extends ListCrudRepository<User,Long> { Optional<User> findByUsername(String username); }
