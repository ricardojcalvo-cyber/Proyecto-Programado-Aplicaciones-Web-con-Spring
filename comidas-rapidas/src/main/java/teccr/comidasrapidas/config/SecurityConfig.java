package teccr.comidasrapidas.config;
import org.springframework.context.annotation.*; import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain; import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.boot.CommandLineRunner;
import teccr.comidasrapidas.data.*; import teccr.comidasrapidas.repository.*;
@Configuration public class SecurityConfig {
  @Bean SecurityFilterChain chain(HttpSecurity http) throws Exception {
    return http.authorizeHttpRequests(a -> a.requestMatchers("/api/**","/error").permitAll()
          .requestMatchers("/admin/**").hasRole("ADMIN").anyRequest().authenticated())
      .csrf(c -> c.ignoringRequestMatchers("/api/**"))
      .formLogin(l -> l.defaultSuccessUrl("/",true)).build(); }
  @Bean PasswordEncoder encoder(){ return new BCryptPasswordEncoder(); }
  @Bean UserDetailsService details(UserRepository repo){
    return n -> repo.findByUsername(n).map(u -> org.springframework.security.core.userdetails.User
        .withUsername(u.username()).password(u.password()).roles(u.type().name()).build())
      .orElseThrow(() -> new UsernameNotFoundException(n)); }
  @Bean CommandLineRunner seed(UserRepository users, TaskRepository tasks, PasswordEncoder enc){
    return args -> { if(users.count()>0) return;
      users.save(new teccr.comidasrapidas.data.User(null,"admin",enc.encode("admin123"),teccr.comidasrapidas.data.User.Type.ADMIN));
      var e = users.save(new teccr.comidasrapidas.data.User(null,"empleado",enc.encode("empleado123"),teccr.comidasrapidas.data.User.Type.EMPLEADO));
      tasks.save(new Task(null,e.id(),"Cortar papas para el turno",Task.Status.PENDING)); }; }
}
