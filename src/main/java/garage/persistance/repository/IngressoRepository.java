package garage.persistance.repository;

import garage.persistance.entity.Ingresso;
import garage.persistance.entity.StatoLavorazione;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@ApplicationScoped
public class IngressoRepository implements PanacheRepositoryBase<Ingresso, Integer> {

    public List<Ingresso> findPresenti() {
        String query = "select i from Ingresso i join fetch i.veicolo v join fetch v.proprietario " +
                "where i.stato <> :ritirato order by i.dataArrivo";
        return find(query, Map.of(
                "ritirato", StatoLavorazione.RITIRATO
        )).list();
    }

    public Optional<Ingresso> findPresenteByTarga(String targa) {
        String query = "select i from Ingresso i join fetch i.veicolo v join fetch v.proprietario " +
                "where v.targa = :targa and i.stato <> :ritirato";
        return find(query, Map.of(
                "targa", targa,
                "ritirato", StatoLavorazione.RITIRATO
        )).firstResultOptional();
    }

    public List<Ingresso> findStoricoByTarga(String targa) {
        String query = "select i from Ingresso i join fetch i.veicolo v join fetch v.proprietario " +
                "where v.targa = :targa order by i.dataArrivo desc";
        return find(query, Map.of(
                "targa", targa
        )).list();
    }

    public List<Ingresso> findPresentiIlGiorno(LocalDate giorno) {
        LocalDateTime inizioGiorno = giorno.atStartOfDay();
        LocalDateTime inizioGiornoDopo = giorno.plusDays(1).atStartOfDay();

        String query = "select i from Ingresso i join fetch i.veicolo v join fetch v.proprietario " +
                "where i.dataArrivo < :inizioGiornoDopo " +
                "and (i.dataRitiro is null or i.dataRitiro >= :inizioGiorno) " +
                "order by i.dataArrivo";
        return find(query, Map.of(
                "inizioGiorno", inizioGiorno,
                "inizioGiornoDopo", inizioGiornoDopo
        )).list();
    }
}
