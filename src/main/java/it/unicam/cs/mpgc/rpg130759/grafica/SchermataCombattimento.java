package it.unicam.cs.mpgc.rpg130759.grafica;

import it.unicam.cs.mpgc.rpg130759.modello.Alchimista;
import it.unicam.cs.mpgc.rpg130759.modello.Azione;
import it.unicam.cs.mpgc.rpg130759.modello.Combattente;
import it.unicam.cs.mpgc.rpg130759.modello.Combattimento;
import it.unicam.cs.mpgc.rpg130759.modello.Effetto;
import it.unicam.cs.mpgc.rpg130759.modello.Elemento;
import it.unicam.cs.mpgc.rpg130759.modello.Nemico;
import it.unicam.cs.mpgc.rpg130759.modello.Oggetto;
import it.unicam.cs.mpgc.rpg130759.modello.Reliquia;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Mostra uno scontro: il nemico in alto, l'alchimista in basso, il registro
 * a destra, un pulsante per ogni mossa e uno per ogni oggetto dell'inventario.
 * Non contiene regole del gioco: passa la mossa o l'oggetto scelto
 * al combattimento e poi rilegge lo stato dal modello.
 * A scontro finito compare il pulsante per andare avanti.
 */
public class SchermataCombattimento {
    private static final int LARGHEZZA_REGISTRO = 320;
    private static final int LARGHEZZA_BARRA = 300;
    private static final String STILE_NEMICO_NASCOSTO =
            "-fx-border-color: #888888; -fx-border-style: dashed; -fx-border-radius: 8;";

    private final Combattimento combattimento;
    private final Runnable allaFine;
    private final BorderPane radice = new BorderPane();
    private final VBox riquadroNemico = new VBox(Aspetto.SPAZIO / 2);
    private final ProgressBar vitaNemico = new ProgressBar();
    private final Label datiNemico = new Label();
    private final Label elementoNemico = new Label();
    private final ProgressBar vitaAlchimista = new ProgressBar();
    private final Label datiAlchimista = new Label();
    private final ListView<String> registro = new ListView<>();
    private final Map<Azione, Button> pulsanti = new LinkedHashMap<>();
    private final FlowPane rigaMosse = new FlowPane(Aspetto.SPAZIO, Aspetto.SPAZIO);
    private final FlowPane rigaOggetti = new FlowPane(Aspetto.SPAZIO, Aspetto.SPAZIO);
    private final VBox riepilogo = new VBox(Aspetto.SPAZIO / 2);
    private final Label esito = new Label();
    private final Label statistiche = new Label();
    private final Button continua = new Button("Continua");

    /**
     * Costruisce la schermata per uno scontro e la mostra nello stato iniziale.
     *
     * @param combattimento lo scontro da mostrare
     * @param titolo dove si svolge lo scontro, per esempio "Piano 4 - Cantine - Guardiano"
     * @param allaFine cosa fare appena lo scontro finisce, prima che il giocatore prema "Continua"
     * @param alTermine cosa fare quando, a scontro finito, il giocatore preme "Continua"
     */
    public SchermataCombattimento(Combattimento combattimento, String titolo,
                                  Runnable allaFine, Runnable alTermine) {
        this.combattimento = Objects.requireNonNull(combattimento, "Il combattimento è obbligatorio");
        this.allaFine = Objects.requireNonNull(allaFine);
        Objects.requireNonNull(alTermine);
        continua.setOnAction(evento -> alTermine.run());
        radice.setPadding(new Insets(Aspetto.SPAZIO));
        Label etichettaTitolo = new Label(Objects.requireNonNull(titolo));
        etichettaTitolo.setStyle(Aspetto.STILE_NOME);
        radice.setTop(etichettaTitolo);
        radice.setCenter(creaCentro());
        radice.setRight(creaRegistro());
        radice.setBottom(creaFondo());
        aggiorna();
    }

    /**
     * @return il contenuto da mettere nella finestra
     */
    public Parent getRadice() {
        return radice;
    }

    private VBox creaCentro() {
        Nemico nemico = combattimento.getNemico();
        Label nomeNemico = new Label(nemico.getNome());
        nomeNemico.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        vitaNemico.setPrefWidth(LARGHEZZA_BARRA);
        riquadroNemico.getChildren().addAll(nomeNemico, elementoNemico, vitaNemico, datiNemico);
        riquadroNemico.setAlignment(Pos.CENTER);
        riquadroNemico.setPadding(new Insets(Aspetto.SPAZIO * 2));

        Alchimista alchimista = combattimento.getAlchimista();
        Label nomeAlchimista = new Label(alchimista.getNome());
        nomeAlchimista.setStyle(Aspetto.STILE_NOME);
        Label livello = new Label(Aspetto.testoLivello(alchimista) + "   Monete " + alchimista.getMonete());
        vitaAlchimista.setPrefWidth(LARGHEZZA_BARRA);
        VBox riquadroAlchimista = new VBox(Aspetto.SPAZIO / 2,
                nomeAlchimista, livello, vitaAlchimista, datiAlchimista);
        if (!alchimista.getReliquie().isEmpty()) {
            riquadroAlchimista.getChildren().add(creaReliquie(alchimista));
        }
        riquadroAlchimista.setAlignment(Pos.CENTER);

        VBox centro = new VBox(Aspetto.SPAZIO * 2, riquadroNemico, creaLegenda(), riquadroAlchimista);
        centro.setAlignment(Pos.CENTER);
        centro.setPadding(new Insets(0, Aspetto.SPAZIO, 0, 0));
        return centro;
    }

