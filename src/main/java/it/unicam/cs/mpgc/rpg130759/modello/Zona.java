package it.unicam.cs.mpgc.rpg130759.modello;

/**
 * Le zone del laboratorio, dalla più alta alla più profonda.
 * Ogni zona occupa lo stesso numero di piani, uno dopo l'altro.
 * Più la zona è profonda, più esperienza e monete dà ogni scontro vinto.
 * L'ultimo piano di ogni zona è custodito da un guardiano, che vale il doppio.
 */
public enum Zona {
    CANTINE("Cantine", 40, 10), LABORATORIO("Laboratorio", 60, 15), FORNACE("Fornace", 80, 20);

    /** Quanti piani ha ogni zona. */
    public static final int PIANI_PER_ZONA = 4;

    /** L'ultimo piano dell'ultima zona: aggiungendo una zona cresce da solo. */
    public static final int ULTIMO_PIANO = values().length * PIANI_PER_ZONA;

    /**
     * La Camera del Sigillo: il piano sotto l'ultima zona, dove c'è solo il nemico finale.
     * Non appartiene a nessuna zona.
     */
    public static final int PIANO_DEL_SIGILLO = ULTIMO_PIANO + 1;

    private static final int MOLTIPLICATORE_GUARDIANO = 2;

    private final String nome;
    private final int esperienzaPerScontro;
    private final int monetePerScontro;

    Zona(String nome, int esperienzaPerScontro, int monetePerScontro) {
        this.nome = nome;
        this.esperienzaPerScontro = esperienzaPerScontro;
        this.monetePerScontro = monetePerScontro;
    }

    /**
     * @return il nome mostrato nel gioco
     */
    public String getNome() {
        return nome;
    }

    /**
     * @return i punti esperienza che l'alchimista guadagna vincendo uno scontro in questa zona
     */
    public int getEsperienzaPerScontro() {
        return esperienzaPerScontro;
    }

    /**
     * @return le monete che l'alchimista guadagna vincendo uno scontro in questa zona
     */
    public int getMonetePerScontro() {
        return monetePerScontro;
    }

    /**
     * Dice se in un piano si affronta il guardiano della zona: succede nell'ultimo piano di ogni zona.
     *
     * @param piano il numero del piano, da 1 a {@link #ULTIMO_PIANO}
     * @return true se nel piano c'è il guardiano
     */
    public static boolean isPianoDelGuardiano(int piano) {
        return posizioneNellaZona(piano) == PIANI_PER_ZONA - 1;
    }

    /**
     * Calcola l'esperienza che dà lo scontro di un piano: quella della zona,
     * doppia se nel piano c'è il guardiano.
     *
     * @param piano il numero del piano, da 1 a {@link #ULTIMO_PIANO}
     * @return i punti esperienza dello scontro vinto
     */
    public static int esperienzaDelPiano(int piano) {
        return doppioSeCeIlGuardiano(delPiano(piano).getEsperienzaPerScontro(), piano);
    }

    /**
     * Calcola le monete che dà lo scontro di un piano: quelle della zona,
     * doppie se nel piano c'è il guardiano.
     *
     * @param piano il numero del piano, da 1 a {@link #ULTIMO_PIANO}
     * @return le monete dello scontro vinto
     */
    public static int moneteDelPiano(int piano) {
        return doppioSeCeIlGuardiano(delPiano(piano).getMonetePerScontro(), piano);
    }

    private static int doppioSeCeIlGuardiano(int valore, int piano) {
        return isPianoDelGuardiano(piano) ? valore * MOLTIPLICATORE_GUARDIANO : valore;
    }

    /**
     * Trova la zona a cui appartiene un piano.
     *
     * @param piano il numero del piano, da 1 a {@link #ULTIMO_PIANO}
     * @return la zona del piano
     * @throws IllegalArgumentException se il piano non appartiene a nessuna zona
     */
    public static Zona delPiano(int piano) {
        if (piano < 1 || piano > ULTIMO_PIANO) {
            throw new IllegalArgumentException("Il piano " + piano + " non appartiene a nessuna zona");
        }
        return values()[(piano - 1) / PIANI_PER_ZONA];
    }

    /**
     * Dice in che posizione si trova un piano dentro la sua zona.
     *
     * @param piano il numero del piano, da 1 a {@link #ULTIMO_PIANO}
     * @return 0 per il primo piano della zona, fino a {@code PIANI_PER_ZONA - 1} per l'ultimo
     */
    public static int posizioneNellaZona(int piano) {
        // Serve solo a rifiutare i piani che non esistono: la zona trovata non ci interessa.
        delPiano(piano);
        return (piano - 1) % PIANI_PER_ZONA;
    }
}
