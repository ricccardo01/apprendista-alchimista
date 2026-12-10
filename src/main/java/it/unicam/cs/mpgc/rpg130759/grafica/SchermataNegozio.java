package it.unicam.cs.mpgc.rpg130759.grafica;

import it.unicam.cs.mpgc.rpg130759.modello.Alchimista;
import it.unicam.cs.mpgc.rpg130759.modello.Oggetto;
import it.unicam.cs.mpgc.rpg130759.modello.Partita;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.Objects;

/**
 * L'incontro con il mercante dopo ogni guardiano: mostra le monete, l'inventario
 * e gli oggetti in vendita, ognuno con il pulsante per comprarlo.
 * Le regole dell'acquisto le controlla la partita: la schermata attiva
 * solo i pulsanti degli oggetti che l'alchimista può comprare.
 */
public class SchermataNegozio {
    private static final int LARGHEZZA_RIQUADRO = 240;
    private static final String STILE_RIQUADRO =
            "-fx-border-color: #888888; -fx-border-radius: 8; -fx-padding: 12;";
    private static final String STILE_NOME = "-fx-font-size: 16px; -fx-font-weight: bold;";

    private final Partita partita;
    private final VBox radice = new VBox(Aspetto.SPAZIO);
    private final Label stato = new Label();
    private final HBox offerta = new HBox(Aspetto.SPAZIO * 2);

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
        offerta.setAlignment(Pos.CENTER);

        Button prosegui = new Button("Prosegui");
        prosegui.setOnAction(evento -> alProseguire.run());

        radice.getChildren().addAll(titolo, testo, stato, offerta, prosegui);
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

    /**
     * Rilegge monete e inventario e ricostruisce l'offerta,
     * attivando solo gli oggetti che l'alchimista può comprare.
     */
    private void aggiorna() {
        Alchimista alchimista = partita.getAlchimista();
        String testo = "Monete " + alchimista.getMonete() + "   Inventario "
                + alchimista.getInventario().size() + " su " + Alchimista.MASSIMO_OGGETTI;
        if (!alchimista.getInventario().isEmpty()) {
            testo += ": " + Aspetto.testoInventario(alchimista);
        }
        stato.setText(testo);

        offerta.getChildren().clear();
        for (Oggetto oggetto : partita.getMercante().getOfferta()) {
            Button compra = new Button("Compra");
            compra.setDisable(!partita.getMercante().puoComprare(alchimista, oggetto));
            compra.setOnAction(evento -> compra(oggetto));
            offerta.getChildren().add(creaRiquadro(oggetto, compra));
        }
    }

    private static VBox creaRiquadro(Oggetto oggetto, Button pulsante) {
        Label nome = new Label(oggetto.getNome());
        nome.setStyle(STILE_NOME);
        Label prezzo = new Label("Prezzo: " + oggetto.getPrezzo() + " monete");
        Label descrizione = new Label(oggetto.getDescrizione());
        descrizione.setWrapText(true);
        VBox riquadro = new VBox(Aspetto.SPAZIO / 2, nome, prezzo, descrizione, pulsante);
        riquadro.setAlignment(Pos.TOP_CENTER);
        riquadro.setPrefWidth(LARGHEZZA_RIQUADRO);
        riquadro.setStyle(STILE_RIQUADRO);
        return riquadro;
    }
}
