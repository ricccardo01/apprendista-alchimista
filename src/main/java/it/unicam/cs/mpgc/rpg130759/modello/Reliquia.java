package it.unicam.cs.mpgc.rpg130759.modello;

/**
 * Gli oggetti che i guardiani lasciano quando vengono sconfitti.
 * Ognuna dà all'alchimista un potere che dura per tutta la partita;
 * il potere agisce nella classe che si occupa di quel momento del gioco.
 */
public enum Reliquia {
    CUORE_DI_PIOMBO("Cuore di Piombo",
            "Una volta per scontro, se un colpo ti sconfiggerebbe, resti con 1 punto vita."),
    MONOCOLO_DEL_MAESTRO("Monocolo del Maestro",
            "Vedi l'elemento del nemico fin dall'inizio dello scontro "
                    + "e, se cambia forma, anche quello che prenderà."),
    AMPOLLA_DELLA_CHIMERA("Ampolla della Chimera",
            "I tuoi colpi con l'elemento sfavorevole fanno il danno pieno invece della metà.");

    private final String nome;
    private final String descrizione;

    Reliquia(String nome, String descrizione) {
        this.nome = nome;
        this.descrizione = descrizione;
    }

    /**
     * @return il nome mostrato nel gioco, per esempio "Cuore di Piombo"
     */
    public String getNome() {
        return nome;
    }

    /**
     * @return una frase che spiega il potere della reliquia
     */
    public String getDescrizione() {
        return descrizione;
    }

    /**
     * Cerca una reliquia dal nome mostrato nel gioco. Serve a ricaricare una partita salvata.
     *
     * @param nome il nome della reliquia
     * @return la reliquia con quel nome
     * @throws IllegalArgumentException se nessuna reliquia ha quel nome
     */
    public static Reliquia trova(String nome) {
        for (Reliquia reliquia : values()) {
            if (reliquia.nome.equals(nome)) {
                return reliquia;
            }
        }
        throw new IllegalArgumentException("Reliquia sconosciuta: " + nome);
    }
}
