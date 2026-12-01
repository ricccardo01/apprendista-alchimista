package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Il guardiano del Laboratorio: il vecchio maestro, ridotto a un esperimento.
 * Combatte in due fasi: quando la sua vita scende a metà o meno passa alla seconda,
 * cambia elemento e i suoi colpi diventano più forti. Le mosse restano le stesse,
 * ma colpiscono sempre con l'elemento del momento; le sceglie a caso, tra quelle che può pagare.
 * Quando viene sconfitto lascia il Monocolo del Maestro.
 * I numeri sono provvisori e si sistemano nel bilanciamento.
 */
public class MaestroCaduto extends Nemico {
    private static final int VITA = 80;
    private static final int REAGENTI = 10;
    private static final int COSTO_MOSSA_FORTE = 6;
    private static final double MOLTIPLICATORE_SECONDA_FASE = 1.5;

    private final Elemento elementoSecondaFase;
    private final Random caso;
    private boolean secondaFase;

    /**
     * @param elementoIniziale l'elemento della prima fase
     * @param elementoSecondaFase l'elemento della seconda fase, diverso dal primo
     * @param caso il generatore di numeri casuali usato per scegliere la mossa
     */
    public MaestroCaduto(Elemento elementoIniziale, Elemento elementoSecondaFase, Random caso) {
        super("Maestro Caduto", elementoIniziale, VITA, REAGENTI, List.of(
                new ColpoInnato("Colpo di Bastone", 0, 10),
                new ColpoInnato("Formula Proibita", COSTO_MOSSA_FORTE, 16)));
        this.elementoSecondaFase = Objects.requireNonNull(elementoSecondaFase,
                "L'elemento della seconda fase è obbligatorio");
        if (elementoSecondaFase == elementoIniziale) {
            throw new IllegalArgumentException("Nella seconda fase il maestro deve cambiare elemento");
        }
        this.caso = Objects.requireNonNull(caso, "Il generatore casuale è obbligatorio");
    }

    @Override
    public Azione scegliAzione() {
        return scegliACaso(caso);
    }

    @Override
    public Optional<Reliquia> getReliquia() {
        return Optional.of(Reliquia.MONOCOLO_DEL_MAESTRO);
    }

    /**
     * Toglie la vita come ogni combattente; se il maestro scende a metà vita
     * o meno senza essere sconfitto, passa alla seconda fase.
     * Vale per ogni modo di perdere vita, anche per il veleno.
     */
    @Override
    public void subisciDanno(int danno) {
        super.subisciDanno(danno);
        if (!secondaFase && !isSconfitto() && getVita() * 2 <= getVitaMassima()) {
            secondaFase = true;
            cambiaElemento(elementoSecondaFase);
        }
    }

    /**
     * Nella seconda fase i colpi del maestro fanno una volta e mezza il danno.
     */
    @Override
    public int potenziaDanno(int danno) {
        int dannoFinale = super.potenziaDanno(danno);
        if (secondaFase) {
            dannoFinale = (int) Math.round(dannoFinale * MOLTIPLICATORE_SECONDA_FASE);
        }
        return dannoFinale;
    }
}
