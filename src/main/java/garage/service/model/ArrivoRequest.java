package garage.service.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ArrivoRequest {
    private String targa;
    private String marca;
    private String modello;

    private String nomeProprietario;
    private String cognomeProprietario;
    private String telefonoProprietario;
    private String emailProprietario;
}
