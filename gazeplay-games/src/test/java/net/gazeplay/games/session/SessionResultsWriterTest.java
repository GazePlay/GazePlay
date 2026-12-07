package net.gazeplay.games.session;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The results of a session of a game of GazePlayEmmanuel (format version 1, 1/12/2026): the recorder, then the files.
 */
class SessionResultsWriterTest {

    @TempDir
    Path folder;

    private final AtomicLong clock = new AtomicLong(1_000_000);

    /**
     * @return a session of two screens: an instruction passed with Space, a step with a measure and a sample
     */
    private SessionRecorder session() {
        final SessionRecorder recorder = new SessionRecorder("Entraînement", clock::get);
        recorder.getContext().put("modeEntree", "tobii");
        recorder.beginScreen("consigne", 1);
        clock.addAndGet(1500);
        recorder.event("touche", SessionRecorder.KEYBOARD, "espace", null, null, "écran suivant");
        recorder.endScreen("espace");
        final SessionRecorder.ScreenRecord step = recorder.beginScreen("etape", 1);
        clock.addAndGet(200);
        recorder.sample(recorder.elapsed(), SessionRecorder.GAZE, 640.4, 360.6, "cle", 640.0, 360.0);
        step.measure("Clé sélectionnée (ms)", 2000);
        clock.addAndGet(2000);
        recorder.endScreen("réussie");
        recorder.finish(true);
        return recorder;
    }

    @Test
    void shouldRecordTheScreensTheEventsAndTheSamples() {
        final SessionRecorder recorder = session();
        assertEquals(2, recorder.getScreens().size());
        assertEquals(1500, recorder.getScreens().get(0).getEnd());
        assertEquals("réussie", recorder.getScreens().get(1).getEndReason());
        assertEquals(List.of("debut_session", "debut_ecran", "touche", "fin_ecran", "debut_ecran", "fin_ecran",
            "fin_session"), recorder.getEvents().stream().map(SessionRecorder.Event::name).toList());
        assertEquals(1, recorder.samplesOf(2).size());
        assertTrue(recorder.isCompleted());
        assertEquals(3700, recorder.getEndTime());
    }

    @Test
    void shouldEndAScreenLeftOpenAsInterrupted() {
        final SessionRecorder recorder = new SessionRecorder("Entraînement", clock::get);
        recorder.beginScreen("etape", 2);
        recorder.finish(false);
        assertEquals("interrompu", recorder.getScreens().get(0).getEndReason());
        assertFalse(recorder.isCompleted());
        assertEquals("interrompue", recorder.getEvents().getLast().detail());
    }

    @Test
    void shouldWriteTheFilesOfTheSession() throws IOException {
        SessionResultsWriter.write(session(), List.of("Clé sélectionnée (ms)"), folder);

        final JsonObject json = JsonParser.parseString(Files.readString(folder.resolve(SessionResultsWriter.SESSION_FILE),
            StandardCharsets.UTF_8)).getAsJsonObject();
        assertEquals(SessionRecorder.FORMAT_VERSION, json.get("formatVersion").getAsInt());
        assertEquals("Entraînement", json.get("jeu").getAsString());
        assertEquals("tobii", json.get("modeEntree").getAsString());
        assertTrue(json.get("terminee").getAsBoolean());
        assertEquals(2, json.get("ecransAffiches").getAsInt());

        final List<String> results = Files.readAllLines(folder.resolve(SessionResultsWriter.RESULTS_CSV),
            StandardCharsets.UTF_8);
        assertEquals("﻿Écran;Type;Étape;Début (ms);Fin (ms);Durée (ms);Fin de l'écran;Clé sélectionnée (ms)",
            results.get(0));
        assertEquals("1;consigne;1;0;1500;1500;espace;", results.get(1));
        assertEquals("2;etape;1;1500;3700;2200;réussie;2000", results.get(2));

        final List<String> samples = Files.readAllLines(folder.resolve(SessionResultsWriter.SAMPLES_CSV),
            StandardCharsets.UTF_8);
        assertEquals("1700;2;1;regard;640;361;cle;640;360", samples.get(1));
        assertEquals(8, Files.readAllLines(folder.resolve(SessionResultsWriter.EVENTS_CSV),
            StandardCharsets.UTF_8).size());

        try (InputStream input = Files.newInputStream(folder.resolve(SessionResultsWriter.RESULTS_XLSX));
             Workbook workbook = new XSSFWorkbook(input)) {
            assertEquals(List.of("Session", "Résultats", "Événements"), List.of(workbook.getSheetName(0),
                workbook.getSheetName(1), workbook.getSheetName(2)));
            assertEquals(2000, workbook.getSheet("Résultats").getRow(2).getCell(7).getNumericCellValue());
        }
    }

