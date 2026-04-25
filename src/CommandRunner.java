import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Scanner;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;

/**
 * Выполнение пользовательских команд над {@link CollectionManager}.
 * Поддерживает интерактивный режим и выполнение скрипта из файла с ограничением глубины вложенности
 * и защитой от рекурсивного повторного открытия одного и того же файла.
 */
public class CommandRunner {

    private static final int MAX_SCRIPT_DEPTH = 10;

    private final CollectionManager manager;
    private final UserInput input;
    private final PrintStream out;
    private final Set<Path> openedScripts;
    private final int scriptDepth;

    /**
     * Создаёт обработчик для интерактивного ввода (глубина скриптов 0, пустой набор открытых файлов).
     *
     * @param manager менеджер коллекции
     * @param input источник ввода (обычно с {@code interactive == true})
     * @param out поток для сообщений пользователю
     */
    public CommandRunner(CollectionManager manager, UserInput input, PrintStream out) {
        this(manager, input, out, new HashSet<Path>(), 0);
    }

    /**
     * Создаёт обработчик для вложенного выполнения скрипта.
     *
     * @param manager менеджер коллекции
     * @param input ввод из скрипта ({@code interactive} обычно {@code false})
     * @param out поток вывода
     * @param openedScripts абсолютные нормализованные пути уже открытых скриптов
     * @param scriptDepth текущая глубина вложенности вызовов скриптов
     */
    public CommandRunner(CollectionManager manager, UserInput input, PrintStream out,
                         Set<Path> openedScripts, int scriptDepth) {
        this.manager = manager;
        this.input = input;
        this.out = out;
        this.openedScripts = openedScripts;
        this.scriptDepth = scriptDepth;
    }

    /**
     * Выполняет одну команду.
     *
     * @param cmd имя команды (регистр не важен для известных команд)
     * @param rest остаток строки после команды (аргументы)
     * @return {@code true}, если нужно завершить приложение (команда {@code exit})
     */
    public boolean execute(String cmd, String rest) {
        switch (cmd) {
            case "help":
                printHelp();
                break;
            case "info":
                printInfo();
                break;
            case "show":
                show();
                break;
            case "insert":
                runInsert(rest);
                break;
            case "update":
                runUpdate(rest);
                break;
            case "remove_key":
                runRemoveKey(rest);
                break;
            case "clear":
                manager.clear();
                out.println("Коллекция очищена.");
                break;
            case "save":
                runSave();
                break;
            case "exec":
            case "execute_script":
                runExecuteScript(rest);
                break;
            case "exit":
                out.println("Завершение работы без сохранения.");
                return true;
            case "rmlower":
            case "remove_lower":
                runRemoveLower();
                break;
            case "rig":
            case "replace_if_greater":
                runReplaceIfGreater(rest);
                break;
            case "rgk":
            case "remove_greater_key":
                runRemoveGreaterKey(rest);
                break;
            case "sum_mp":
            case "sum_of_minimal_point":
                out.println("Сумма minimalPoint: " + manager.sumOfMinimalPoint());
                break;
            case "unique_mp":
            case "print_unique_minimal_point":
                out.println("Уникальные minimalPoint: " + manager.uniqueMinimalPoints());
                break;
            case "desc_mp":
            case "print_field_descending_minimal_point":
                out.println("minimalPoint по убыванию: " + manager.minimalPointsDescending());
                break;
            default:
                out.println("Неизвестная команда. Введите help для справки.");
        }
        return false;
    }

    /**
     * Выводит краткое описание всех поддерживаемых команд в {@link #out}.
     */
    public void printHelp() {
        out.println("help — справка по командам");
        out.println("info — информация о коллекции");
        out.println("show — вывести все элементы");
        out.println("insert <key> — добавить элемент с ключом key (далее ввод полей по одному)");
        out.println("update <id> — обновить выбранные поля элемента по id");
        out.println("remove_key <key> — удалить по ключу");
        out.println("clear — очистить коллекцию");
        out.println("save — сохранить в файл");
        out.println("execute_script <file_name> (exec) — выполнить скрипт из файла");
        out.println("exit — выход без сохранения");
        out.println("remove_lower {element} (rmlower) — удалить все элементы, меньшие заданного элемента");
        out.println("replace_if_greater <key> {element} (rig) — заменить по ключу, если новый элемент больше текущего");
        out.println("remove_greater_key <key> (rgk) — удалить все элементы с ключом больше заданного");
        out.println("sum_of_minimal_point (sum_mp) — сумма minimalPoint");
        out.println("print_unique_minimal_point (unique_mp) — уникальные значения поля minimalPoint всех элементов в коллекции");
        out.println("print_field_descending_minimal_point (desc_mp) — значения поля minimalPoint всех элементов в порядке убывания");
    }

