package garage.service;

import garage.persistance.entity.Ingresso;
import garage.persistance.entity.Proprietario;
import garage.persistance.entity.StatoLavorazione;
import garage.persistance.entity.Veicolo;
import garage.persistance.repository.IngressoRepository;
import garage.persistance.repository.ProprietarioRepository;
import garage.persistance.repository.VeicoloRepository;
import garage.service.model.ArrivoRequest;
import garage.service.model.Result;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class IngressoService {

    private final IngressoRepository ingressoRepository;

    private final VeicoloRepository veicoloRepository;

    private final ProprietarioRepository proprietarioRepository;

    public IngressoService(IngressoRepository ingressoRepository, VeicoloRepository veicoloRepository,
                           ProprietarioRepository proprietarioRepository) {
        this.ingressoRepository = ingressoRepository;
        this.veicoloRepository = veicoloRepository;
        this.proprietarioRepository = proprietarioRepository;
    }

    public List<Ingresso> findPresenti() {
        return ingressoRepository.findPresenti();
    }

    public Optional<Ingresso> findPresenteByTarga(String targa) {
        return ingressoRepository.findPresenteByTarga(pulisciTarga(targa));
    }

    public List<Ingresso> findStorico(String targa) {
        return ingressoRepository.findStoricoByTarga(pulisciTarga(targa));
    }

    public List<Ingresso> findPresentiIlGiorno(LocalDate giorno) {
        return ingressoRepository.findPresentiIlGiorno(giorno);
    }

    @Transactional
    public Result registraArrivo(ArrivoRequest request) {
        if (request == null) {
            return Result.error("Body della richiesta mancante");
        }

        String targa = pulisciTarga(request.getTarga());
        if (targa.isBlank()) {
            return Result.error("La targa è obbligatoria");
        }

        if (ingressoRepository.findPresenteByTarga(targa).isPresent()) {
            return Result.error("Il veicolo " + targa + " è già presente in officina");
        }

        Optional<Veicolo> optionalVeicolo = veicoloRepository.findByTarga(targa);
        Veicolo veicolo;
        if (optionalVeicolo.isPresent()) {
            veicolo = optionalVeicolo.get();
        } else {
            if (isVuoto(request.getMarca()) || isVuoto(request.getModello())) {
                return Result.error("Marca e modello sono obbligatori per un veicolo nuovo");
            }
            if (isVuoto(request.getNomeProprietario()) || isVuoto(request.getCognomeProprietario())) {
                return Result.error("Nome e cognome del proprietario sono obbligatori per un veicolo nuovo");
            }

            Proprietario proprietario = new Proprietario();
            proprietario.setNome(request.getNomeProprietario().trim());
            proprietario.setCognome(request.getCognomeProprietario().trim());
            proprietario.setTelefono(request.getTelefonoProprietario());
            proprietario.setEmail(request.getEmailProprietario());
            proprietarioRepository.persist(proprietario);

            veicolo = new Veicolo();
            veicolo.setTarga(targa);
            veicolo.setMarca(request.getMarca().trim());
            veicolo.setModello(request.getModello().trim());
            veicolo.setProprietario(proprietario);
            veicoloRepository.persist(veicolo);
        }

        Ingresso ingresso = new Ingresso();
        ingresso.setVeicolo(veicolo);
        ingresso.setStato(StatoLavorazione.ARRIVATO);
        ingresso.setDataArrivo(LocalDateTime.now());
        ingressoRepository.persist(ingresso);

        return Result.success();
    }

    @Transactional
    public Result cambiaStato(String targa, String nuovoStatoTesto) {
        if (isVuoto(nuovoStatoTesto)) {
            return Result.error("Lo stato è obbligatorio");
        }

        StatoLavorazione nuovoStato;
        try {
            nuovoStato = StatoLavorazione.valueOf(nuovoStatoTesto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return Result.error("Stato non valido: " + nuovoStatoTesto);
        }

        Optional<Ingresso> optionalIngresso = ingressoRepository.findPresenteByTarga(pulisciTarga(targa));
        if (optionalIngresso.isEmpty()) {
            return Result.error("Il veicolo " + targa + " non è presente in officina");
        }

        Ingresso ingresso = optionalIngresso.get();

        StatoLavorazione statoPermesso = ingresso.getStato().successivo();
        if (nuovoStato != statoPermesso) {
            return Result.error("Dallo stato " + ingresso.getStato() + " si può passare solo a " + statoPermesso);
        }

        LocalDateTime adesso = LocalDateTime.now();
        switch (nuovoStato) {
            case ACCETTATO -> ingresso.setDataAccettazione(adesso);
            case IN_LAVORAZIONE -> ingresso.setDataInizioLavorazione(adesso);
            case PRONTO -> ingresso.setDataFineLavorazione(adesso);
            case RITIRATO -> ingresso.setDataRitiro(adesso);
            default -> {
            }
        }
        ingresso.setStato(nuovoStato);

        return Result.success();
    }

    private String pulisciTarga(String targa) {
        if (targa == null) {
            return "";
        }
        return targa.replace(" ", "").toUpperCase();
    }

    private boolean isVuoto(String testo) {
        return testo == null || testo.isBlank();
    }
}
