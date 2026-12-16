package garage.service.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class IngressoDTO {

    @Getter
    @Setter
    public static class ProprietarioDTO {
        private String nome;
        private String cognome;
        private String telefono;
        private String email;
    }

    private int id;
    private String targa;
    private String marca;
    private String modello;

    private ProprietarioDTO proprietario;

    private String stato;
    private LocalDateTime dataArrivo;
    private LocalDateTime dataAccettazione;
    private LocalDateTime dataInizioLavorazione;
    private LocalDateTime dataFineLavorazione;
    private LocalDateTime dataRitiro;
}
