package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Il guardiano della Fornace: una creatura nata dentro un alambicco.
 * Dopo ogni colpo di un principio (Zolfo, Mercurio o Sale) prende l'elemento
 * di quel colpo, quindi lanciarle due volte la stessa fiala non dà più vantaggio:
 * per batterla bisogna variare. I colpi neutri, come l'attacco base, non la cambiano.
 * I suoi colpi hanno sempre il suo elemento del momento.
 * Sceglie le mosse a caso, tra quelle che può pagare.
 * Quando viene sconfitta lascia l'Ampolla della Chimera.
 * I numeri sono provvisori e si sistemano nel bilanciamento.
 */
public class ChimeraDellAlambicco extends Nemico {
    private static final int VITA = 95;
    private static final int REAGENTI = 10;
    private static final int COSTO_MOSSA_FORTE = 6;

    private final Random caso;

    /**
     * @param elementoIniziale l'elemento con cui la chimera comincia lo scontro
     * @param caso il generatore di numeri casuali usato per scegliere la mossa
     */
    public ChimeraDellAlambicco(Elemento elementoIniziale, Random caso) {
        super("Chimera dell'Alambicco", elementoIniziale, VITA, REAGENTI, List.of(
                new ColpoInnato("Artigli", 0, 12),
                new ColpoInnato("Soffio dell'Alambicco", COSTO_MOSSA_FORTE, 18)));
        this.caso = Objects.requireNonNull(caso, "Il generatore casuale è obbligatorio");
    }

    @Override
    public Azione scegliAzione() {
        return scegliACaso(caso);
    }

    @Override
    public Optional<Reliquia> getReliquia() {
        return Optional.of(Reliquia.AMPOLLA_DELLA_CHIMERA);
    }

    /**
     * Il colpo fa il suo danno con l'elemento che la chimera ha adesso;
     * solo dopo, se la chimera è ancora in piedi, prende l'elemento del colpo.
     */
    @Override
    public int subisciColpo(int danno, Elemento elementoColpo, Combattente attaccante) {
        int dannoFinale = super.subisciColpo(danno, elementoColpo, attaccante);
        if (elementoColpo != Elemento.NEUTRO && !isSconfitto()) {
            cambiaElemento(elementoColpo);
        }
        return dannoFinale;
    }
}
