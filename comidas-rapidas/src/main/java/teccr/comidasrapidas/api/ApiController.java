package teccr.comidasrapidas.api;
import org.springframework.web.bind.annotation.*; import org.springframework.http.HttpStatus;
import jakarta.validation.Valid; import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.util.List;
import teccr.comidasrapidas.data.*; import teccr.comidasrapidas.service.*;
@RestController @RequestMapping("/api") public class ApiController {
  public record NewTask(@NotBlank String username, @NotBlank @Size(max=200) String description){}
  public record NewSupply(@NotBlank @Size(max=80) String name, @NotBlank @Size(max=20) String unit,
    @NotNull @PositiveOrZero BigDecimal stock, @NotNull @PositiveOrZero BigDecimal minStock, @NotBlank @Size(max=150) String usedIn){}
  public record Move(@NotNull BigDecimal amount){}
  private final TaskService tasks; private final SupplyService supplies;
  public ApiController(TaskService t, SupplyService s){ tasks=t; supplies=s; }
  @GetMapping("/tasks") List<Task> tasks(){ return tasks.all(); }
  @PostMapping("/tasks") @ResponseStatus(HttpStatus.CREATED) Task create(@Valid @RequestBody NewTask b){ return tasks.create(b.username(),b.description()); }
  @PatchMapping("/tasks/{id}/advance") Task advance(@PathVariable Long id){ return tasks.advance(id,null); }
  @GetMapping("/supplies") List<Supply> supplies(){ return supplies.all(); }
  @PostMapping("/supplies") @ResponseStatus(HttpStatus.CREATED) Supply add(@Valid @RequestBody NewSupply b){
    return supplies.create(b.name(),b.unit(),b.stock(),b.minStock(),b.usedIn()); }
  @PatchMapping("/supplies/{id}/stock") Supply move(@PathVariable Long id,@Valid @RequestBody Move b){ return supplies.move(id,b.amount()); }
}