    /**
     * Spiega al giocatore quale colore corrisponde a quale principio,
     * così quando l'elemento del nemico viene scoperto lo riconosce.
     */
    private HBox creaLegenda() {
        HBox legenda = new HBox(Aspetto.SPAZIO);
        legenda.setAlignment(Pos.CENTER);
        for (Elemento elemento : List.of(Elemento.ZOLFO, Elemento.MERCURIO, Elemento.SALE)) {
            Label voce = new Label(elemento.getNome());
            voce.setPadding(new Insets(2, 8, 2, 8));
            voce.setStyle("-fx-background-color: " + Aspetto.coloreDi(elemento) + "; -fx-background-radius: 4;");
            legenda.getChildren().add(voce);
        }
        return legenda;
    }

    /**
     * Elenca le reliquie dell'alchimista; passando il mouse sopra si legge cosa fanno.
     */
    private static Label creaReliquie(Alchimista alchimista) {
        List<String> nomi = new ArrayList<>();
        List<String> descrizioni = new ArrayList<>();
        for (Reliquia reliquia : alchimista.getReliquie()) {
            nomi.add(reliquia.getNome());
            descrizioni.add(reliquia.getNome() + ": " + reliquia.getDescrizione());
        }
        Label reliquie = new Label("Reliquie: " + String.join(", ", nomi));
        reliquie.setTooltip(new Tooltip(String.join("\n", descrizioni)));
        return reliquie;
    }

    /**
     * Il registro usa celle che vanno a capo, così le frasi lunghe restano
     * dentro il riquadro invece di uscire di lato.
     */
    private ListView<String> creaRegistro() {
        registro.setPrefWidth(LARGHEZZA_REGISTRO);
        registro.setFocusTraversable(false);
        registro.setCellFactory(lista -> new CellaCheVaACapo());
        return registro;
    }

    /**
     * Una riga del registro. La larghezza preferita a zero impedisce alla cella
     * di allargarsi per far stare la frase: la cella resta larga quanto la lista
     * e il testo va a capo.
     */
    private static class CellaCheVaACapo extends ListCell<String> {
        CellaCheVaACapo() {
            setWrapText(true);
            setPrefWidth(0);
        }

        @Override
        protected void updateItem(String frase, boolean vuota) {
            super.updateItem(frase, vuota);
            setText(vuota ? null : frase);
        }
    }

    /**
     * In fondo ci sono due parti che si alternano: durante lo scontro i pulsanti
     * delle mosse e degli oggetti, a scontro finito il riepilogo con le statistiche e "Continua".
     */
    private VBox creaFondo() {
        rigaMosse.setAlignment(Pos.CENTER);
        for (Azione azione : combattimento.getAlchimista().getAzioni()) {
            Button pulsante = new Button(testoDi(azione));
            pulsante.setTooltip(new Tooltip(azione.getDescrizione()));
            pulsante.setOnAction(evento -> scegli(azione));
            pulsanti.put(azione, pulsante);
            rigaMosse.getChildren().add(pulsante);
        }
        esito.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        statistiche.setStyle(Aspetto.STILE_TESTO);
        riepilogo.getChildren().addAll(esito, statistiche, continua);
        riepilogo.setAlignment(Pos.CENTER);

        rigaOggetti.setAlignment(Pos.CENTER);
        rigaOggetti.setPadding(new Insets(Aspetto.SPAZIO / 2, 0, 0, 0));

        VBox fondo = new VBox(rigaMosse, rigaOggetti, riepilogo);
        fondo.setAlignment(Pos.CENTER);
        fondo.setPadding(new Insets(Aspetto.SPAZIO, 0, 0, 0));
        return fondo;
    }

    private void scegli(Azione azione) {
        combattimento.turnoAlchimista(azione);
        if (combattimento.isFinito()) {
            allaFine.run();
        }
        aggiorna();
    }

    private void usa(Oggetto oggetto) {
        combattimento.turnoConOggetto(oggetto);
        if (combattimento.isFinito()) {
            allaFine.run();
        }
        aggiorna();
    }

