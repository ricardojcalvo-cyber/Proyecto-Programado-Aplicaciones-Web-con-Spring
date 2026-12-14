package teccr.comidasrapidas.service;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus; import org.springframework.web.server.ResponseStatusException;
import teccr.comidasrapidas.data.*; import teccr.comidasrapidas.repository.*; import java.util.*; import java.math.BigDecimal;
@Service @Transactional public class SupplyService {
  private final SupplyRepository repo;
  public SupplyService(SupplyRepository r){ repo=r; }
  public List<Supply> all(){ return repo.findAll(); }
  public Supply create(String name,String unit,BigDecimal stock,BigDecimal min,String usedIn){
    if(repo.existsByName(name)) throw new ResponseStatusException(HttpStatus.CONFLICT,"El insumo ya existe");
    return repo.save(new Supply(null,name,unit,stock,min,usedIn)); }
  public Supply move(Long id, BigDecimal amount){
    Supply s = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Insumo no existe"));
    BigDecimal total = s.stock().add(amount);
    if(total.signum()<0) throw new ResponseStatusException(HttpStatus.CONFLICT,"Inventario insuficiente");
    return repo.save(new Supply(s.id(),s.name(),s.unit(),total,s.minStock(),s.usedIn())); }
}
