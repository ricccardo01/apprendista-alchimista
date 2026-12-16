# Persistenza

## Quando salvo

Salvo la partita solo tra un piano e l'altro, mai durante uno scontro. Così nel file bastano pochi dati e non devo salvare il nemico, il registro, i turni o gli effetti (Veleno, Corazza di Sale...): quando si cambia piano l'alchimista li perde comunque. Se chiudi il gioco a metà scontro, quando riprendi ricominci lo scontro di quel piano.

Il salvataggio è automatico, non c'è un pulsante "Salva". Avviene in due momenti:

- quando inizio una partita nuova, così sostituisce subito quella vecchia;
- ogni volta che l'alchimista scende al piano successivo, subito prima dello scontro.

Se l'alchimista è salito di livello, il salvataggio avviene dopo la scelta della formula nuova. Le formule proposte non le salvo: se chiudo il gioco prima di scegliere, al caricamento rigioco il piano appena vinto e la scelta mi viene riproposta. Lo stesso succede se chiudo sulla schermata tra i piani.

Quando la partita finisce, vinta o persa, il salvataggio viene cancellato: non ha senso continuare una partita finita, e chi perde ricomincia da capo. Lo cancello appena lo scontro finisce, non quando il giocatore preme "Continua", altrimenti basterebbe chiudere la finestra dopo una sconfitta per riprovare il piano.

Nel menu il pulsante "Continua" compare solo se `carica()` trova una partita.

Se il file non si riesce a scrivere (per esempio la cartella è protetta), il gioco mostra un avviso e si continua a giocare.

## Cosa salvo

Il file contiene dodici valori:

| Dato | Perché |
|---|---|
| `nome` | il nome scelto per l'alchimista |
| `livello` | il livello dell'alchimista, da cui si ricalcolano vita massima e reagenti massimi |
| `esperienza` | i punti raccolti verso il livello successivo |
| `vita` | i punti vita dell'alchimista |
| `reagenti` | i reagenti dell'alchimista |
| `formule` | i nomi delle formule conosciute, nell'ordine in cui compaiono |
| `strumento` | il nome dello strumento in mano |
| `reliquie` | i nomi delle reliquie ottenute dai guardiani |
| `monete` | le monete dell'alchimista |
| `oggetti` | i nomi degli oggetti nell'inventario, uno per ogni copia |
| `piano` | il piano da cui riprendere |
| `seme` | il numero da cui nascono le scelte casuali della partita: nemici e strumenti del mercante |

Esempio di file:

```json
{
  "nome": "Mira",
  "livello": 2,
  "esperienza": 40,
  "vita": 63,
  "reagenti": 20,
  "formule": [
    "Fiala Ardente",
    "Nebbia Mercuriale",
    "Polvere Cristallizzante",
    "Corazza di Sale"
  ],
  "strumento": "Pinze Roventi",
  "reliquie": [
    "Cuore di Piombo"
  ],
  "monete": 25,
  "oggetti": [
    "Pozione di Vita",
    "Pozione di Vita"
  ],
  "piano": 6,
  "seme": -4962768465676381896
}
```

## Le formule

Delle formule salvo solo il nome. Una formula è un oggetto con il suo comportamento (per esempio Corazza di Sale crea un effetto nuovo a ogni uso), e scriverla tutta nel file vorrebbe dire salvare anche il codice. Al caricamento il `Ricettario` ritrova la formula dal nome con `trova(nome)`. Se nel file c'è un nome che il ricettario non conosce, il salvataggio vale come rovinato.

Non salvo nemmeno la vita massima e i reagenti massimi: dipendono solo dal livello, quindi il costruttore di `Alchimista` li ricalcola. Salvarli avrebbe permesso un file con un massimo che non corrisponde al livello.

Anche delle reliquie salvo solo il nome, e al caricamento `Reliquia.trova(nome)` le ritrova. Potevo ricavarle dal piano (chi è al piano 5 o oltre ha battuto il Golem), ma sarebbe stata una regola nascosta che smette di funzionare appena una reliquia si ottiene in un altro modo. Non salvo se il Cuore di Piombo è già stato usato: si salva solo tra un piano e l'altro, quando il Cuore è sempre pronto.

Lo stesso vale per gli oggetti: salvo i nomi, e al caricamento il mercante li ritrova con `trovaOggetto(nome)`, e poi lo stesso mercante viene passato alla partita. Due pozioni uguali compaiono due volte. Un file con più di 3 oggetti vale come rovinato, perché nell'inventario non ci starebbero.

