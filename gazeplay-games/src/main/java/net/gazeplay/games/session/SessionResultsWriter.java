package net.gazeplay.games.session;

import com.google.gson.GsonBuilder;
import net.gazeplay.games.session.SessionRecorder.Event;
import net.gazeplay.games.session.SessionRecorder.Sample;
import net.gazeplay.games.session.SessionRecorder.ScreenRecord;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Writes the results of a session of a game of GazePlayEmmanuel in its folder (format version
 * {@link SessionRecorder#FORMAT_VERSION}; on the model of GazePlay Eval, decision of the maintainer of 1/12/2026: CSV
 * and Excel until the client says what to keep):
 * <ul>
 *     <li>session.json: the game, the start, the end and the length of the session, whether it was completed, the
 *     settings and the screen;</li>
 *     <li>resultats.csv and resultats.xlsx: one row per screen shown, with its times, why it ended and the measures of
 *     the game (the columns given by the game); resultats.xlsx also has the session and the events;</li>
 *     <li>evenements.csv: every event;</li>
 *     <li>echantillons.csv: every position of the gaze or of the mouse, with the target under it and the position of
 *     the object moved by the game (CSV only: there can be many).</li>
 * </ul>
 * The CSV files are in UTF-8 with a byte order mark and use ";" (opened directly by a French spreadsheet). Times in
 * milliseconds since the start of the session.
 * <p>
 * {@link #writeByStep} writes the same files in a folder per step (the levels of "Suivre le chemin", client's request of
 * 7/12/2026), with the times counted from the start of the step, and a summary with a row per step at the top.
 */
public final class SessionResultsWriter {

    public static final String SESSION_FILE = "session.json";
    public static final String RESULTS_CSV = "resultats.csv";
    public static final String RESULTS_XLSX = "resultats.xlsx";
    public static final String EVENTS_CSV = "evenements.csv";
    public static final String SAMPLES_CSV = "echantillons.csv";

    /**
     * The first columns of the summary of {@link #writeByStep} (resultats.csv at the top of the session): a row per
     * step, its times since the start of the session; the measures of its main screen come after them.
     */
    public static final List<String> SUMMARY_HEADER = List.of("Niveau", "Dossier", "Début (ms depuis le début de la partie)",
        "Fin (ms depuis le début de la partie)", "Durée (ms)", "Fin du niveau");

    /**
     * The first columns of resultats.csv, for every game; the measures of the game come after them.
     */
    public static final List<String> RESULTS_HEADER = List.of("Écran", "Type", "Étape", "Début (ms)", "Fin (ms)",
        "Durée (ms)", "Fin de l'écran");

    public static final List<String> EVENTS_HEADER = List.of("Temps (ms)", "Écran", "Type d'écran", "Étape",
        "Événement", "Source", "Cible", "X", "Y", "Détail");

    public static final List<String> SAMPLES_HEADER = List.of("Temps (ms)", "Écran", "Étape", "Source", "X", "Y",
        "Cible", "Objet X", "Objet Y");

    private SessionResultsWriter() {
    }

    /**
     * Writes all the files of a session.
     *
     * @param measureColumns the names of the measures of the game, in their order (columns after the common ones)
     */
    public static void write(final SessionRecorder recorder, final List<String> measureColumns, final Path folder)
        throws IOException {
        Files.createDirectories(folder);
        writeSession(recorder, folder.resolve(SESSION_FILE));
        final List<String> resultsHeader = new ArrayList<>(RESULTS_HEADER);
        resultsHeader.addAll(measureColumns);
        final List<List<String>> results = resultRows(recorder, measureColumns);
        final List<List<String>> events = eventRows(recorder);
        writeCsv(folder.resolve(RESULTS_CSV), resultsHeader, results);
        writeCsv(folder.resolve(EVENTS_CSV), EVENTS_HEADER, events);
        writeXlsx(folder.resolve(RESULTS_XLSX), recorder, resultsHeader, results, events, List.of());
        writeCsv(folder.resolve(SAMPLES_CSV), SAMPLES_HEADER, sampleRows(recorder));
    }

    /**
     * Writes the files of a session in a folder per step (7/12/2026): session.json and a summary resultats.csv at the
     * top, then, in {@code <stepFolder><step>} (e.g. Niveau2), resultats.csv and .xlsx, evenements.csv and
     * echantillons.csv of the screens of that step only. In them, the times are counted from the start of the first
     * screen of the step, and the screens are numbered from 1. The events before the first screen (start of the
     * session) are only in session.json.
     *
     * @param measureColumns the names of the measures of the game, in their order
     * @param stepFolder     the start of the name of the folder of a step (e.g. "Niveau")
     * @param mainType       the type of the screen of a step whose measures and end make its row of the summary
     *                       (e.g. "niveau")
     */
    public static void writeByStep(final SessionRecorder recorder, final List<String> measureColumns, final Path folder,
                                   final String stepFolder, final String mainType) throws IOException {
        Files.createDirectories(folder);
        final Map<Integer, List<ScreenRecord>> steps = new LinkedHashMap<>();
        for (final ScreenRecord screen : recorder.getScreens()) {
            steps.computeIfAbsent(screen.getStep(), step -> new ArrayList<>()).add(screen);
        }
        final List<Map<String, Object>> stepsInfo = new ArrayList<>();
        final List<List<String>> summary = new ArrayList<>();
        for (final Map.Entry<Integer, List<ScreenRecord>> entry : steps.entrySet()) {
            final int step = entry.getKey();
            final List<ScreenRecord> screens = entry.getValue();
            final String name = stepFolder + step;
            final long origin = screens.getFirst().getStart();
            final long end = screens.getLast().getEnd();
            final ScreenRecord main = screens.stream().filter(screen -> screen.getType().equals(mainType))
                .findFirst().orElse(null);
            final Map<String, Object> info = new LinkedHashMap<>();
            info.put("niveau", step);
            info.put("dossier", name);
            info.put("debutMs", origin);
            info.put("finMs", end >= 0 ? end : null);
            info.put("dureeMs", end >= 0 ? end - origin : null);
            info.put("ecrans", screens.size());
            stepsInfo.add(info);
            final List<String> row = new ArrayList<>(List.of(String.valueOf(step), name, String.valueOf(origin),
                end >= 0 ? String.valueOf(end) : "", end >= 0 ? String.valueOf(end - origin) : "",
                main == null ? "" : main.getEndReason()));
            for (final String column : measureColumns) {
                row.add(main == null ? "" : main.getMeasures().getOrDefault(column, ""));
            }
            summary.add(row);
            writeStep(recorder, measureColumns, folder.resolve(name), step, screens);
        }
        final Map<String, Object> extra = new LinkedHashMap<>();
        extra.put("niveaux", stepsInfo);
        writeSession(recorder, folder.resolve(SESSION_FILE), extra);
        final List<String> summaryHeader = new ArrayList<>(SUMMARY_HEADER);
        summaryHeader.addAll(measureColumns);
        writeCsv(folder.resolve(RESULTS_CSV), summaryHeader, summary);
    }

    /**
     * Writes the files of a step in its folder, times since the start of its first screen, screens numbered from 1.
     */
    private static void writeStep(final SessionRecorder recorder, final List<String> measureColumns, final Path folder,
                                  final int step, final List<ScreenRecord> screens) throws IOException {
        Files.createDirectories(folder);
        final long origin = screens.getFirst().getStart();
        final Map<Integer, Integer> numbers = new LinkedHashMap<>();
        for (final ScreenRecord screen : screens) {
            numbers.put(screen.getScreen(), numbers.size() + 1);
        }
        final List<String> resultsHeader = new ArrayList<>(RESULTS_HEADER);
        resultsHeader.addAll(measureColumns);
        final List<List<String>> results = new ArrayList<>();
        for (final ScreenRecord screen : screens) {
            results.add(resultRow(screen, numbers.get(screen.getScreen()), origin, measureColumns));
        }
        final List<List<String>> events = new ArrayList<>();
        for (final Event event : recorder.getEvents()) {
            if (numbers.containsKey(event.screen())) {
                events.add(eventRow(event, numbers.get(event.screen()), origin));
            }
        }
        final List<List<String>> samples = new ArrayList<>();
        for (final Sample sample : recorder.getSamples()) {
            if (numbers.containsKey(sample.screen())) {
                samples.add(sampleRow(sample, numbers.get(sample.screen()), origin));
            }
        }
        writeCsv(folder.resolve(RESULTS_CSV), resultsHeader, results);
        writeCsv(folder.resolve(EVENTS_CSV), EVENTS_HEADER, events);
        writeXlsx(folder.resolve(RESULTS_XLSX), recorder, resultsHeader, results, events,
            List.of(List.of("Niveau", String.valueOf(step)),
                List.of("Début du niveau (ms depuis le début de la partie)", String.valueOf(origin)),
                List.of("Temps de ce dossier", "ms depuis le début du niveau")));
        writeCsv(folder.resolve(SAMPLES_CSV), SAMPLES_HEADER, samples);
    }

    /**
     * Writes an object as indented JSON (e.g. the plan of a maze in the folder of its level).
     */
    public static void writeJson(final Object value, final Path file) throws IOException {
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            new GsonBuilder().setPrettyPrinting().serializeNulls().disableHtmlEscaping().create().toJson(value, writer);
        }
    }

    static void writeSession(final SessionRecorder recorder, final Path file) throws IOException {
        writeSession(recorder, file, Map.of());
    }

    /**
     * Writes session.json: the format version, the game, the start, end and length of the session, whether it was
     * completed, the context (settings, screen...) and the number of screens shown.
     */
    static void writeSession(final SessionRecorder recorder, final Path file, final Map<String, Object> extra)
        throws IOException {
        final Map<String, Object> session = new LinkedHashMap<>();
        session.put("formatVersion", SessionRecorder.FORMAT_VERSION);
        session.put("jeu", recorder.getGameName());
        session.put("debut", iso(recorder.getStartTime()));
        session.put("fin", recorder.getEndTime() >= 0 ? iso(recorder.getStartTime() + recorder.getEndTime()) : null);
        session.put("dureeMs", recorder.getEndTime());
        session.put("terminee", recorder.isCompleted());
        session.putAll(recorder.getContext());
        session.put("ecransAffiches", recorder.getScreens().size());
        session.putAll(extra);
        writeJson(session, file);
    }

    /**
     * @return the rows of resultats.csv, one per screen shown
     */
    static List<List<String>> resultRows(final SessionRecorder recorder, final List<String> measureColumns) {
        final List<List<String>> rows = new ArrayList<>();
        for (final ScreenRecord screen : recorder.getScreens()) {
            rows.add(resultRow(screen, screen.getScreen(), 0, measureColumns));
        }
        return rows;
    }

    /**
     * @return the row of a screen, with the number given and its times less the origin given
     */
    private static List<String> resultRow(final ScreenRecord screen, final int number, final long origin,
                                          final List<String> measureColumns) {
        final List<String> row = new ArrayList<>();
        row.add(String.valueOf(number));
        row.add(screen.getType());
        row.add(screen.getStep() > 0 ? String.valueOf(screen.getStep()) : "");
        row.add(String.valueOf(screen.getStart() - origin));
        row.add(screen.getEnd() >= 0 ? String.valueOf(screen.getEnd() - origin) : "");
        row.add(screen.getEnd() >= 0 ? String.valueOf(screen.getEnd() - screen.getStart()) : "");
        row.add(screen.getEndReason());
        for (final String column : measureColumns) {
            row.add(screen.getMeasures().getOrDefault(column, ""));
        }
        return row;
    }

    /**
     * @return the rows of evenements.csv, one per event
     */
    static List<List<String>> eventRows(final SessionRecorder recorder) {
        final List<List<String>> rows = new ArrayList<>();
        for (final Event event : recorder.getEvents()) {
            rows.add(eventRow(event, event.screen(), 0));
        }
        return rows;
    }

    private static List<String> eventRow(final Event event, final int screen, final long origin) {
        return List.of(String.valueOf(event.time() - origin), String.valueOf(screen), event.screenType(),
            event.step() > 0 ? String.valueOf(event.step()) : "", event.name(), event.source(), event.target(),
            position(event.x()), position(event.y()), event.detail());
    }

    /**
     * @return the rows of echantillons.csv, one per position of the gaze or of the mouse
     */
    static List<List<String>> sampleRows(final SessionRecorder recorder) {
        final List<List<String>> rows = new ArrayList<>();
        for (final Sample sample : recorder.getSamples()) {
            rows.add(sampleRow(sample, sample.screen(), 0));
        }
        return rows;
    }

    private static List<String> sampleRow(final Sample sample, final int screen, final long origin) {
        return List.of(String.valueOf(sample.time() - origin), String.valueOf(screen),
            sample.step() > 0 ? String.valueOf(sample.step()) : "", sample.source(), position(sample.x()),
            position(sample.y()), sample.target(), position(sample.objectX()), position(sample.objectY()));
    }

    /**
     * @return a coordinate rounded to the pixel, empty when there is none
     */
    private static String position(final Double value) {
        return value == null ? "" : String.valueOf(Math.round(value));
    }

    /**
     * @return a time of System.currentTimeMillis() as an ISO date with the offset of the computer, e.g.
     *   2026-12-01T10:38:02+01:00
     */
    static String iso(final long time) {
        return DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault()));
    }

    /**
     * Writes a CSV file for Excel in French: UTF-8 with a byte order mark, cells separated by semicolons, Windows line
     * ends.
     */
    static void writeCsv(final Path file, final List<String> header, final List<List<String>> rows) throws IOException {
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write('﻿');
            writeCsvLine(writer, header);
            for (final List<String> row : rows) {
                writeCsvLine(writer, row);
            }
        }
    }

    private static void writeCsvLine(final Writer writer, final List<String> values) throws IOException {
        final List<String> cells = new ArrayList<>(values.size());
        for (final String value : values) {
            cells.add(csvCell(value == null ? "" : value));
        }
        writer.write(String.join(";", cells));
        writer.write("\r\n");
    }

    /**
     * @return a cell of a CSV file, quoted (quotes doubled) when it holds a semicolon, a quote or a line end
     */
    static String csvCell(final String value) {
        if (value.contains(";") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /**
     * Writes resultats.xlsx: a sheet with the session and its settings (and the rows given, e.g. the level), then the
     * results and the events.
     */
    static void writeXlsx(final Path file, final SessionRecorder recorder, final List<String> resultsHeader,
                          final List<List<String>> results, final List<List<String>> events,
                          final List<List<String>> moreSessionRows) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            final Sheet session = workbook.createSheet("Session");
            int rowIndex = 0;
            rowIndex = addRow(session, rowIndex, List.of("Jeu", recorder.getGameName()));
            rowIndex = addRow(session, rowIndex, List.of("Début", iso(recorder.getStartTime())));
            rowIndex = addRow(session, rowIndex, List.of("Durée (ms)", String.valueOf(recorder.getEndTime())));
            rowIndex = addRow(session, rowIndex, List.of("Terminée", recorder.isCompleted() ? "oui" : "non"));
            rowIndex = addRow(session, rowIndex, List.of("Version du format",
                String.valueOf(SessionRecorder.FORMAT_VERSION)));
            for (final List<String> more : moreSessionRows) {
                rowIndex = addRow(session, rowIndex, more);
            }
            for (final Map.Entry<String, Object> entry : recorder.getContext().entrySet()) {
                rowIndex = addRow(session, rowIndex, List.of(entry.getKey(), String.valueOf(entry.getValue())));
            }
            addSheet(workbook, "Résultats", resultsHeader, results);
            addSheet(workbook, "Événements", EVENTS_HEADER, events);
            try (OutputStream output = Files.newOutputStream(file)) {
                workbook.write(output);
            }
        }
    }

    private static void addSheet(final Workbook workbook, final String name, final List<String> header,
                                 final List<List<String>> rows) {
        final Sheet sheet = workbook.createSheet(name);
        int rowIndex = addRow(sheet, 0, header);
        for (final List<String> row : rows) {
            rowIndex = addRow(sheet, rowIndex, row);
        }
    }

    /**
     * Adds a row; the integers are written as numbers (so that the spreadsheet can compute on them).
     */
    private static int addRow(final Sheet sheet, final int rowIndex, final List<String> values) {
        final Row row = sheet.createRow(rowIndex);
        for (int i = 0; i < values.size(); i++) {
            final String value = values.get(i) == null ? "" : values.get(i);
            if (value.matches("-?\\d{1,15}")) {
                row.createCell(i).setCellValue(Long.parseLong(value));
            } else {
                // Excel limits a cell to 32 767 characters
                row.createCell(i).setCellValue(value.length() > 32_000 ? value.substring(0, 32_000) : value);
            }
        }
        return rowIndex + 1;
    }
}