    private void printInfo() {
        out.println("Информация о коллекции:");
        out.println("Тип коллекции:");
        out.println("java.util.LinkedHashMap<Long, LabWork>");
        out.println("Дата инициализации:");
        out.println(String.valueOf(manager.getInitializationDate()));
        out.println("Количество элементов:");
        out.println(String.valueOf(manager.getCollection().size()));
    }

    private void show() {
        if (manager.getCollection().isEmpty()) {
            out.println("Коллекция пуста.");
            return;
        }
        manager.getCollection().forEach((key, lab) -> {
            out.println("Элемент:");
            out.println("Key:");
            out.println(String.valueOf(key));
            out.println("id:");
            out.println(String.valueOf(lab.getId()));
            out.println("name:");
            out.println(lab.getName());
            out.println("coordinates:");
            out.println(String.valueOf(lab.getCoordinates()));
            out.println("creationDate:");
            out.println(String.valueOf(lab.getCreationDate()));
            out.println("minimalPoint:");
            out.println(formatOneDecimal(lab.getMinimalPoint()));
            out.println("difficulty:");
            out.println(String.valueOf(lab.getDifficulty()));
            out.println("discipline:");
            out.println(String.valueOf(lab.getDiscipline()));
            out.println();
        });
    }

    private String formatOneDecimal(double value) {
        return BigDecimal.valueOf(value)
                .setScale(1, RoundingMode.DOWN)
                .toPlainString();
    }

    private void runInsert(String rest) {
        Long key = parseLongKey(rest, "insert");
        if (key == null) return;
        if (manager.containsKey(key)) {
            out.println("Элемент с ключом " + key + " уже существует.");
            return;
        }
        try {
            LabWork element = input.readLabWork();
            manager.insert(key, element);
            out.println("Элемент добавлен с ключом " + key + ".");
        } catch (Exception e) {
            out.println("Ошибка ввода: " + e.getMessage());
        }
    }

    private void runUpdate(String rest) {
        if (rest == null || rest.trim().isEmpty()) {
            out.println("Укажите id: update <id>");
            return;
        }
        long id;
        try {
            id = Long.parseLong(rest.trim().split("\\s+")[0]);
        } catch (NumberFormatException e) {
            out.println("Ошибка: id должно быть числом.");
            return;
        }
        LabWork target = manager.findById(id);
        if (target == null) {
            out.println("Элемент с id " + id + " не найден.");
            return;
        }
        try {
            out.println("Что изменить?");
            out.println("1 - name");
            out.println("2 - coordinates");
            out.println("3 - minimalPoint");
            out.println("4 - difficulty");
            out.println("5 - discipline");
            out.println("6 - все поля");

            Integer choice = input.readInt("Выберите пункт (1-6): ", false);
            if (choice == null || choice < 1 || choice > 6) {
                out.println("Ошибка: выберите число от 1 до 6.");
                return;
            }

            switch (choice) {
                case 1:
                    target.setName(input.readNonEmptyString("Введите новое name: ", false));
                    break;
                case 2:
                    target.setCoordinates(input.readCoordinates());
                    break;
                case 3:
                    target.setMinimalPoint(input.readFloatGreaterZero("Введите новый minimalPoint (float > 0): "));
                    break;
                case 4:
                    target.setDifficulty(input.readDifficulty(
                            "Введите difficulty (0 — пусто, 1 — VERY_EASY, 2 — IMPOSSIBLE, 3 — HOPELESS): "
                    ));
                    break;
                case 5:
                    target.setDiscipline(input.readDiscipline());
                    break;
                case 6:
                    target.setName(input.readNonEmptyString("Введите новое name: ", false));
                    target.setCoordinates(input.readCoordinates());
                    target.setMinimalPoint(input.readFloatGreaterZero("Введите новый minimalPoint (float > 0): "));
                    target.setDifficulty(input.readDifficulty(
                            "Введите difficulty (0 — пусто, 1 — VERY_EASY, 2 — IMPOSSIBLE, 3 — HOPELESS): "
                    ));
                    target.setDiscipline(input.readDiscipline());
                    break;
                default:
                    break;
            }

            out.println("Элемент с id " + id + " обновлён.");
        } catch (Exception e) {
            out.println("Ошибка ввода: " + e.getMessage());
        }
    }

