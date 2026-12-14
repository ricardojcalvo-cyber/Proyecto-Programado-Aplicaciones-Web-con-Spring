package teccr.comidasrapidas.data;
import org.springframework.data.annotation.Id; import org.springframework.data.relational.core.mapping.Table;
@Table("tasks") public record Task(@Id Long id, Long userId, String description, Status status) {
  public enum Status { PENDING, INPROGRESS, DONE } }
