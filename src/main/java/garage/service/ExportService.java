package garage.service;

import garage.persistance.entity.Ingresso;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@ApplicationScoped
public class ExportService {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public String esportaCsv(List<Ingresso> ingressi) {
        StringBuilder csv = new StringBuilder();

        csv.append('﻿');

        csv.append("Targa;Marca;Modello;Nome proprietario;Cognome proprietario;Telefono;Email;Stato;")
                .append("Data arrivo;Data accettazione;Data inizio lavorazione;Data fine lavorazione;Data ritiro\n");

        for (Ingresso ingresso : ingressi) {
            csv.append(cella(ingresso.getVeicolo().getTarga())).append(';');
            csv.append(cella(ingresso.getVeicolo().getMarca())).append(';');
            csv.append(cella(ingresso.getVeicolo().getModello())).append(';');
            csv.append(cella(ingresso.getVeicolo().getProprietario().getNome())).append(';');
            csv.append(cella(ingresso.getVeicolo().getProprietario().getCognome())).append(';');
            csv.append(cella(ingresso.getVeicolo().getProprietario().getTelefono())).append(';');
            csv.append(cella(ingresso.getVeicolo().getProprietario().getEmail())).append(';');
            csv.append(cella(ingresso.getStato().name())).append(';');
            csv.append(data(ingresso.getDataArrivo())).append(';');
            csv.append(data(ingresso.getDataAccettazione())).append(';');
            csv.append(data(ingresso.getDataInizioLavorazione())).append(';');
            csv.append(data(ingresso.getDataFineLavorazione())).append(';');
            csv.append(data(ingresso.getDataRitiro())).append('\n');
        }

        return csv.toString();
    }

    private String cella(String valore) {
        if (valore == null) {
            return "";
        }
        if (valore.contains(";") || valore.contains("\"") || valore.contains("\n")) {
            return "\"" + valore.replace("\"", "\"\"") + "\"";
        }
        return valore;
    }

    private String data(LocalDateTime data) {
        if (data == null) {
            return "";
        }
        return data.format(FORMATO_DATA);
    }
}
