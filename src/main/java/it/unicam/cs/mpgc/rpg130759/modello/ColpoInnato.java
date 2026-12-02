package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.Objects;

/**
 * Un colpo che prende l'elemento di chi lo usa nel momento in cui lo usa.
 * Serve ai nemici che cambiano elemento durante lo scontro: i loro colpi
 * seguono sempre la loro natura del momento.
 */
public class ColpoInnato implements Azione {
    private final String nome;
    private final int costo;
    private final int danno;

    /**
     * @param nome il nome della mossa
     * @param costo i reagenti consumati, non negativi
     * @param danno il danno prima del moltiplicatore, maggiore di zero
     */
    public ColpoInnato(String nome, int costo, int danno) {
        this.nome = Objects.requireNonNull(nome, "Il nome è obbligatorio");
        if (costo < 0) {
            throw new IllegalArgumentException("Il costo non può essere negativo");
        }
        if (danno <= 0) {
            throw new IllegalArgumentException("Il danno deve essere positivo");
        }
        this.costo = costo;
        this.danno = danno;
    }

    @Override
    public String getNome() {
        return nome;
    }

    @Override
    public int getCosto() {
        return costo;
    }

    @Override
    public String getDescrizione() {
        return danno + " danni (elemento di chi lo usa)";
    }

    @Override
    public void esegui(Combattente chi, Combattente bersaglio) {
        bersaglio.subisciColpo(chi.potenziaDanno(danno), chi.getElemento(), chi);
    }
}
