package garage.persistance.entity;

public enum StatoLavorazione {
    ARRIVATO,
    ACCETTATO,
    IN_LAVORAZIONE,
    PRONTO,
    RITIRATO;

    public StatoLavorazione successivo() {
        if (this == RITIRATO) {
            return null;
        }
        return values()[ordinal() + 1];
    }
}
