package garage.persistance.repository;

import garage.persistance.entity.Proprietario;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProprietarioRepository implements PanacheRepositoryBase<Proprietario, Integer> {
}
