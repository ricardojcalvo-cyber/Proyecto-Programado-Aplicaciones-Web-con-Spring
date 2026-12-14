package teccr.comidasrapidas.service;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus; import org.springframework.web.server.ResponseStatusException;
import teccr.comidasrapidas.data.*; import teccr.comidasrapidas.repository.*; import java.util.*; import java.math.BigDecimal;
@Service @Transactional public class TaskService {
  private final TaskRepository tasks; private final UserRepository users;
  public TaskService(TaskRepository t, UserRepository u){ tasks=t; users=u; }
  public List<Task> all(){ return tasks.findAll(); }
  public List<Task> of(User u){ return tasks.findByUserId(u.id()); }
  public List<User> users(){ return users.findAll(); }
  public User user(String name){ return users.findByUsername(name).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Usuario no existe")); }
  public Task create(String username, String description){
    if(description==null || description.isBlank() || description.length()>200)
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Descripción obligatoria (máximo 200)");
    return tasks.save(new Task(null, user(username).id(), description.trim(), Task.Status.PENDING)); }
  /** who == null: llamada desde la API REST (sin seguridad) */
  public Task advance(Long id, String who){
    Task t = tasks.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Tarea no existe"));
    if(who!=null){ User u=user(who); if(u.type()!=User.Type.ADMIN && !u.id().equals(t.userId()))
      throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Esa tarea no es suya"); }
    Task.Status next = switch(t.status()){
      case PENDING -> Task.Status.INPROGRESS; case INPROGRESS -> Task.Status.DONE;
      case DONE -> throw new ResponseStatusException(HttpStatus.CONFLICT,"La tarea ya está DONE"); };
    return tasks.save(new Task(t.id(), t.userId(), t.description(), next)); }
}
