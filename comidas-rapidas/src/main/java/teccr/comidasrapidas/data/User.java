package teccr.comidasrapidas.data;
import org.springframework.data.annotation.Id; import org.springframework.data.relational.core.mapping.Table;
@Table("users") public record User(@Id Long id, String username, String password, Type type) {
  public enum Type { ADMIN, EMPLEADO } }
