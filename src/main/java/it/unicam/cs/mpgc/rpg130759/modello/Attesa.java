package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.Objects;

/**
 * Una mossa che non fa niente: chi la usa resta fermo per un turno.
 * Serve ai nemici che hanno bisogno di pause, come il Golem di Piombo.
 */
public class Attesa implements Azione {
    private final String nome;

    /**
     * @param nome il nome della mossa, per esempio "Riposo"
     */
    public Attesa(String nome) {
        this.nome = Objects.requireNonNull(nome, "Il nome è obbligatorio");
    }

    @Override
    public String getNome() {
        return nome;
    }

    @Override
    public int getCosto() {
        return 0;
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
