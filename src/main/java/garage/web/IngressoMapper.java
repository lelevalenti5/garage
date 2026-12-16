package garage.web;

import garage.persistance.entity.Ingresso;
import garage.persistance.entity.Proprietario;
import garage.persistance.entity.Veicolo;
import garage.service.model.IngressoDTO;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class IngressoMapper {

    public IngressoDTO toDTO(Ingresso ingresso) {
        Veicolo veicolo = ingresso.getVeicolo();
        Proprietario proprietario = veicolo.getProprietario();

        IngressoDTO.ProprietarioDTO proprietarioDTO = new IngressoDTO.ProprietarioDTO();
        proprietarioDTO.setNome(proprietario.getNome());
        proprietarioDTO.setCognome(proprietario.getCognome());
        proprietarioDTO.setTelefono(proprietario.getTelefono());
        proprietarioDTO.setEmail(proprietario.getEmail());

        IngressoDTO ingressoDTO = new IngressoDTO();
        ingressoDTO.setId(ingresso.getId());
        ingressoDTO.setTarga(veicolo.getTarga());
        ingressoDTO.setMarca(veicolo.getMarca());
        ingressoDTO.setModello(veicolo.getModello());
        ingressoDTO.setProprietario(proprietarioDTO);
        ingressoDTO.setStato(ingresso.getStato().name());
        ingressoDTO.setDataArrivo(ingresso.getDataArrivo());
        ingressoDTO.setDataAccettazione(ingresso.getDataAccettazione());
        ingressoDTO.setDataInizioLavorazione(ingresso.getDataInizioLavorazione());
        ingressoDTO.setDataFineLavorazione(ingresso.getDataFineLavorazione());
        ingressoDTO.setDataRitiro(ingresso.getDataRitiro());

        return ingressoDTO;
    }

    public List<IngressoDTO> toDTO(List<Ingresso> ingressi) {
        List<IngressoDTO> result = new ArrayList<>();

        for (Ingresso ingresso : ingressi) {
            result.add(toDTO(ingresso));
        }

        return result;
    }
}
