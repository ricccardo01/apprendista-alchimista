package it.unicam.cs.mpgc.rpg130759.modello;

/**
 * Una mossa che non fa niente e non costa niente: chi la usa resta fermo per un turno.
 * Serve ai nemici che hanno bisogno di pause, come il Golem di Piombo.
 */
public class Attesa extends AzioneConCosto {

    /**
     * @param nome il nome della mossa, per esempio "Riposo"
     */
    public Attesa(String nome) {
        super(nome, 0);
    }

    @Override
    public String getDescrizione() {
        return "Resta fermo per un turno";
    }

    @Override
    public void esegui(Combattente chi, Combattente bersaglio) {
        // Non succede niente: è proprio questo lo scopo della mossa.
    }
}
