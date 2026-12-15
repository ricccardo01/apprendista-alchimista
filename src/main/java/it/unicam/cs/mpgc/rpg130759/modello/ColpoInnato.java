package it.unicam.cs.mpgc.rpg130759.modello;

/**
 * Un colpo che prende l'elemento di chi lo usa nel momento in cui lo usa.
 * Serve ai nemici che cambiano elemento durante lo scontro: i loro colpi
 * seguono sempre la loro natura del momento.
 */
public class ColpoInnato extends AzioneConCosto {
    private final int danno;

    /**
     * @param nome il nome della mossa
     * @param costo i reagenti consumati, non negativi
     * @param danno il danno prima del moltiplicatore, maggiore di zero
     */
    public ColpoInnato(String nome, int costo, int danno) {
        super(nome, costo);
        if (danno <= 0) {
            throw new IllegalArgumentException("Il danno deve essere positivo");
        }
        this.danno = danno;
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
