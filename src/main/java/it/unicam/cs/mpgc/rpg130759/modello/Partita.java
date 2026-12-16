package it.unicam.cs.mpgc.rpg130759.modello;

import java.util.List;
import java.util.Objects;

/**
 * Una partita intera: l'alchimista scende piano per piano e a ogni piano
 * affronta uno scontro, fino alla Camera del Sigillo sotto l'ultima zona:
 * battendo il nemico che la custodisce vince la partita. Tra un piano e l'altro guadagna esperienza
 * e monete, recupera parte della vita e metà dei reagenti e, se sale di livello, può imparare
 * una delle formule proposte dal ricettario. Dopo ogni guardiano incontra il mercante.
 * È il punto di partenza per chi mostra il gioco, come la grafica: da qui si arriva
 * anche allo scontro in corso e all'alchimista.
 */
public class Partita {
    private static final double RECUPERO_VITA_TRA_PIANI = 0.35;
    private static final double RECUPERO_REAGENTI_TRA_PIANI = 0.5;

    private final Alchimista alchimista;
    private final GeneratoreNemici generatore;
    private final Ricettario ricettario;
    private final Mercante mercante;
    private int piano;
    private Combattimento combattimento;
    private List<Azione> proposte = List.of();

    /**
     * Inizia la partita dal primo piano, con il suo scontro già pronto.
     *
     * @param alchimista il personaggio del giocatore
     * @param generatore chi decide i nemici dei piani
     * @param ricettario da dove arrivano le formule proposte salendo di livello
     * @param mercante chi vende oggetti e strumenti dopo ogni guardiano
     */
    public Partita(Alchimista alchimista, GeneratoreNemici generatore, Ricettario ricettario,
                   Mercante mercante) {
        this(alchimista, generatore, ricettario, mercante, 1);
    }

    /**
     * Riprende una partita da un certo piano, con lo scontro del piano appena iniziato.
     * Serve per continuare una partita salvata.
     *
     * @param alchimista il personaggio del giocatore
     * @param generatore chi decide i nemici dei piani
     * @param ricettario da dove arrivano le formule proposte salendo di livello
     * @param mercante chi vende oggetti e strumenti dopo ogni guardiano
     * @param piano il piano da cui riprendere, da 1 a {@link Zona#PIANO_DEL_SIGILLO}
     * @throws IllegalArgumentException se il piano non esiste, o se mercante e generatore
     *         non hanno lo stesso seme
     */
    public Partita(Alchimista alchimista, GeneratoreNemici generatore, Ricettario ricettario,
                   Mercante mercante, int piano) {
        this.alchimista = Objects.requireNonNull(alchimista, "L'alchimista è obbligatorio");
        this.generatore = Objects.requireNonNull(generatore, "Il generatore di nemici è obbligatorio");
        this.ricettario = Objects.requireNonNull(ricettario, "Il ricettario è obbligatorio");
        this.mercante = Objects.requireNonNull(mercante, "Il mercante è obbligatorio");
        if (mercante.getSeme() != generatore.getSeme()) {
            throw new IllegalArgumentException("Il mercante e il generatore dei nemici devono avere lo stesso seme");
        }
        if (piano < 1 || piano > Zona.PIANO_DEL_SIGILLO) {
            throw new IllegalArgumentException("Il piano deve essere tra 1 e " + Zona.PIANO_DEL_SIGILLO);
        }
        this.piano = piano;
        this.combattimento = new Combattimento(alchimista, generatore.creaNemico(piano));
    }

    public Alchimista getAlchimista() {
        return alchimista;
    }

    public int getPiano() {
        return piano;
    }

    /**
     * Una partita ha un seme solo: decide i nemici e anche gli strumenti del mercante,
     * per questo il costruttore rifiuta un mercante con un seme diverso da quello del generatore.
     *
     * @return il seme del generatore dei nemici, da salvare per ricreare la partita uguale
     */
    public long getSeme() {
        return generatore.getSeme();
    }

    /**
     * @return true se l'alchimista è arrivato alla Camera del Sigillo, l'ultimo piano
     */
    public boolean isNellaCameraDelSigillo() {
        return piano == Zona.PIANO_DEL_SIGILLO;
    }

    /**
     * @return la zona del piano attuale
     * @throws IllegalStateException nella Camera del Sigillo, che non appartiene a nessuna zona
     */
    public Zona getZona() {
        if (isNellaCameraDelSigillo()) {
            throw new IllegalStateException("La Camera del Sigillo non appartiene a nessuna zona");
        }
        return Zona.delPiano(piano);
    }

    public Combattimento getCombattimento() {
        return combattimento;
    }

    /**
     * La partita è persa se l'alchimista è sconfitto, vinta se ha superato
     * lo scontro della Camera del Sigillo.
     *
     * @return lo stato attuale della partita
     */
    public StatoPartita getStato() {
        if (alchimista.isSconfitto()) {
            return StatoPartita.PERSA;
        }
        if (isNellaCameraDelSigillo() && combattimento.isVinto()) {
            return StatoPartita.VINTA;
        }
        return StatoPartita.IN_CORSO;
    }

