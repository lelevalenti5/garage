package garage.web;

import garage.persistance.entity.Ingresso;
import garage.service.ExportService;
import garage.service.IngressoService;
import garage.service.model.ArrivoRequest;
import garage.service.model.CambioStatoRequest;
import garage.service.model.ErroreResponse;
import garage.service.model.IngressoDTO;
import garage.service.model.Result;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Path("/veicoli")
@Produces(MediaType.APPLICATION_JSON)
public class VeicoloResource {

    private final IngressoService ingressoService;
    private final ExportService exportService;
    private final IngressoMapper ingressoMapper;

    public VeicoloResource(IngressoService ingressoService, ExportService exportService, IngressoMapper ingressoMapper) {
        this.ingressoService = ingressoService;
        this.exportService = exportService;
        this.ingressoMapper = ingressoMapper;
    }

    @GET
    public List<IngressoDTO> findPresenti() {
        List<Ingresso> ingressi = ingressoService.findPresenti();
        return ingressoMapper.toDTO(ingressi);
    }

    @GET
    @Path("/storico/{targa}")
    public Response findStorico(@PathParam("targa") String targa) {
        List<Ingresso> ingressi = ingressoService.findStorico(targa);
        if (ingressi.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErroreResponse("Nessun ingresso trovato per la targa " + targa))
                    .build();
        }
        return Response.ok(ingressoMapper.toDTO(ingressi)).build();
    }

    @GET
    @Path("/giorno/{data}")
    public Response findPresentiIlGiorno(@PathParam("data") String data) {
        LocalDate giorno;
        try {
            giorno = LocalDate.parse(data);
        } catch (DateTimeParseException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErroreResponse("Data non valida, usa il formato yyyy-MM-dd (es. 2026-11-16)"))
                    .build();
        }

        List<Ingresso> ingressi = ingressoService.findPresentiIlGiorno(giorno);
        return Response.ok(ingressoMapper.toDTO(ingressi)).build();
    }

    @GET
    @Path("/export")
    @Produces("text/csv")
    public Response esporta() {
        List<Ingresso> ingressi = ingressoService.findPresenti();
        String csv = exportService.esportaCsv(ingressi);

        String nomeFile = "veicoli_presenti_" + LocalDate.now() + ".csv";
        return Response.ok(csv.getBytes(StandardCharsets.UTF_8))
                .header("Content-Disposition", "attachment; filename=\"" + nomeFile + "\"")
                .header("Content-Type", "text/csv; charset=UTF-8")
                .build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response registraArrivo(ArrivoRequest request) {
        Result result = ingressoService.registraArrivo(request);
        if (!result.isOk()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErroreResponse(result.getErrorMessage()))
                    .build();
        }

        Ingresso ingresso = ingressoService.findPresenteByTarga(request.getTarga()).orElseThrow();
        return Response.status(Response.Status.CREATED)
                .entity(ingressoMapper.toDTO(ingresso))
                .build();
    }

    @PUT
    @Path("/{targa}/stato")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response cambiaStato(@PathParam("targa") String targa, CambioStatoRequest request) {
        if (request == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErroreResponse("Body della richiesta mancante"))
                    .build();
        }

        Result result = ingressoService.cambiaStato(targa, request.getStato());
        if (!result.isOk()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErroreResponse(result.getErrorMessage()))
                    .build();
        }

        Ingresso ingresso = ingressoService.findStorico(targa).getFirst();
        return Response.ok(ingressoMapper.toDTO(ingresso)).build();
    }
}
