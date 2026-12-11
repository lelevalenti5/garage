package garage.persistance.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "ingresso")
@Getter
@Setter
public class Ingresso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "veicolo_id")
    private Veicolo veicolo;

    @Enumerated(EnumType.STRING)
    @Column(name = "stato")
    private StatoLavorazione stato;

    @Column(name = "data_arrivo")
    private LocalDateTime dataArrivo;

    @Column(name = "data_accettazione")
    private LocalDateTime dataAccettazione;

    @Column(name = "data_inizio_lavorazione")
    private LocalDateTime dataInizioLavorazione;

    @Column(name = "data_fine_lavorazione")
    private LocalDateTime dataFineLavorazione;

    @Column(name = "data_ritiro")
    private LocalDateTime dataRitiro;
}
