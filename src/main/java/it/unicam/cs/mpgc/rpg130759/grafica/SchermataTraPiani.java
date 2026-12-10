package it.unicam.cs.mpgc.rpg130759.grafica;

import it.unicam.cs.mpgc.rpg130759.modello.Alchimista;
import it.unicam.cs.mpgc.rpg130759.modello.Partita;
import it.unicam.cs.mpgc.rpg130759.modello.Reliquia;
import it.unicam.cs.mpgc.rpg130759.modello.Zona;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Objects;

/**
 * La pausa tra uno scontro e l'altro: dice quale piano è stato superato,
 * se l'alchimista è salito di livello o ha ottenuto una reliquia, quanto ha recuperato e se sta entrando
 * in una nuova zona. Va mostrata dopo che la partita è già passata al piano successivo.
 */
public class SchermataTraPiani {
    private final VBox radice = new VBox(Aspetto.SPAZIO);

    /**
     * @param partita la partita, già passata al nuovo piano
     * @param salitoDiLivello true se l'alchimista è appena salito di livello
     * @param reliquieNuove le reliquie appena ottenute, di solito nessuna
     * @param vitaRecuperata i punti vita recuperati riposando, senza quelli dati dal livello
     * @param reagentiRecuperati i reagenti recuperati riposando, senza quelli dati dal livello
     * @param alProseguire cosa fare quando il giocatore preme il pulsante per andare avanti
     */
    public SchermataTraPiani(Partita partita, boolean salitoDiLivello, List<Reliquia> reliquieNuove,
                             int vitaRecuperata, int reagentiRecuperati, Runnable alProseguire) {
        Objects.requireNonNull(partita);
        Objects.requireNonNull(reliquieNuove);
        Objects.requireNonNull(alProseguire);
        int piano = partita.getPiano();
        Alchimista alchimista = partita.getAlchimista();

        Label titolo = new Label("Piano " + (piano - 1) + " superato");
        titolo.setStyle(Aspetto.STILE_TITOLO);
        radice.getChildren().add(titolo);
        if (salitoDiLivello) {
            Label livelloNuovo = new Label("Livello " + alchimista.getLivello()
                    + " raggiunto: vita e reagenti massimi aumentano.");
            livelloNuovo.setStyle(Aspetto.STILE_TESTO + " -fx-font-weight: bold;");
            radice.getChildren().add(livelloNuovo);
        }
        for (Reliquia reliquia : reliquieNuove) {
            Label nome = new Label("Reliquia ottenuta: " + reliquia.getNome());
            nome.setStyle(Aspetto.STILE_TESTO + " -fx-font-weight: bold;");
            Label descrizione = new Label(reliquia.getDescrizione());
            descrizione.setStyle(Aspetto.STILE_TESTO);
            radice.getChildren().addAll(nome, descrizione);
        }
        Label recupero = new Label("Ti riposi e recuperi " + vitaRecuperata + " punti vita e "
                + reagentiRecuperati + " reagenti.");
        Label stato = new Label("Vita " + alchimista.getVita() + "/" + alchimista.getVitaMassima()
                + "   Reagenti " + alchimista.getReagenti() + "/" + alchimista.getReagentiMassimi()
                + "   Monete " + alchimista.getMonete());
        Label livello = new Label(Aspetto.testoLivello(alchimista));
        Label zona = new Label(testoZona(piano));
        for (Label testo : new Label[] {recupero, stato, livello, zona}) {
            testo.setStyle(Aspetto.STILE_TESTO);
        }

        Button avanti = new Button(testoPulsante(partita));
        avanti.setOnAction(evento -> alProseguire.run());

        radice.getChildren().addAll(recupero, stato, livello, zona, avanti);
        radice.setAlignment(Pos.CENTER);
    }

    /**
     * @return il contenuto da mettere nella finestra
     */
    public Parent getRadice() {
        return radice;
    }

    /**
     * Il pulsante dice cosa viene dopo: la formula nuova, il mercante o lo scontro.
     */
    private static String testoPulsante(Partita partita) {
        if (!partita.getProposte().isEmpty()) {
            return "Scegli una formula nuova";
        }
        if (partita.isMercantePresente()) {
            return "Incontra il mercante";
        }
        return "Scendi al piano " + partita.getPiano();
    }

    /**
     * Se il nuovo piano è il primo della sua zona annuncia il cambio di zona,
     * se è quello del guardiano avvisa il giocatore; prima della Camera del Sigillo
     * racconta la porta che le tre reliquie aprono.
     */
    private static String testoZona(int piano) {
        if (piano == Zona.PIANO_DEL_SIGILLO) {
            return "Le tre reliquie aprono la porta della " + Aspetto.CAMERA_DEL_SIGILLO
                    + ". Dentro ti aspetta l'ultimo nemico.";
        }
        String zonaAttuale = Aspetto.nomeDi(Zona.delPiano(piano));
        if (Zona.posizioneNellaZona(piano) == 0) {
            return "Entri in una nuova zona: " + zonaAttuale;
        }
        if (Zona.isPianoDelGuardiano(piano)) {
            return "Zona: " + zonaAttuale + ". Nel prossimo piano ti aspetta il guardiano.";
        }
        return "Zona: " + zonaAttuale;
    }
}
