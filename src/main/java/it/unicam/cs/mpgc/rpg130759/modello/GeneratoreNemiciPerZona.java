package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Crea i nemici di ogni zona: tre nemici comuni, uno per principio, e un guardiano;
 * nella Camera del Sigillo, sotto l'ultima zona, crea l'Ouroboros.
 * Nei primi piani di una zona si incontrano tutti e tre i nemici comuni, una volta sola,
 * in un ordine mescolato all'inizio della partita; nell'ultimo piano c'è il guardiano.
 * Anche gli elementi dei guardiani e dell'Ouroboros si decidono all'inizio della partita.
 * Nelle zone più profonde i nemici hanno più vita e colpiscono più forte.
 * I numeri sono provvisori e si sistemano nel bilanciamento.
 */
public class GeneratoreNemiciPerZona implements GeneratoreNemici {
    private static final List<Elemento> PRINCIPI =
            List.of(Elemento.ZOLFO, Elemento.MERCURIO, Elemento.SALE);
    private static final int REAGENTI_NEMICO = 10;
    private static final int COSTO_MOSSA_FORTE = 6;

    private final long seme;
    private final Random caso;
    private final Map<Zona, List<Elemento>> ordinePerZona = new EnumMap<>(Zona.class);
    private final Elemento elementoGolem;
    private final Elemento primoElementoMaestro;
    private final Elemento secondoElementoMaestro;
    private final Elemento elementoChimera;
    private final Elemento formaOuroboros;

    /**
     * Mescola subito l'ordine dei nemici di ogni zona e sceglie gli elementi
     * dei guardiani e la prima forma dell'Ouroboros. Con lo stesso seme le scelte
     * sono sempre le stesse: così una partita caricata ritrova i nemici che le mancavano,
     * non quelli già sconfitti, e lo stesso guardiano.
     *
     * @param seme il numero da cui nasce il generatore casuale, usato anche dai nemici per scegliere le mosse
     */
    public GeneratoreNemiciPerZona(long seme) {
        this.seme = seme;
        this.caso = new Random(seme);
        for (Zona zona : Zona.values()) {
            List<Elemento> ordine = new ArrayList<>(PRINCIPI);
            Collections.shuffle(ordine, caso);
            ordinePerZona.put(zona, ordine);
        }
        elementoGolem = principioACaso();
        List<Elemento> elementiMaestro = new ArrayList<>(PRINCIPI);
        Collections.shuffle(elementiMaestro, caso);
        primoElementoMaestro = elementiMaestro.get(0);
        secondoElementoMaestro = elementiMaestro.get(1);
        elementoChimera = principioACaso();
        formaOuroboros = principioACaso();
    }

    private Elemento principioACaso() {
        return PRINCIPI.get(caso.nextInt(PRINCIPI.size()));
    }

    @Override
    public long getSeme() {
        return seme;
    }

    /**
     * Nei primi piani di una zona segue l'ordine mescolato,
     * nell'ultimo crea il guardiano della zona; nella Camera del Sigillo crea l'Ouroboros.
     */
    @Override
    public Nemico creaNemico(int piano) {
        if (piano == Zona.PIANO_DEL_SIGILLO) {
            return new Ouroboros(formaOuroboros, caso);
        }
        Zona zona = Zona.delPiano(piano);
        if (Zona.isPianoDelGuardiano(piano)) {
            return creaGuardiano(zona);
        }
        Elemento elemento = ordinePerZona.get(zona).get(Zona.posizioneNellaZona(piano));
        return creaNemico(zona, elemento);
    }

    private Nemico creaGuardiano(Zona zona) {
        return switch (zona) {
            case CANTINE -> new GolemDiPiombo(elementoGolem);
            case LABORATORIO -> new MaestroCaduto(primoElementoMaestro, secondoElementoMaestro, caso);
            case FORNACE -> new ChimeraDellAlambicco(elementoChimera, caso);
        };
    }

    private Nemico creaNemico(Zona zona, Elemento elemento) {
        return switch (zona) {
            case CANTINE -> switch (elemento) {
                case ZOLFO -> nemico("Ombra di Fuliggine", elemento, 28,
                        "Artiglio di Fumo", 6, "Nube di Fuliggine", 9);
                case MERCURIO -> nemico("Verme Cieco", elemento, 34,
                        "Morso", 5, "Stretta", 9);
                case SALE -> nemico("Ragno Bianco", elemento, 30,
                        "Morso", 5, "Puntura", 10);
                case NEUTRO -> throw nessunNemicoNeutro();
            };
            case LABORATORIO -> switch (elemento) {
                case ZOLFO -> nemico("Cane a Due Teste", elemento, 45,
                        "Morso", 8, "Doppio Morso", 14);
                case MERCURIO -> nemico("Omuncolo", elemento, 40,
                        "Graffio", 7, "Vapore di Mercurio", 13);
                case SALE -> nemico("Manichino di Gesso", elemento, 50,
                        "Pugno", 7, "Schianto", 12);
                case NEUTRO -> throw nessunNemicoNeutro();
            };
            case FORNACE -> switch (elemento) {
                case ZOLFO -> nemico("Divoratore di Cenere", elemento, 60,
                        "Morso Rovente", 11, "Fiammata", 17);
                case MERCURIO -> nemico("Apprendista Corrotto", elemento, 55,
                        "Fiala Rubata", 10, "Mercurio Bollente", 17);
                case SALE -> nemico("Mummia di Sale", elemento, 65,
                        "Colpo di Bende", 10, "Sale negli Occhi", 16);
                case NEUTRO -> throw nessunNemicoNeutro();
            };
        };
    }

    /**
     * Ogni nemico comune ha una mossa gratuita e una più forte che costa reagenti,
     * entrambe del suo elemento.
     */
    private Nemico nemico(String nome, Elemento elemento, int vita,
                          String mossaBase, int dannoBase, String mossaForte, int dannoForte) {
        List<Azione> azioni = List.of(
                new Colpo(mossaBase, 0, dannoBase, elemento),
                new Colpo(mossaForte, COSTO_MOSSA_FORTE, dannoForte, elemento));
        return new NemicoComune(nome, elemento, vita, REAGENTI_NEMICO, azioni, caso);
    }

    private static IllegalArgumentException nessunNemicoNeutro() {
        return new IllegalArgumentException("Non esistono nemici comuni neutri");
    }
}