    /**
     * Scende al piano successivo: l'alchimista guadagna l'esperienza e le monete dello scontro vinto
     * e la reliquia del nemico, se ne lasciava una, perde gli effetti dello scontro,
     * ritrova il Cuore di Piombo pronto, recupera una parte della vita massima e metà
     * dei reagenti massimi, poi inizia lo scontro con il nuovo nemico.
     * Se l'alchimista è salito di livello prepara le formule da proporgli;
     * le proposte non scelte prima di scendere ancora vanno perse.
     *
     * @throws IllegalStateException se lo scontro del piano non è vinto o la partita è finita
     */
    public void passaAlPianoSuccessivo() {
        if (getStato() != StatoPartita.IN_CORSO) {
            throw new IllegalStateException("La partita è finita");
        }
        if (!combattimento.isVinto()) {
            throw new IllegalStateException("Lo scontro del piano non è ancora vinto");
        }
        boolean salito = alchimista.aggiungiEsperienza(Zona.esperienzaDelPiano(piano));
        proposte = salito ? ricettario.proponi(alchimista) : List.of();
        alchimista.aggiungiMonete(Zona.moneteDelPiano(piano));
        combattimento.getNemico().getReliquia().ifPresent(alchimista::ottieniReliquia);
        alchimista.rimuoviEffetti();
        alchimista.ricaricaCuoreDiPiombo();
        alchimista.cura((int) Math.round(alchimista.getVitaMassima() * RECUPERO_VITA_TRA_PIANI));
        alchimista.recuperaReagenti(
                (int) Math.round(alchimista.getReagentiMassimi() * RECUPERO_REAGENTI_TRA_PIANI));
        piano++;
        combattimento = new Combattimento(alchimista, generatore.creaNemico(piano));
    }

    /**
     * @return le formule proposte dopo l'ultimo livello guadagnato, in una lista
     *         non modificabile; vuota se non c'è niente da scegliere
     */
    public List<Azione> getProposte() {
        return proposte;
    }

    /**
     * Impara una delle formule proposte, se l'alchimista ha ancora spazio.
     *
     * @param nuova una delle formule proposte
     * @throws IllegalArgumentException se la formula non è tra le proposte
     * @throws IllegalStateException se l'alchimista conosce già il massimo delle formule
     */
    public void imparaFormula(Azione nuova) {
        controllaProposta(nuova);
        alchimista.impara(nuova);
        proposte = List.of();
    }

    /**
     * Impara una delle formule proposte dimenticandone una che l'alchimista conosce.
     *
     * @param nuova una delle formule proposte
     * @param dimenticata la formula da dimenticare
     * @throws IllegalArgumentException se la nuova non è tra le proposte
     *         o la vecchia non è conosciuta
     */
    public void imparaFormulaAlPostoDi(Azione nuova, Azione dimenticata) {
        controllaProposta(nuova);
        alchimista.sostituisci(dimenticata, nuova);
        proposte = List.of();
    }

    /**
     * Rinuncia alle formule proposte: l'alchimista tiene quelle che conosce.
     */
    public void rinunciaAllaFormula() {
        proposte = List.of();
    }

    public Mercante getMercante() {
        return mercante;
    }

    /**
     * Il mercante aspetta all'ingresso del piano che segue ogni guardiano:
     * si può comprare finché lo scontro del piano non è iniziato.
     *
     * @return true se adesso si può comprare dal mercante
     */
    public boolean isMercantePresente() {
        return piano > 1 && Zona.isPianoDelGuardiano(piano - 1) && combattimento.getTurni() == 0;
    }

    /**
     * Compra un oggetto dal mercante.
     *
     * @param oggetto un oggetto in vendita
     * @throws IllegalStateException se il mercante non c'è, o mancano monete o spazio nell'inventario
     * @throws IllegalArgumentException se il mercante non vende l'oggetto
     */
    public void compra(Oggetto oggetto) {
        if (!isMercantePresente()) {
            throw new IllegalStateException("Il mercante non è qui");
        }
        mercante.vendi(oggetto, alchimista);
    }

    /**
     * @return gli strumenti che il mercante vende in questa visita;
     *         una lista vuota se il mercante non c'è
     */
    public List<Strumento> getStrumentiInVendita() {
        if (!isMercantePresente()) {
            return List.of();
        }
        return mercante.getStrumentiDopo(zonaSuperata());
    }

    /**
     * Compra uno strumento dal mercante: l'alchimista lo impugna subito al posto del suo.
     *
     * @param strumento uno degli strumenti in vendita
     * @throws IllegalStateException se il mercante non c'è, mancano le monete o lo strumento è già in mano
     * @throws IllegalArgumentException se il mercante non vende lo strumento in questa visita
     */
    public void compraStrumento(Strumento strumento) {
        if (!isMercantePresente()) {
            throw new IllegalStateException("Il mercante non è qui");
        }
        mercante.vendiStrumento(strumento, zonaSuperata(), alchimista);
    }

    /**
     * La zona del guardiano appena battuto: il mercante arriva nel piano che lo segue.
     */
    private Zona zonaSuperata() {
        return Zona.delPiano(piano - 1);
    }

    private void controllaProposta(Azione formula) {
        if (!proposte.contains(formula)) {
            throw new IllegalArgumentException("La formula non è tra quelle proposte");
        }
    }
}
