# Garage - API REST officina

API REST fatta con **Quarkus** e **Java 25** per gestire i veicoli che si trovano in un'officina.
I dati sono salvati su un database **PostgreSQL**.
C'è anche una semplice interfaccia web fatta con **Qute** per usare l'app dal browser.

## Struttura del progetto

```
db/garage.sql                    -> script che crea le tabelle e inserisce i dati di prova
src/main/java/garage
├── persistance
│   ├── entity                   -> classi mappate sulle tabelle (Proprietario, Veicolo, Ingresso, StatoLavorazione)
│   └── repository               -> query sul database (Panache)
├── service                      -> logica e vincoli (IngressoService, ExportService)
│   └── model                    -> oggetti per richieste/risposte json e Result
└── web                          -> endpoint REST (VeicoloResource), mapper entity -> DTO,
                                    pagine web (OfficinaResource) e TemplateExtensions per i template
src/main/resources
├── templates                    -> pagine Qute (base.qute.html è il layout comune a tutte)
└── META-INF/resources/css       -> style.css
```

## Database

Tre tabelle:

- `proprietario`: dati del proprietario (nome, cognome, telefono, email)
- `veicolo`: targa (unica), marca, modello e proprietario
- `ingresso`: ogni volta che un veicolo entra in officina viene creata una riga con lo stato e le date
  (arrivo, accettazione, inizio lavorazione, fine lavorazione, ritiro).
  In questo modo lo **storico** di un veicolo è l'elenco dei suoi ingressi.

Un veicolo è **presente** in officina quando ha un ingresso con stato diverso da `RITIRATO`.
Il database impedisce che un veicolo abbia più di un ingresso aperto contemporaneamente.

## Stati di lavorazione

Gli stati si possono cambiare solo in ordine, uno alla volta:

```
ARRIVATO -> ACCETTATO -> IN_LAVORAZIONE -> PRONTO -> RITIRATO
```

Ogni passaggio salva in automatico la data corrispondente:

| Nuovo stato      | Data salvata              |
|------------------|---------------------------|
| `ARRIVATO`       | `dataArrivo`              |
| `ACCETTATO`      | `dataAccettazione`        |
| `IN_LAVORAZIONE` | `dataInizioLavorazione`   |
| `PRONTO`         | `dataFineLavorazione`     |
| `RITIRATO`       | `dataRitiro`              |

Vincoli controllati:

- non si può registrare l'arrivo di un veicolo già presente in officina
- per un veicolo mai visto sono obbligatori marca, modello, nome e cognome del proprietario
  (se il veicolo è già venuto in passato basta la targa)
- non si possono saltare stati né tornare indietro
- un veicolo ritirato non è più presente, quindi non si può più modificare (finché non rientra)
- la targa viene salvata maiuscola e senza spazi (`ab 123 cd` = `AB123CD`)

## API

| Metodo | URL                              | Descrizione                                         |
|--------|----------------------------------|-----------------------------------------------------|
| GET    | `/veicoli`                       | veicoli presenti adesso in officina                 |
| GET    | `/veicoli/storico/{targa}`       | storico di un veicolo (dal più recente)             |
| GET    | `/veicoli/giorno/{yyyy-MM-dd}`   | veicoli che erano in officina quel giorno           |
| GET    | `/veicoli/export`                | scarica il file Excel (.csv) dei veicoli presenti   |
| POST   | `/veicoli`                       | registra un nuovo arrivo (stato `ARRIVATO`)         |
| PUT    | `/veicoli/{targa}/stato`         | cambia lo stato di un veicolo presente              |

In caso di errore viene restituito `400` (o `404` per lo storico non trovato) con un json:

```json
{ "messaggio": "Il veicolo AB123CD è già presente in officina" }
```

### Esempi

**POST** `/veicoli` - veicolo nuovo

```json
{
  "targa": "XY999ZZ",
  "marca": "Renault",
  "modello": "Clio",
  "nomeProprietario": "Anna",
  "cognomeProprietario": "Neri",
  "telefonoProprietario": "3201112233",
  "emailProprietario": "anna.neri@email.it"
}
```

**POST** `/veicoli` - veicolo che è già stato in officina

```json
{ "targa": "AB123CD" }
```

**PUT** `/veicoli/XY999ZZ/stato`

```json
{ "stato": "ACCETTATO" }
```

**GET** `/veicoli/giorno/2026-11-13`

### Export Excel

`GET /veicoli/export` restituisce un file `veicoli_presenti_<data>.csv` con le colonne separate da `;`,
che si apre direttamente con Excel. Da Bruno si può salvare la risposta come file.

## Interfaccia web

Aprendo <http://localhost:8080> nel browser si possono fare le stesse cose delle API:

| Pagina      | URL        | Cosa fa                                                               |
|-------------|------------|-----------------------------------------------------------------------|
| Presenti    | `/`        | veicoli in officina, bottone per passare allo stato successivo, export |
| Nuovo arrivo| `/nuovo`   | form per registrare un veicolo arrivato                               |
| Storico     | `/storico` | ricerca dello storico per targa                                       |
| Per giorno  | `/giorno`  | veicoli che erano in officina in una data                             |

Le pagine usano lo stesso `IngressoService` delle API, quindi i vincoli sugli stati sono gli stessi.

## Avvio in locale

1. Creare su PostgreSQL un database vuoto chiamato `garage`
2. Eseguire lo script `db/garage.sql` sul database
3. Copiare `.env.example` in un file `.env` nella cartella del progetto e scrivere username e password del proprio PostgreSQL
4. Avviare in dev mode:

```shell
./mvnw quarkus:dev
```

L'applicazione risponde su <http://localhost:8080>.

> Nel `pom.xml` il compilatore ha l'opzione `-proc:full`: da Java 23 in poi gli annotation processor
> come Lombok sono spenti di default, e senza quell'opzione le entity non avrebbero getter e setter.
