package it.unicam.cs.mpgc.rpg130759.modello;

/**
 * Chi la usa trasforma una parte della propria vita in reagenti.
 * Non costa reagenti e non tocca il bersaglio. Non porta mai sotto 1 punto vita,
 * così nessuno si sconfigge da solo: con poca vita se ne perde di meno.
 */
public class Trasmutazione implements Azione {
    private static final int VITA_SPESA = 8;
    private static final int REAGENTI_OTTENUTI = 10;

    @Override
    public String getNome() {
        return "Trasmutazione";
    }

    @Override
    public int getCosto() {
        return 0;
    }

    @Override
    public String getDescrizione() {
        return "Trasforma " + VITA_SPESA + " punti vita in " + REAGENTI_OTTENUTI
                + " reagenti (mai sotto 1 punto vita)";
    }

    @Override
    public void esegui(Combattente chi, Combattente bersaglio) {
        chi.subisciDanno(Math.min(VITA_SPESA, chi.getVita() - 1));
        chi.recuperaReagenti(REAGENTI_OTTENUTI);
    }
}
