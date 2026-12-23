package garage.web;

import garage.persistance.entity.Ingresso;
import garage.persistance.entity.StatoLavorazione;
import garage.service.IngressoService;
import garage.service.model.ArrivoRequest;
import garage.service.model.Result;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Path("/")
@Produces(MediaType.TEXT_HTML)
public class OfficinaResource {

    private final IngressoService ingressoService;
    private final Template presenti;
    private final Template nuovo;
    private final Template storico;
    private final Template giorno;

    public OfficinaResource(IngressoService ingressoService,
                            @Location("presenti.qute.html") Template presenti,
                            @Location("nuovo.qute.html") Template nuovo,
                            @Location("storico.qute.html") Template storico,
                            @Location("giorno.qute.html") Template giorno) {
        this.ingressoService = ingressoService;
        this.presenti = presenti;
        this.nuovo = nuovo;
        this.storico = storico;
        this.giorno = giorno;
    }

    @GET
    public TemplateInstance presenti(@QueryParam("ok") String ok, @QueryParam("errore") String errore) {
        List<Ingresso> ingressi = ingressoService.findPresenti();
        return presenti.data("ingressi", ingressi)
                .data("ok", ok)
                .data("errore", errore);
    }

    @POST
    @Path("/{targa}/stato")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Response cambiaStato(@PathParam("targa") String targa, @FormParam("stato") String stato) {
        Result result = ingressoService.cambiaStato(targa, stato);
        if (!result.isOk()) {
            return redirect("/?errore=" + codifica(result.getErrorMessage()));
        }
        String etichetta = TemplateExtensions.etichetta(StatoLavorazione.valueOf(stato.trim().toUpperCase()));
        return redirect("/?ok=" + codifica("Veicolo " + targa + " passato a: " + etichetta));
    }

    @GET
    @Path("/nuovo")
    public TemplateInstance nuovo() {
        return nuovo.data("form", new ArrivoRequest())
                .data("errore", null);
    }

    @POST
    @Path("/nuovo")
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public Object registraArrivo(@FormParam("targa") String targa,
                                 @FormParam("marca") String marca,
                                 @FormParam("modello") String modello,
                                 @FormParam("nomeProprietario") String nomeProprietario,
                                 @FormParam("cognomeProprietario") String cognomeProprietario,
                                 @FormParam("telefonoProprietario") String telefonoProprietario,
                                 @FormParam("emailProprietario") String emailProprietario) {
        ArrivoRequest request = new ArrivoRequest();
        request.setTarga(targa);
        request.setMarca(marca);
        request.setModello(modello);
        request.setNomeProprietario(nomeProprietario);
        request.setCognomeProprietario(cognomeProprietario);
        request.setTelefonoProprietario(telefonoProprietario);
        request.setEmailProprietario(emailProprietario);

        Result result = ingressoService.registraArrivo(request);
        if (!result.isOk()) {
            return nuovo.data("form", request)
                    .data("errore", result.getErrorMessage());
        }
        return redirect("/?ok=" + codifica("Arrivo del veicolo " + ingressoService.pulisciTarga(targa) + " registrato"));
    }

    @GET
    @Path("/storico")
    public TemplateInstance storico(@QueryParam("targa") String targa) {
        List<Ingresso> ingressi = List.of();
        if (targa != null && !targa.isBlank()) {
            ingressi = ingressoService.findStorico(targa);
        }
        return storico.data("targa", targa)
                .data("ingressi", ingressi);
    }

    @GET
    @Path("/giorno")
    public TemplateInstance giorno(@QueryParam("data") String data) {
        LocalDate giornoScelto = LocalDate.now();
        String errore = null;

        if (data != null && !data.isBlank()) {
            try {
                giornoScelto = LocalDate.parse(data);
            } catch (DateTimeParseException e) {
                errore = "Data non valida";
            }
        }

        List<Ingresso> ingressi = ingressoService.findPresentiIlGiorno(giornoScelto);
        return giorno.data("data", giornoScelto)
                .data("ingressi", ingressi)
                .data("errore", errore);
    }

    private Response redirect(String url) {
        return Response.seeOther(URI.create(url)).build();
    }

    private String codifica(String testo) {
        return URLEncoder.encode(testo, StandardCharsets.UTF_8);
    }
}
