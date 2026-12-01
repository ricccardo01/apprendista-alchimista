package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.List;
import java.util.Optional;

/**
 * Il guardiano delle Cantine: lento ma resistente. Alterna un turno in cui
 * colpisce forte a un turno in cui si riposa, cominciando dal colpo.
 * Se un effetto lo blocca, il turno saltato non conta: alla mossa successiva
 * fa quella che toccava. Quando viene sconfitto lascia il Cuore di Piombo.
 * La classe è {@code final} perché il costruttore legge le mosse con {@link #getAzioni()}:
 * una sottoclasse che lo riscrivesse lo vedrebbe eseguire prima di essere costruita.
 * I numeri sono provvisori e si sistemano nel bilanciamento.
 */
public final class GolemDiPiombo extends Nemico {
    private static final int VITA = 70;
    private static final int DANNO_PUGNO = 16;

    private final Azione pugno;
    private final Azione riposo;
    private boolean toccaAttaccare = true;

    /**
     * @param elemento l'elemento del golem, deciso dal generatore dei nemici
     */
    public GolemDiPiombo(Elemento elemento) {
        super("Golem di Piombo", elemento, VITA, 0, List.of(
                new Colpo("Pugno di Piombo", 0, DANNO_PUGNO, elemento),
                new Attesa("Riposo")));
        pugno = getAzioni().get(0);
        riposo = getAzioni().get(1);
    }

    /**
     * Restituisce il pugno e il riposo a turni alterni.
     */
    @Override
    public Azione scegliAzione() {
        Azione scelta = toccaAttaccare ? pugno : riposo;
        toccaAttaccare = !toccaAttaccare;
        return scelta;
    }

    @Override
    public Optional<Reliquia> getReliquia() {
        return Optional.of(Reliquia.CUORE_DI_PIOMBO);
    }
}