    /**
     * A folder per level (7/12/2026, "Suivre le chemin"): the times from the start of the level, the screens numbered
     * from 1, a summary with a row per level at the top.
     */
    @Test
    void shouldWriteAFolderPerLevel() throws IOException {
        final SessionRecorder recorder = new SessionRecorder("Suivre le chemin", clock::get);
        clock.addAndGet(100);
        recorder.beginScreen("consigne", 1);
        clock.addAndGet(1000);
        recorder.endScreen("espace");
        final SessionRecorder.ScreenRecord first = recorder.beginScreen("niveau", 1);
        first.measure("Erreurs", 2);
        clock.addAndGet(5000);
        recorder.endScreen("réussi");
        recorder.beginScreen("niveau_suivant", 2);
        clock.addAndGet(400);
        recorder.event("bouton", SessionRecorder.BUTTON, "fleche", null, null, "écran suivant");
        recorder.endScreen("bouton");
        recorder.beginScreen("niveau", 2);
        clock.addAndGet(300);
        recorder.sample(recorder.elapsed(), SessionRecorder.GAZE, 10, 20, "-", null, null);
        clock.addAndGet(700);
        recorder.finish(false);

        SessionResultsWriter.writeByStep(recorder, List.of("Erreurs"), folder, "Niveau", "niveau");

        final List<String> summary = Files.readAllLines(folder.resolve(SessionResultsWriter.RESULTS_CSV),
            StandardCharsets.UTF_8);
        assertEquals("﻿Niveau;Dossier;Début (ms depuis le début de la partie);Fin (ms depuis le début de la partie);"
            + "Durée (ms);Fin du niveau;Erreurs", summary.get(0));
        assertEquals("1;Niveau1;100;6100;6000;réussi;2", summary.get(1));
        assertEquals("2;Niveau2;6100;7500;1400;interrompu;", summary.get(2));

        final List<String> level2 = Files.readAllLines(folder.resolve("Niveau2").resolve(SessionResultsWriter.RESULTS_CSV),
            StandardCharsets.UTF_8);
        assertEquals("1;niveau_suivant;2;0;400;400;bouton;", level2.get(1));
        assertEquals("2;niveau;2;400;1400;1000;interrompu;", level2.get(2));
        final List<String> samples = Files.readAllLines(folder.resolve("Niveau2").resolve(SessionResultsWriter.SAMPLES_CSV),
            StandardCharsets.UTF_8);
        assertEquals(List.of("700;2;2;regard;10;20;-;;"), samples.subList(1, samples.size()));
        final String events = Files.readString(folder.resolve("Niveau2").resolve(SessionResultsWriter.EVENTS_CSV),
            StandardCharsets.UTF_8);
        assertTrue(events.contains("400;1;niveau_suivant;2;bouton;bouton;fleche;;;écran suivant"), events);
        assertTrue(events.contains(";fin_session;"), events);
        assertFalse(Files.readString(folder.resolve("Niveau1").resolve(SessionResultsWriter.EVENTS_CSV),
            StandardCharsets.UTF_8).contains("debut_session"));
        assertTrue(Files.isRegularFile(folder.resolve("Niveau1").resolve(SessionResultsWriter.RESULTS_XLSX)));
        assertFalse(Files.exists(folder.resolve(SessionResultsWriter.EVENTS_CSV)));

        final JsonObject json = JsonParser.parseString(Files.readString(folder.resolve(SessionResultsWriter.SESSION_FILE),
            StandardCharsets.UTF_8)).getAsJsonObject();
        assertEquals(2, json.getAsJsonArray("niveaux").size());
        assertEquals("Niveau2", json.getAsJsonArray("niveaux").get(1).getAsJsonObject().get("dossier").getAsString());
        assertEquals(6100, json.getAsJsonArray("niveaux").get(1).getAsJsonObject().get("debutMs").getAsLong());
    }

    @Test
    void shouldQuoteACellWithASemicolon() {
        assertEquals("\"a;b\"", SessionResultsWriter.csvCell("a;b"));
        assertEquals("\"dit \"\"oui\"\"\"", SessionResultsWriter.csvCell("dit \"oui\""));
        assertEquals("simple", SessionResultsWriter.csvCell("simple"));
    }

    /**
     * A folder per day, then one per session, named after its start and its game; never the same twice.
     */
    @Test
    void shouldCreateANewFolderForEachSession() throws IOException {
        final LocalDateTime start = LocalDateTime.of(2026, 12, 1, 10, 38, 2);
        final Path first = SessionFolder.create(folder, start, "Entrainement");
        final Path second = SessionFolder.create(folder, start, "Entrainement");
        assertEquals(folder.resolve("2026-12-01").resolve("2026-12-01_10-38-02_Entrainement"), first);
        assertEquals(folder.resolve("2026-12-01").resolve("2026-12-01_10-38-02_Entrainement_2"), second);
    }
}
