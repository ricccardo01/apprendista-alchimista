package it.unicam.cs.mpgc.rpg130759.modello;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ZonaTest {

    @Test
    void ogniPianoAppartieneAllaSuaZona() {
        assertEquals(Zona.CANTINE, Zona.delPiano(1));
        assertEquals(Zona.CANTINE, Zona.delPiano(4));
        assertEquals(Zona.LABORATORIO, Zona.delPiano(5));
        assertEquals(Zona.LABORATORIO, Zona.delPiano(8));
        assertEquals(Zona.FORNACE, Zona.delPiano(9));
        assertEquals(Zona.FORNACE, Zona.delPiano(12));
    }

    @Test
    void ogniZonaHaIlSuoNome() {
        assertEquals("Cantine", Zona.CANTINE.getNome());
        assertEquals("Laboratorio", Zona.LABORATORIO.getNome());
        assertEquals("Fornace", Zona.FORNACE.getNome());
    }

    @Test
    void laPosizioneRiparteDaZeroInOgniZona() {
        assertEquals(0, Zona.posizioneNellaZona(1));
        assertEquals(3, Zona.posizioneNellaZona(4));
        assertEquals(0, Zona.posizioneNellaZona(5));
        assertEquals(3, Zona.posizioneNellaZona(12));
    }

    @Test
    void ilGuardianoStaNellUltimoPianoDiOgniZonaEValeIlDoppio() {
        assertFalse(Zona.isPianoDelGuardiano(3));
        assertTrue(Zona.isPianoDelGuardiano(4));
        assertTrue(Zona.isPianoDelGuardiano(8));
        assertTrue(Zona.isPianoDelGuardiano(12));
        assertEquals(40, Zona.esperienzaDelPiano(3));
        assertEquals(80, Zona.esperienzaDelPiano(4));
        assertEquals(160, Zona.esperienzaDelPiano(12));
    }

    @Test
    void ilGuardianoDaAncheIlDoppioDelleMonete() {
        assertEquals(10, Zona.moneteDelPiano(1));
        assertEquals(20, Zona.moneteDelPiano(4));
        assertEquals(15, Zona.moneteDelPiano(5));
        assertEquals(40, Zona.moneteDelPiano(12));
    }

    @Test
    void unPianoFuoriDalleZoneVieneRifiutato() {
        assertEquals(12, Zona.ULTIMO_PIANO);
        assertEquals(13, Zona.PIANO_DEL_SIGILLO);
        assertThrows(IllegalArgumentException.class, () -> Zona.delPiano(0));
        assertThrows(IllegalArgumentException.class, () -> Zona.delPiano(13));
    }
}