    /**
     * Un pulsante per ogni tipo di oggetto dell'inventario, con il numero di copie.
     * Va ricostruita dopo ogni turno, perché usando un oggetto le copie diminuiscono.
     */
    private void mostraOggetti() {
        Label etichetta = new Label("Inventario:");
        rigaOggetti.getChildren().setAll(etichetta);
        for (Map.Entry<Oggetto, Integer> voce : Aspetto.contaCopie(combattimento.getAlchimista()).entrySet()) {
            Oggetto oggetto = voce.getKey();
            Button pulsante = new Button(Aspetto.testoOggetto(oggetto, voce.getValue()));
            pulsante.setTooltip(new Tooltip(oggetto.getDescrizione()));
            pulsante.setOnAction(evento -> usa(oggetto));
            rigaOggetti.getChildren().add(pulsante);
        }
    }

    /**
     * Rilegge dal modello vita, reagenti, registro e inventario e attiva solo
     * le mosse che l'alchimista può pagare.
     */
    private void aggiorna() {
        Alchimista alchimista = combattimento.getAlchimista();
        mostraDati(combattimento.getNemico(), vitaNemico, datiNemico);
        mostraDati(alchimista, vitaAlchimista, datiAlchimista);
        mostraElementoNemico();

        registro.getItems().setAll(combattimento.getRegistro());
        registro.scrollTo(registro.getItems().size() - 1);

        for (Map.Entry<Azione, Button> voce : pulsanti.entrySet()) {
            voce.getValue().setText(testoDi(voce.getKey()));
            voce.getValue().setDisable(!combattimento.puoUsare(voce.getKey()));
        }

        mostraOggetti();

        boolean finito = combattimento.isFinito();
        mostra(rigaMosse, !finito);
        mostra(rigaOggetti, !finito && !alchimista.getInventario().isEmpty());
        mostra(riepilogo, finito);
        if (finito) {
            esito.setText(combattimento.isVinto() ? "Hai vinto lo scontro" : "Hai perso lo scontro");
            statistiche.setText("Turni " + combattimento.getTurni()
                    + "   Danni inflitti " + combattimento.getDannoInflitto()
                    + "   Danni subiti " + combattimento.getDannoSubito()
                    + "   Reagenti spesi " + combattimento.getReagentiSpesi());
        }
    }

    /**
     * Mostra o nasconde una parte della schermata; quando è nascosta
     * non occupa nemmeno spazio, così l'altra parte prende il suo posto.
     */
    private static void mostra(Node parte, boolean visibile) {
        parte.setVisible(visibile);
        parte.setManaged(visibile);
    }

    /**
     * Finché il combattimento non lo rivela, il riquadro del nemico resta
     * senza colore e l'elemento è un punto di domanda.
     * Se il combattimento lo permette, mostra anche la prossima forma.
     */
    private void mostraElementoNemico() {
        if (combattimento.isElementoNemicoRivelato()) {
            Elemento elemento = combattimento.getNemico().getElemento();
            String testo = "Elemento: " + elemento.getNome();
            Optional<Elemento> prossimo = combattimento.getProssimoElementoNemicoVisibile();
            if (prossimo.isPresent()) {
                testo += " (prossima forma: " + prossimo.get().getNome() + ")";
            }
            elementoNemico.setText(testo);
            riquadroNemico.setStyle("-fx-background-color: " + Aspetto.coloreDi(elemento)
                    + "; -fx-background-radius: 8;");
        } else {
            elementoNemico.setText("Elemento: ?");
            riquadroNemico.setStyle(STILE_NEMICO_NASCOSTO);
        }
    }

    private static void mostraDati(Combattente combattente, ProgressBar barra, Label dati) {
        barra.setProgress((double) combattente.getVita() / combattente.getVitaMassima());
        String testo = "Vita " + combattente.getVita() + "/" + combattente.getVitaMassima()
                + "   Reagenti " + combattente.getReagenti() + "/" + combattente.getReagentiMassimi();
        for (Effetto effetto : combattente.getEffetti()) {
            testo += "   " + effetto.getNome() + " (" + effetto.getTurniRimasti() + ")";
        }
        dati.setText(testo);
    }

    /**
     * Il testo del pulsante: il nome, il costo se c'è e, per le mosse
     * con un limite, quante volte si possono ancora usare.
     */
    private String testoDi(Azione azione) {
        String testo = azione.getNome();
        if (azione.getCosto() > 0) {
            testo += " (" + azione.getCosto() + ")";
        }
        int usiRimasti = combattimento.getUsiRimasti(azione);
        if (usiRimasti != Azione.SENZA_LIMITE) {
            testo += " [" + usiRimasti + " su " + azione.getUsiPerScontro() + "]";
        }
        return testo;
    }
}
