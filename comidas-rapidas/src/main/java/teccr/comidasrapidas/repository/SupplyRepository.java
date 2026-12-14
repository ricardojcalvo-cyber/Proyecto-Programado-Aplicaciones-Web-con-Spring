package teccr.comidasrapidas.repository;
import org.springframework.data.repository.ListCrudRepository; import org.springframework.stereotype.Repository;
import teccr.comidasrapidas.data.Supply; import java.util.*;
@Repository public interface SupplyRepository extends ListCrudRepository<Supply,Long> { boolean existsByName(String name); }