Anche dello strumento salvo il nome. Se è il Pestello di Legno, l'alchimista ricreato lo ha già in mano; altrimenti il mercante lo ritrova con `trovaStrumento(nome)` e l'alchimista lo impugna. Uno strumento che il mercante non conosce rende il salvataggio rovinato.

Un salvataggio fatto con una versione precedente del gioco (senza livello e formule, senza reliquie, senza oggetti oppure senza strumento) non si carica e si comincia una partita nuova. Non ho scritto una conversione perché il gioco non è ancora stato pubblicato e nessuno ha salvataggi vecchi da perdere.

## Il seme

In ogni zona incontro i tre nemici una volta sola, in un ordine mescolato a inizio partita. Se dopo il caricamento il gioco mescolasse di nuovo, potrei ritrovare un nemico già sconfitto. Potevo salvare l'ordine dei nove nemici; ho preferito salvare il seme. Un generatore casuale (`Random`) creato con lo stesso seme produce sempre la stessa sequenza di numeri, quindi il generatore dei nemici mescola le zone nello stesso ordine di prima. Mi basta un numero.

Lo stesso seme decide anche quali strumenti propone il mercante a ogni visita. Il mercante ha un suo `Random`, creato con lo stesso seme, e mescola il catalogo nel costruttore. Così, se carico una partita al piano 9, il mercante propone gli stessi due strumenti di prima e non quelli di un'altra visita. Una partita ha un seme solo: il generatore e il mercante vanno creati con lo stesso numero, e lo fanno il `Navigatore` per una partita nuova e `DatiPartita` per una caricata. Se qualcuno sbagliasse, il costruttore di `Partita` lancerebbe subito un'eccezione.

## Come è organizzato il codice

- `GestoreSalvataggi` è l'interfaccia con `salva(partita)`, `carica()` e `cancella()`. La grafica conosce solo lei; il file JSON lo sceglie `Main`, in una riga sola. `carica()` restituisce un `Optional<Partita>`, un contenitore che può essere vuoto: chi lo usa deve gestire anche il caso "nessun salvataggio".
- `DatiPartita` è la copia semplice della partita da scrivere su file. Separa il formato del file dalle classi del modello: se aggiungo un campo al modello che non serve salvare, il file non cambia.
- `SalvataggioJson` scrive e legge il file con la libreria Gson, che trasforma un oggetto Java in testo JSON e viceversa. Gradle la scarica da solo, come JavaFX e JUnit.

Il modello non sa niente del salvataggio: non importa Gson e non conosce il package `persistenza`. Le dipendenze vanno in un solo verso, da `persistenza` verso `modello`.

## Dove sta il file

Nella cartella dell'utente, in `.apprendista-alchimista/salvataggio.json`. Il percorso lo costruisco con `System.getProperty("user.home")`, quindi funziona su Windows, macOS e Linux senza percorsi scritti a mano. Se la cartella manca, la creo al primo salvataggio.

## Se il salvataggio manca o è rovinato

`carica()` restituisce un `Optional` vuoto se il file non c'è, se è vuoto, se non è un JSON valido o se contiene valori impossibili (per esempio 500 punti vita). Il gioco parte comunque e si comincia una partita nuova. I valori li controllano i costruttori di `Alchimista` e `Partita`, gli stessi che usa il gioco: una partita caricata rispetta le stesse regole di una partita nuova.

## Un errore trovato e corretto

Prima dei guardiani, nei piani 4, 8 e 12 il nemico era uno dei tre della zona, pescato a caso solo quando ci si arrivava. Usavo lo stesso generatore casuale che i nemici usano per scegliere le mosse. Dopo un caricamento quel generatore riparte dal seme, quindi in quei piani poteva uscire un nemico diverso da quello di prima. Nei piani normali invece il nemico era sempre lo stesso: l'ho controllato con una prova automatica su 500 partite.

L'errore è sparito con i guardiani. In quei piani ora c'è sempre il guardiano della zona, e il suo elemento si sceglie nel costruttore del generatore, subito dopo aver mescolato l'ordine dei nemici. Un test controlla che i guardiani restino uguali anche dopo che i nemici hanno usato il generatore per scegliere le mosse. La regola che ne ho ricavato: quello che è casuale e deve restare uguale dopo un caricamento va deciso dal seme all'inizio della partita.

## Estensioni future

- Per salvare in un altro formato o su un server basta una nuova classe che implementa `GestoreSalvataggi`.
- Più salvataggi con un pulsante "Salva": `SalvataggioJson` riceve già il file dal costruttore, quindi potrei creare un gestore per ogni slot.
