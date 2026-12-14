package teccr.comidasrapidas.controller;
import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes; import org.springframework.web.server.ResponseStatusException;
import teccr.comidasrapidas.data.User; import teccr.comidasrapidas.service.*;
import java.security.Principal; import java.math.BigDecimal; import java.util.stream.Collectors;
@Controller public class HomeController {
  private final TaskService tasks; private final SupplyService supplies;
  public HomeController(TaskService t, SupplyService s){ tasks=t; supplies=s; }
  @GetMapping("/") String home(Principal p, Model m){
    User u = tasks.user(p.getName()); boolean admin = u.type()==User.Type.ADMIN;
    m.addAttribute("user",u); m.addAttribute("admin",admin);
    m.addAttribute("tasks", admin ? tasks.all() : tasks.of(u));
    m.addAttribute("users", tasks.users());
    m.addAttribute("names", tasks.users().stream().collect(Collectors.toMap(User::id,User::username)));
    m.addAttribute("supplies", supplies.all()); return "home"; }
  @PostMapping("/tasks/advance") String advance(@RequestParam Long taskId, Principal p, RedirectAttributes r){
    return run(r, () -> tasks.advance(taskId,p.getName())); }
  @PostMapping("/admin/tasks") String task(@RequestParam String username,@RequestParam String description,RedirectAttributes r){
    return run(r, () -> tasks.create(username,description)); }
  @PostMapping("/admin/supplies") String supply(@RequestParam String name,@RequestParam String unit,@RequestParam BigDecimal stock,
      @RequestParam BigDecimal minStock,@RequestParam String usedIn,RedirectAttributes r){
    return run(r, () -> { if(name.isBlank() || stock.signum()<0 || minStock.signum()<0)
        throw new ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,"Datos inválidos");
      supplies.create(name,unit,stock,minStock,usedIn); }); }
  @PostMapping("/supplies/move") String move(@RequestParam Long id,@RequestParam BigDecimal amount,Principal p,RedirectAttributes r){
    return run(r, () -> { if(amount.signum()>0 && tasks.user(p.getName()).type()!=User.Type.ADMIN)
        throw new ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"Solo el administrador ingresa inventario");
      supplies.move(id,amount); }); }
  private String run(RedirectAttributes r, Runnable action){
    try { action.run(); } catch(ResponseStatusException e){ r.addFlashAttribute("error",e.getReason()); }
    return "redirect:/"; }
}
