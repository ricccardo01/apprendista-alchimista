package it.unicam.cs.mpgc.rpg130759.modello;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class OggettiTest {
    private final Alchimista alchimista = new Alchimista("Alchimista");
    private final Mercante mercante = new Mercante(1);
    private final Oggetto pozioneDiVita = mercante.trovaOggetto("Pozione di Vita");
    private final Oggetto pozioneDiReagenti = mercante.trovaOggetto("Pozione di Reagenti");

    @Test
    void laPozioneDiVitaCuraSenzaSuperareIlMassimo() {
        alchimista.subisciDanno(50);
        pozioneDiVita.usa(alchimista, alchimista);
        assertEquals(80, alchimista.getVita());

        pozioneDiVita.usa(alchimista, alchimista);
        assertEquals(100, alchimista.getVita());
    }

    @Test
    void laPozioneDiReagentiRestituisceReagenti() {
        alchimista.consumaReagenti(15);

        pozioneDiReagenti.usa(alchimista, alchimista);

        assertEquals(15, alchimista.getReagenti());
    }

    @Test
    void laDescrizioneDellaPozioneVieneDaiSuoiNumeri() {
        assertEquals("Recupera 30 punti vita.", pozioneDiVita.getDescrizione());
        assertEquals("Recupera 10 reagenti.", pozioneDiReagenti.getDescrizione());
        assertEquals("Recupera 5 punti vita e 2 reagenti.", new Pozione("Mista", 1, 5, 2).getDescrizione());
    }

    @Test
    void unaPozioneCheNonRestituisceNienteVieneRifiutata() {
        assertThrows(IllegalArgumentException.class, () -> new Pozione("Acqua", 1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Pozione("Strana", -1, 5, 0));
    }

    @Test
    void leMoneteSiGuadagnanoESiSpendono() {
        alchimista.aggiungiMonete(50);
        alchimista.spendiMonete(30);

        assertEquals(20, alchimista.getMonete());
        assertTrue(alchimista.haMonete(20));
        assertFalse(alchimista.haMonete(21));
        assertThrows(IllegalStateException.class, () -> alchimista.spendiMonete(21));
        assertThrows(IllegalArgumentException.class, () -> alchimista.aggiungiMonete(-1));
    }

    @Test
    void lInventarioHaUnLimite() {
        for (int i = 0; i < Alchimista.MASSIMO_OGGETTI; i++) {
            alchimista.aggiungiOggetto(pozioneDiVita);
        }

        assertFalse(alchimista.haSpazioNellInventario());
        assertThrows(IllegalStateException.class, () -> alchimista.aggiungiOggetto(pozioneDiVita));
    }

    @Test
    void usareUnOggettoLoTogliePerUnaCopiaSola() {
        alchimista.aggiungiOggetto(pozioneDiVita);
        alchimista.aggiungiOggetto(pozioneDiVita);
        alchimista.subisciDanno(50);

        alchimista.usaOggetto(pozioneDiVita, alchimista);

        assertEquals(80, alchimista.getVita());
        assertEquals(List.of(pozioneDiVita), alchimista.getInventario());
        assertThrows(IllegalArgumentException.class,
                () -> alchimista.usaOggetto(pozioneDiReagenti, alchimista));
    }

    @Test
    void ilMercanteVendeSeCiSonoMoneteESpazio() {
        alchimista.aggiungiMonete(50);

        mercante.vendi(pozioneDiVita, alchimista);

        assertEquals(20, alchimista.getMonete());
        assertEquals(List.of(pozioneDiVita), alchimista.getInventario());
    }

    @Test
    void senzaMoneteNonSiCompraNiente() {
        alchimista.aggiungiMonete(29);

        assertFalse(mercante.puoComprare(alchimista, pozioneDiVita));
        assertThrows(IllegalStateException.class, () -> mercante.vendi(pozioneDiVita, alchimista));
        assertEquals(29, alchimista.getMonete());
    }

    @Test
    void conLInventarioPienoNonSiPagaNiente() {
        alchimista.aggiungiMonete(500);
        for (int i = 0; i < Alchimista.MASSIMO_OGGETTI; i++) {
            mercante.vendi(pozioneDiReagenti, alchimista);
        }
        int moneteRimaste = alchimista.getMonete();

        assertThrows(IllegalStateException.class, () -> mercante.vendi(pozioneDiVita, alchimista));
        assertEquals(moneteRimaste, alchimista.getMonete());
    }

    @Test
    void ilMercanteNonVendeOggettiCheNonHa() {
        alchimista.aggiungiMonete(500);
        Oggetto estranea = new Pozione("Pozione di Vita", 1, 30, 0);

        assertThrows(IllegalArgumentException.class, () -> mercante.vendi(estranea, alchimista));
        assertThrows(IllegalArgumentException.class, () -> mercante.trovaOggetto("Pozione inventata"));
    }
}
