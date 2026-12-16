package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Il nemico finale, nella Camera del Sigillo: il serpente che si morde la coda,
 * simbolo dell'alchimia. Non tiene mai la stessa forma: ogni volta che viene colpito
 * cambia elemento appena prima che il colpo arrivi. L'elemento che il giocatore vede
 * è quindi quello che l'Ouroboros sta per lasciare.
 * La forma successiva è già decisa in anticipo, scelta a caso tra i due principi
 * diversi da quello attuale: chi ha il Monocolo del Maestro la può vedere.
 * I suoi colpi hanno sempre l'elemento del momento; sceglie le mosse a caso,
 * tra quelle che può pagare.
 * La classe è {@code final} perché il costruttore sceglie la prima forma successiva
 * leggendo {@link #getElemento()}: una sottoclasse che lo riscrivesse lo vedrebbe
 * eseguire prima di essere costruita.
 */
public final class Ouroboros extends Nemico {
    private static final List<Elemento> FORME =
            List.of(Elemento.ZOLFO, Elemento.MERCURIO, Elemento.SALE);
    private static final int VITA = 100;
    private static final int REAGENTI = 12;
    private static final int COSTO_MOSSA_FORTE = 6;

    private final Random caso;
    private Elemento prossimaForma;

    /**
     * @param formaIniziale l'elemento con cui l'Ouroboros comincia lo scontro, uno dei tre principi
     * @param caso il generatore di numeri casuali, usato per le mosse e per le forme
     * @throws IllegalArgumentException se la forma iniziale è neutra
     */
    public Ouroboros(Elemento formaIniziale, Random caso) {
        super("Ouroboros", formaIniziale, VITA, REAGENTI, List.of(
                new ColpoInnato("Morso della Coda", 0, 12),
                new ColpoInnato("Stretta delle Spire", COSTO_MOSSA_FORTE, 18)));
        if (!FORME.contains(formaIniziale)) {
            throw new IllegalArgumentException("L'Ouroboros ha sempre la forma di un principio");
        }
        this.caso = Objects.requireNonNull(caso, "Il generatore casuale è obbligatorio");
        this.prossimaForma = formaDiversaDaQuellaAttuale();
    }

    @Override
    public Azione scegliAzione() {
        return scegliACaso(caso);
    }

    /**
     * @return la forma che l'Ouroboros prenderà al prossimo colpo
     */
    @Override
    public Optional<Elemento> getProssimoElemento() {
        return Optional.of(prossimaForma);
    }

    /**
     * Prende la forma già decisa e sceglie subito quella successiva,
     * poi subisce il colpo con l'elemento nuovo.
     */
    @Override
    public int subisciColpo(int danno, Elemento elementoColpo, Combattente attaccante) {
        cambiaElemento(prossimaForma);
        prossimaForma = formaDiversaDaQuellaAttuale();
        return super.subisciColpo(danno, elementoColpo, attaccante);
    }

    private Elemento formaDiversaDaQuellaAttuale() {
        List<Elemento> altre = new ArrayList<>(FORME);
        altre.remove(getElemento());
        return altre.get(caso.nextInt(altre.size()));
    }
}
