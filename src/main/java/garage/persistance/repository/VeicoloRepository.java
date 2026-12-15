package garage.persistance.repository;

import garage.persistance.entity.Veicolo;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class VeicoloRepository implements PanacheRepositoryBase<Veicolo, Integer> {

    public Optional<Veicolo> findByTarga(String targa) {
        return find("select v from Veicolo v join fetch v.proprietario where v.targa = ?1", targa).firstResultOptional();
    }
}
