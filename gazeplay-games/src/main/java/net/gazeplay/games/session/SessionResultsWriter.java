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
 */
public final class SessionResultsWriter {

    public static final String SESSION_FILE = "session.json";
    public static final String RESULTS_CSV = "resultats.csv";
    public static final String RESULTS_XLSX = "resultats.xlsx";
    public static final String EVENTS_CSV = "evenements.csv";
    public static final String SAMPLES_CSV = "echantillons.csv";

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
        writeXlsx(folder.resolve(RESULTS_XLSX), recorder, resultsHeader, results, events);
        writeCsv(folder.resolve(SAMPLES_CSV), SAMPLES_HEADER, sampleRows(recorder));
    }

    /**
     * Writes session.json: the format version, the game, the start, end and length of the session, whether it was
     * completed, the context (settings, screen...) and the number of screens shown.
     */
    static void writeSession(final SessionRecorder recorder, final Path file) throws IOException {
        final Map<String, Object> session = new LinkedHashMap<>();
        session.put("formatVersion", SessionRecorder.FORMAT_VERSION);
        session.put("jeu", recorder.getGameName());
        session.put("debut", iso(recorder.getStartTime()));
        session.put("fin", recorder.getEndTime() >= 0 ? iso(recorder.getStartTime() + recorder.getEndTime()) : null);
        session.put("dureeMs", recorder.getEndTime());
        session.put("terminee", recorder.isCompleted());
        session.putAll(recorder.getContext());
        session.put("ecransAffiches", recorder.getScreens().size());
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            new GsonBuilder().setPrettyPrinting().serializeNulls().disableHtmlEscaping().create().toJson(session, writer);
        }
    }

    /**
     * @return the rows of resultats.csv, one per screen shown
     */
    static List<List<String>> resultRows(final SessionRecorder recorder, final List<String> measureColumns) {
        final List<List<String>> rows = new ArrayList<>();
        for (final ScreenRecord screen : recorder.getScreens()) {
            final List<String> row = new ArrayList<>();
            row.add(String.valueOf(screen.getScreen()));
            row.add(screen.getType());
            row.add(screen.getStep() > 0 ? String.valueOf(screen.getStep()) : "");
            row.add(String.valueOf(screen.getStart()));
            row.add(screen.getEnd() >= 0 ? String.valueOf(screen.getEnd()) : "");
            row.add(screen.getEnd() >= 0 ? String.valueOf(screen.getEnd() - screen.getStart()) : "");
            row.add(screen.getEndReason());
            for (final String column : measureColumns) {
                row.add(screen.getMeasures().getOrDefault(column, ""));
            }
            rows.add(row);
        }
        return rows;
    }

    /**
     * @return the rows of evenements.csv, one per event
     */
    static List<List<String>> eventRows(final SessionRecorder recorder) {
        final List<List<String>> rows = new ArrayList<>();
        for (final Event event : recorder.getEvents()) {
            rows.add(List.of(String.valueOf(event.time()), String.valueOf(event.screen()), event.screenType(),
                event.step() > 0 ? String.valueOf(event.step()) : "", event.name(), event.source(), event.target(),
                position(event.x()), position(event.y()), event.detail()));
        }
        return rows;
    }

    /**
     * @return the rows of echantillons.csv, one per position of the gaze or of the mouse
     */
    static List<List<String>> sampleRows(final SessionRecorder recorder) {
        final List<List<String>> rows = new ArrayList<>();
        for (final Sample sample : recorder.getSamples()) {
            rows.add(List.of(String.valueOf(sample.time()), String.valueOf(sample.screen()),
                sample.step() > 0 ? String.valueOf(sample.step()) : "", sample.source(), position(sample.x()),
                position(sample.y()), sample.target(), position(sample.objectX()), position(sample.objectY())));
        }
        return rows;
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
     * Writes resultats.xlsx: a sheet with the session and its settings, then the results and the events.
     */
    static void writeXlsx(final Path file, final SessionRecorder recorder, final List<String> resultsHeader,
                          final List<List<String>> results, final List<List<String>> events) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            final Sheet session = workbook.createSheet("Session");
            int rowIndex = 0;
            rowIndex = addRow(session, rowIndex, List.of("Jeu", recorder.getGameName()));
            rowIndex = addRow(session, rowIndex, List.of("Début", iso(recorder.getStartTime())));
            rowIndex = addRow(session, rowIndex, List.of("Durée (ms)", String.valueOf(recorder.getEndTime())));
            rowIndex = addRow(session, rowIndex, List.of("Terminée", recorder.isCompleted() ? "oui" : "non"));
            rowIndex = addRow(session, rowIndex, List.of("Version du format",
                String.valueOf(SessionRecorder.FORMAT_VERSION)));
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
