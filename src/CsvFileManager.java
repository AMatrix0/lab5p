import java.io.BufferedReader;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZonedDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Загрузка и сохранение коллекции {@code Map<Long, LabWork>} в CSV-файл.
 * Чтение выполняется через {@link BufferedReader}, запись — через {@link OutputStreamWriter} в UTF-8.
 */
public class CsvFileManager {

    /**
     * Загружает коллекцию из файла, путь к которому задаётся {@link #getFilePath()}.
     * Некорректные строки пропускаются без прерывания загрузки.
     *
     * @return {@link LinkedHashMap} с сохранением порядка вставки из файла (по мере успешного разбора строк)
     * @throws IOException при ошибках доступа к файлу
     */
    public static LinkedHashMap<Long, LabWork> load() throws IOException {
        Path path = getFilePath();
        LinkedHashMap<Long, LabWork> map = new LinkedHashMap<>();
        if (!Files.exists(path) || !Files.isReadable(path)) {
            return map;
        }
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    String[] parts = parseCsvLine(line);
                    if (parts.length < 9) {
                        continue;
                    }
                    long key = Long.parseLong(parts[0].trim());
                    long id = Long.parseLong(parts[1].trim());
                    String name = unescape(parts[2].trim());
                    double x = Double.parseDouble(parts[3].trim());
                    int y = Integer.parseInt(parts[4].trim());
                    ZonedDateTime creationDate = ZonedDateTime.parse(parts[5].trim());
                    float minimalPoint = Float.parseFloat(parts[6].trim());
                    String diffStr = parts[7].trim();
                    Difficulty difficulty = diffStr.isEmpty() ? null : Difficulty.valueOf(diffStr);
                    String discName = unescape(parts[8].trim());
                    String hoursStr = parts.length > 9 ? parts[9].trim() : "";
                    Integer selfStudyHours = hoursStr.isEmpty() ? null : Integer.parseInt(hoursStr);

                    if (id <= 0 || minimalPoint <= 0 || name.isEmpty() || discName.isEmpty()) {
                        continue;
                    }
                    if (x > 105) {
                        continue;
                    }

                    Coordinates coords = new Coordinates(x, y);
                    Discipline discipline = new Discipline(discName, selfStudyHours);
                    LabWork lab = new LabWork(id, name, coords, creationDate, minimalPoint, difficulty, discipline);
                    map.put(key, lab);
                } catch (Exception e) {
                }
            }
        }
        return map;
    }

    /**
     * Записывает все пары ключ–значение в CSV (одна строка на элемент).
     *
     * @param map коллекция для сохранения
     * @throws IOException при ошибке записи или создания каталога
     */
    public static void save(Map<Long, LabWork> map) throws IOException {
        Path path = getFilePath();
        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
        try (OutputStreamWriter writer = new OutputStreamWriter(
                Files.newOutputStream(path), StandardCharsets.UTF_8)) {
            for (Map.Entry<Long, LabWork> e : map.entrySet()) {
                LabWork lab = e.getValue();
                String line = e.getKey() + ","
                        + lab.getId() + ","
                        + escape(lab.getName()) + ","
                        + lab.getCoordinates().getX() + ","
                        + lab.getCoordinates().getY() + ","
                        + lab.getCreationDate().toString() + ","
                        + lab.getMinimalPoint() + ","
                        + (lab.getDifficulty() == null ? "" : lab.getDifficulty().name()) + ","
                        + escape(lab.getDiscipline().getName()) + ","
                        + (lab.getDiscipline().getSelfStudyHours() == null ? "" : lab.getDiscipline().getSelfStudyHours());
                writer.write(line + "\n");
            }
        }
    }

    private static final String DEFAULT_FILE = "data.csv";

    /**
     * Определяет путь к CSV: переменная окружения {@code LAB5_DATA_FILE}, иначе {@code COLLECTION_CSV},
     * иначе файл {@code data.csv} в текущем рабочем каталоге (абсолютный нормализованный путь).
     *
     * @return путь к файлу данных
     */
    public static Path getFilePath() {
        String env = System.getenv("LAB5_DATA_FILE");
        if (env == null || env.trim().isEmpty()) {
            env = System.getenv("COLLECTION_CSV");
        }
        if (env == null || env.trim().isEmpty()) {
            return Paths.get(DEFAULT_FILE).toAbsolutePath().normalize();
        }
        return Paths.get(env.trim());
    }

    private static String[] parseCsvLine(String line) {
        java.util.List<String> result = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if ((c == ',' && !inQuotes)) {
                result.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result.toArray(new String[0]);
    }

    private static String escape(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String unescape(String s) {
        if (s == null) return "";
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }
}