    private void runRemoveKey(String rest) {
        Long key = parseLongKey(rest, "remove_key");
        if (key == null) return;
        LabWork removed = manager.removeByKey(key);
        if (removed != null) {
            out.println("Элемент с ключом " + key + " удалён.");
        } else {
            out.println("Элемент с ключом " + key + " не найден.");
        }
    }

    private void runSave() {
        try {
            manager.save();
            out.println("Коллекция сохранена в файл.");
        } catch (IOException e) {
            out.println("Ошибка сохранения: " + e.getMessage());
        }
    }

    private void runExecuteScript(String rest) {
        if (rest == null || rest.trim().isEmpty()) {
            out.println("Укажите имя файла: execute_script <file_name>");
            return;
        }
        String fileName = rest.trim().split("\\s+")[0];
        Path path = Paths.get(fileName);
        if (!Files.exists(path) || !Files.isReadable(path)) {
            out.println("Файл не найден или недоступен: " + fileName);
            return;
        }
        try {
            runScript(path);
        } catch (IOException e) {
            out.println("Ошибка чтения скрипта: " + e.getMessage());
        }
    }

    private void runScript(Path path) throws IOException {
        if (scriptDepth >= MAX_SCRIPT_DEPTH) {
            out.println("Превышена глубина вложенности скриптов.");
            return;
        }
        Path abs = path.toAbsolutePath().normalize();
        if (openedScripts.contains(abs)) {
            out.println("Рекурсивный вызов скрипта запрещён: " + path);
            return;
        }
        openedScripts.add(abs);
        try {
            Scanner scriptScanner = new Scanner(Files.newBufferedReader(path));
            try {
                UserInput scriptInput = new UserInput(scriptScanner, false);
                CommandRunner scriptRunner = new CommandRunner(manager, scriptInput, out, openedScripts, scriptDepth + 1);
                while (scriptScanner.hasNextLine()) {
                    String line = scriptScanner.nextLine().trim();
                    if (line.isEmpty()) continue;
                    String[] parts = line.split("\\s+", 2);
                    String cmd = parts[0].toLowerCase();
                    String args = parts.length > 1 ? parts[1].trim() : "";
                    if (scriptRunner.execute(cmd, args)) break;
                }
            } finally {
                scriptScanner.close();
            }
        } finally {
            openedScripts.remove(abs);
        }
    }

    private void runRemoveLower() {
        try {
            LabWork ref = input.readLabWork();
            int n = manager.removeLower(ref);
            out.println("Удалено элементов: " + n);
        } catch (Exception e) {
            out.println("Ошибка ввода: " + e.getMessage());
        }
    }

    private void runReplaceIfGreater(String rest) {
        Long key = parseLongKey(rest, "replace_if_greater");
        if (key == null) return;
        if (!manager.containsKey(key)) {
            out.println("Элемент с ключом " + key + " не найден.");
            return;
        }
        try {
            LabWork element = input.readLabWork();
            if (manager.replaceIfGreater(key, element)) {
                out.println("Элемент с ключом " + key + " заменён.");
            } else {
                out.println("Новое значение не больше старого, замена не выполнена.");
            }
        } catch (Exception e) {
            out.println("Ошибка ввода: " + e.getMessage());
        }
    }

    private void runRemoveGreaterKey(String rest) {
        Long key = parseLongKey(rest, "remove_greater_key");
        if (key == null) return;
        int n = manager.removeGreaterKey(key);
        out.println("Удалено элементов: " + n);
    }

    private Long parseLongKey(String rest, String cmdName) {
        if (rest == null || rest.trim().isEmpty()) {
            out.println("Укажите ключ: " + cmdName + " <key>");
            return null;
        }
        String keyStr = rest.trim().split("\\s+")[0];
        if (keyStr.isEmpty()) {
            out.println("Ключ не может быть пустым.");
            return null;
        }
        try {
            return Long.parseLong(keyStr);
        } catch (NumberFormatException e) {
            out.println("Ошибка: ключ должен быть числом типа long.");
            return null;
        }
    }
}
