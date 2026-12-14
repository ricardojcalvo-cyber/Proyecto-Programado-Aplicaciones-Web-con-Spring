package teccr.comidasrapidas.data;
import org.springframework.data.annotation.Id; import org.springframework.data.relational.core.mapping.Table;
import java.math.BigDecimal;
@Table("supplies") public record Supply(@Id Long id, String name, String unit, BigDecimal stock, BigDecimal minStock, String usedIn) {
  public boolean low(){ return stock.compareTo(minStock) <= 0; } }
