package it.unicam.cs.mpgc.rpg130759.modello;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class AzioniTest {

    @Test
    void lAttaccoBaseUsaDannoEdElementoDelloStrumentoESenzaCosto() {
        Strumento guanti = new Strumento("Guanti di prova", 6, Elemento.SALE, 0);
        Azione attacco = new AttaccoBase(guanti);
        Combattente bersaglio = new CombattenteDiProva(Elemento.ZOLFO);

        attacco.esegui(new CombattenteDiProva(Elemento.NEUTRO), bersaglio);

        assertEquals(0, attacco.getCosto());
        assertEquals(38, bersaglio.getVita());
    }

    @Test
    void laFialaColpisceConIlSuoElemento() {
        Azione fiala = new Colpo("Fiala Ardente", 4, 10, Elemento.ZOLFO);
        Combattente bersaglio = new CombattenteDiProva(Elemento.SALE);

        fiala.esegui(new CombattenteDiProva(Elemento.NEUTRO), bersaglio);

        assertEquals(45, bersaglio.getVita());
    }

    @Test
    void laDistillazioneRidaReagentiEVitaSenzaToccareIlBersaglio() {
        Combattente chi = new CombattenteDiProva(Elemento.NEUTRO);
        Combattente bersaglio = new CombattenteDiProva(Elemento.NEUTRO);
        chi.consumaReagenti(10);
        chi.subisciDanno(10);

        new Distillazione().esegui(chi, bersaglio);

        assertEquals(18, chi.getReagenti());
        assertEquals(45, chi.getVita());
        assertEquals(50, bersaglio.getVita());
    }

    @Test
    void valoriNonValidiNelleAzioniNonSonoAmmessi() {
        assertThrows(IllegalArgumentException.class, () -> new Strumento("Rotto", 0, Elemento.NEUTRO, 0));
        assertThrows(IllegalArgumentException.class, () -> new Colpo("Vuota", 4, 0, Elemento.ZOLFO));
        assertThrows(IllegalArgumentException.class, () -> new Colpo("Gratis", -1, 10, Elemento.ZOLFO));
        assertThrows(NullPointerException.class, () -> new AttaccoBase(null));
    }

    @Test
    void leDescrizioniUsanoINumeriVeriDelleAzioni() {
        assertEquals("10 danni (Zolfo)", new Colpo("Fiala Ardente", 5, 10, Elemento.ZOLFO).getDescrizione());
        assertEquals("6 danni (Neutro)",
                new AttaccoBase(new Strumento("Pestello", 6, Elemento.NEUTRO, 0)).getDescrizione());
        assertEquals("Recupera 8 reagenti e 5 punti vita", new Distillazione().getDescrizione());
    }

    @Test
    void iControlliSuNomeECostoValgonoPerTutteLeAzioniConCosto() {
        assertThrows(IllegalArgumentException.class,
                () -> new Preparazione("Corazza rotta", -1, () -> new CorazzaDiSale()));
        assertThrows(IllegalArgumentException.class, () -> new ColpoInnato("Morso", -1, 10));
        assertThrows(NullPointerException.class, () -> new Attesa(null));
        assertEquals("Riposo", new Attesa("Riposo").getNome());
        assertEquals(0, new Attesa("Riposo").getCosto());
    }
}
