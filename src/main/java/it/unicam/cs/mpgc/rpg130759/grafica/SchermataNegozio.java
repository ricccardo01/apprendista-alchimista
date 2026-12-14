package it.unicam.cs.mpgc.rpg130759.grafica;

import it.unicam.cs.mpgc.rpg130759.modello.Alchimista;
import it.unicam.cs.mpgc.rpg130759.modello.Mercante;
import it.unicam.cs.mpgc.rpg130759.modello.Oggetto;
import it.unicam.cs.mpgc.rpg130759.modello.Partita;
import it.unicam.cs.mpgc.rpg130759.modello.Strumento;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Objects;

/**
 * L'incontro con il mercante dopo ogni guardiano: mostra le monete, l'inventario
 * e lo strumento in mano, poi le pozioni e gli strumenti in vendita,
 * ognuno con il pulsante per comprarlo.
 * Le regole dell'acquisto le controlla la partita: la schermata attiva
 * solo i pulsanti di ciò che l'alchimista può comprare.
 */
public class SchermataNegozio {
    private static final int LARGHEZZA_RIQUADRO = 240;
    private static final String STILE_RIQUADRO =
            "-fx-border-color: #888888; -fx-border-radius: 8; -fx-padding: 12;";
    private static final String STILE_NOME = "-fx-font-size: 16px; -fx-font-weight: bold;";

    private final Partita partita;
    private final VBox radice = new VBox(Aspetto.SPAZIO);
    private final Label stato = new Label();
    private final HBox pozioni = new HBox(Aspetto.SPAZIO * 2);
    private final HBox strumenti = new HBox(Aspetto.SPAZIO * 2);

    /**
     * @param partita la partita, all'ingresso di un piano in cui c'è il mercante
     * @param alProseguire cosa fare quando il giocatore lascia il mercante
     */
    public SchermataNegozio(Partita partita, Runnable alProseguire) {
        this.partita = Objects.requireNonNull(partita, "La partita è obbligatoria");
        Objects.requireNonNull(alProseguire);

        Label titolo = new Label("Il mercante errante");
        titolo.setStyle(Aspetto.STILE_TITOLO);
        Label testo = new Label("Un mercante ha seguito le tue tracce fin qui. Puoi comprare qualcosa prima di scendere.");
        testo.setStyle(Aspetto.STILE_TESTO);
        stato.setStyle(Aspetto.STILE_TESTO);
        stato.setAlignment(Pos.CENTER);
        pozioni.setAlignment(Pos.CENTER);
        strumenti.setAlignment(Pos.CENTER);

        Button prosegui = new Button("Prosegui");
        prosegui.setOnAction(evento -> alProseguire.run());

        radice.getChildren().addAll(titolo, testo, stato, pozioni, strumenti, prosegui);
        radice.setAlignment(Pos.CENTER);
        aggiorna();
    }

    /**
     * @return il contenuto da mettere nella finestra
     */
    public Parent getRadice() {
        return radice;
    }

    private void compra(Oggetto oggetto) {
        partita.compra(oggetto);
        aggiorna();
    }

    private void compra(Strumento strumento) {
        partita.compraStrumento(strumento);
        aggiorna();
    }

    /**
     * Rilegge monete, inventario e strumento e ricostruisce i riquadri,
     * attivando solo ciò che l'alchimista può comprare.
     */
    private void aggiorna() {
        Alchimista alchimista = partita.getAlchimista();
        Mercante mercante = partita.getMercante();
        String testo = "Monete " + alchimista.getMonete() + "   Inventario "
                + alchimista.getInventario().size() + " su " + Alchimista.MASSIMO_OGGETTI;
        if (!alchimista.getInventario().isEmpty()) {
            testo += ": " + Aspetto.testoInventario(alchimista);
        }
        testo += "\nIn mano: " + alchimista.getStrumento().getNome()
                + ", " + alchimista.getStrumento().getDescrizione();
        stato.setText(testo);

        pozioni.getChildren().clear();
        for (Oggetto oggetto : mercante.getOfferta()) {
            Button compra = new Button("Compra");
            compra.setDisable(!mercante.puoComprare(alchimista, oggetto));
            compra.setOnAction(evento -> compra(oggetto));
            pozioni.getChildren().add(creaRiquadro(oggetto.getNome(), oggetto.getPrezzo(),
                    oggetto.getDescrizione(), compra));
        }

        strumenti.getChildren().clear();
        for (Strumento strumento : partita.getStrumentiInVendita()) {
            boolean inMano = alchimista.getStrumento() == strumento;
            Button compra = new Button(inMano ? "In mano" : "Compra");
            compra.setDisable(!mercante.puoComprare(alchimista, strumento));
            compra.setOnAction(evento -> compra(strumento));
            strumenti.getChildren().add(creaRiquadro(strumento.getNome(), strumento.getPrezzo(),
                    "Attacco base: " + strumento.getDescrizione() + ". Prende il posto dello strumento in mano.",
                    compra));
        }
    }

    private static VBox creaRiquadro(String nome, int prezzo, String descrizione, Button pulsante) {
        Label etichettaNome = new Label(nome);
        etichettaNome.setStyle(STILE_NOME);
        Label etichettaPrezzo = new Label("Prezzo: " + prezzo + " monete");
        Label etichettaDescrizione = new Label(descrizione);
        etichettaDescrizione.setWrapText(true);
        VBox riquadro = new VBox(Aspetto.SPAZIO / 2, etichettaNome, etichettaPrezzo, etichettaDescrizione, pulsante);
        riquadro.setAlignment(Pos.TOP_CENTER);
        riquadro.setPrefWidth(LARGHEZZA_RIQUADRO);
        riquadro.setStyle(STILE_RIQUADRO);
        return riquadro;
    }
}
