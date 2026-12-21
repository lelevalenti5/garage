package garage.web;

import garage.persistance.entity.StatoLavorazione;
import io.quarkus.qute.TemplateExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@TemplateExtension
public class TemplateExtensions {

    private static final DateTimeFormatter FORMATO_DATA_ORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    static String etichetta(StatoLavorazione stato) {
        return switch (stato) {
            case ARRIVATO -> "Arrivato";
            case ACCETTATO -> "Accettato";
            case IN_LAVORAZIONE -> "In lavorazione";
            case PRONTO -> "Pronto";
            case RITIRATO -> "Ritirato";
        };
    }

    static String azione(StatoLavorazione stato) {
        return switch (stato) {
            case ARRIVATO -> "Accetta";
            case ACCETTATO -> "Inizia lavorazione";
            case IN_LAVORAZIONE -> "Segna pronto";
            case PRONTO -> "Consegna";
            case RITIRATO -> "";
        };
    }

    static String formattata(LocalDateTime data) {
        return data.format(FORMATO_DATA_ORA);
    }

    static String formattata(LocalDate data) {
        return data.format(FORMATO_DATA);
    }
}
