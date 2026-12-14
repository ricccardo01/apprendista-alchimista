package it.unicam.cs.mpgc.rpg130759.grafica;

import it.unicam.cs.mpgc.rpg130759.modello.Alchimista;
import it.unicam.cs.mpgc.rpg130759.modello.GeneratoreNemiciPerZona;
import it.unicam.cs.mpgc.rpg130759.modello.Mercante;
import it.unicam.cs.mpgc.rpg130759.modello.Partita;
import it.unicam.cs.mpgc.rpg130759.modello.Reliquia;
import it.unicam.cs.mpgc.rpg130759.modello.Ricettario;
import it.unicam.cs.mpgc.rpg130759.modello.StatoPartita;
import it.unicam.cs.mpgc.rpg130759.modello.Zona;
import it.unicam.cs.mpgc.rpg130759.persistenza.GestoreSalvataggi;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;

import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * Decide quale schermata mostrare nella finestra. Le schermate non si conoscono
 * tra loro: quando il giocatore vuole andare avanti avvisano il navigatore,
 * che sceglie la schermata successiva in base allo stato della partita.
 * Salva la partita prima di ogni scontro, dopo l'eventuale scelta di una formula
 * e l'eventuale visita al mercante, e cancella il salvataggio
 * appena la partita finisce, così non si può continuare una partita finita.
 */
public class Navigatore {
    private final Scene scena;
    private final GestoreSalvataggi salvataggi;
    private Partita partita;

    /**
     * @param scena il contenuto della finestra, che il navigatore sostituisce a ogni cambio
     * @param salvataggi chi salva e carica la partita
     */
    public Navigatore(Scene scena, GestoreSalvataggi salvataggi) {
        this.scena = Objects.requireNonNull(scena, "La scena è obbligatoria");
        this.salvataggi = Objects.requireNonNull(salvataggi, "Il gestore dei salvataggi è obbligatorio");
    }

    /**
     * Mostra il menu iniziale, con "Continua" se c'è una partita salvata.
     */
    public void mostraMenu() {
        scena.setRoot(new SchermataMenu(salvataggi.carica(), this::continuaPartita,
                this::iniziaPartita, Platform::exit).getRadice());
    }

    /**
     * Salva subito la partita nuova, così sostituisce quella salvata in precedenza.
     */
    private void iniziaPartita(String nome) {
        Random caso = new Random();
        long seme = caso.nextLong();
        partita = new Partita(new Alchimista(nome), new GeneratoreNemiciPerZona(seme),
                new Ricettario(caso), new Mercante(seme));
        iniziaScontro();
    }

    private void continuaPartita(Partita salvata) {
        partita = salvata;
        mostraCombattimento();
    }

    private void mostraCombattimento() {
        scena.setRoot(new SchermataCombattimento(partita.getCombattimento(), titoloDelPiano(),
                this::allaFineDelloScontro, this::dopoLoScontro).getRadice());
    }

    /**
     * Il piano e la zona dello scontro, con un avviso se si affronta il guardiano.
     */
    private String titoloDelPiano() {
        String titolo = "Piano " + partita.getPiano() + " - " + Aspetto.luogoDi(partita);
        if (!partita.isNellaCameraDelSigillo() && Zona.isPianoDelGuardiano(partita.getPiano())) {
            titolo += " - Guardiano";
        }
        return titolo;
    }

    /**
     * Se lo scontro ha chiuso la partita cancella subito il salvataggio:
     * chiudendo la finestra prima di "Continua" non si può riprovare il piano.
     */
    private void allaFineDelloScontro() {
        if (partita.getStato() != StatoPartita.IN_CORSO) {
            cancellaSalvataggio();
        }
    }

    /**
     * Se la partita è finita mostra la schermata finale, altrimenti fa scendere
     * l'alchimista al piano successivo e mostra quanto ha recuperato.
     * Il recupero è contato senza la vita e i reagenti dati dal livello nuovo,
     * che crescono insieme ai massimi e la schermata annuncia a parte.
     * Le reliquie nuove si trovano confrontando quelle dell'alchimista prima e dopo:
     * chi le assegna è la partita, il navigatore non ripete la sua regola.
     */
    private void dopoLoScontro() {
        if (partita.getStato() != StatoPartita.IN_CORSO) {
            scena.setRoot(new SchermataFinale(partita, this::mostraMenu).getRadice());
            return;
        }
        Alchimista alchimista = partita.getAlchimista();
        int livelloPrima = alchimista.getLivello();
        int vitaPrima = alchimista.getVita();
        int vitaMassimaPrima = alchimista.getVitaMassima();
        int reagentiPrima = alchimista.getReagenti();
        int reagentiMassimiPrima = alchimista.getReagentiMassimi();
        Set<Reliquia> reliquiePrima = Set.copyOf(alchimista.getReliquie());
        partita.passaAlPianoSuccessivo();
        List<Reliquia> reliquieNuove = new ArrayList<>(alchimista.getReliquie());
        reliquieNuove.removeAll(reliquiePrima);
        int vitaDalLivello = alchimista.getVitaMassima() - vitaMassimaPrima;
        int reagentiDalLivello = alchimista.getReagentiMassimi() - reagentiMassimiPrima;
        int vitaRecuperata = alchimista.getVita() - vitaPrima - vitaDalLivello;
        int reagentiRecuperati = alchimista.getReagenti() - reagentiPrima - reagentiDalLivello;
        boolean salitoDiLivello = alchimista.getLivello() > livelloPrima;
        Runnable avanti = partita.getProposte().isEmpty() ? this::versoLoScontro : this::mostraNuovaFormula;
        scena.setRoot(new SchermataTraPiani(partita, salitoDiLivello, reliquieNuove, vitaRecuperata,
                reagentiRecuperati, avanti).getRadice());
    }

    private void mostraNuovaFormula() {
        scena.setRoot(new SchermataNuovaFormula(partita, this::versoLoScontro).getRadice());
    }

    /**
     * Dopo la schermata tra i piani e l'eventuale formula nuova: se nel piano
     * c'è il mercante si passa prima da lui, altrimenti si va subito allo scontro.
     */
    private void versoLoScontro() {
        if (partita.isMercantePresente()) {
            scena.setRoot(new SchermataNegozio(partita, this::iniziaScontro).getRadice());
        } else {
            iniziaScontro();
        }
    }

    /**
     * Salva e mostra lo scontro del piano. Tra un piano e l'altro si arriva qui
     * solo dopo l'eventuale scelta della formula e gli acquisti dal mercante:
     * le proposte non vengono salvate, quindi chi chiude il gioco prima
     * rigioca il piano appena vinto; gli acquisti invece finiscono nel salvataggio.
     */
    private void iniziaScontro() {
        salva();
        mostraCombattimento();
    }

    /**
     * Se il salvataggio non riesce il gioco va avanti lo stesso, ma il giocatore viene avvisato.
     */
    private void salva() {
        try {
            salvataggi.salva(partita);
        } catch (UncheckedIOException e) {
            avvisa("Non è stato possibile salvare la partita. Puoi continuare a giocare, "
                    + "ma se chiudi il gioco i progressi di questo piano andranno persi.");
        }
    }

    private void cancellaSalvataggio() {
        try {
            salvataggi.cancella();
        } catch (UncheckedIOException e) {
            avvisa("Non è stato possibile cancellare il salvataggio della partita finita.");
        }
    }

    private static void avvisa(String messaggio) {
        Alert avviso = new Alert(Alert.AlertType.WARNING, messaggio);
        avviso.setHeaderText(null);
        avviso.showAndWait();
    }
}
