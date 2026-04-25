import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Scanner;

/**
 * Точка входа приложения: загрузка коллекции из CSV, создание менеджера и интерактивный цикл команд.
 * <p>
 * Обработка команд делегируется {@link CommandRunner}; при ошибке чтения файла коллекция
 * инициализируется пустой.
 */
public class Main {

    /**
     * Загружает данные, создаёт {@link CollectionManager}, {@link UserInput} и {@link CommandRunner},
     * затем в цикле читает строки из стандартного ввода до конца потока или команды {@code exit}.
     *
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        LinkedHashMap<Long, LabWork> initial;
        try {
            initial = CsvFileManager.load();
        } catch (IOException e) {
            System.err.println("Ошибка при чтении файла: " + e.getMessage());
            initial = new LinkedHashMap<>();
        }

        CollectionManager manager = new CollectionManager(initial);
        Scanner scanner = new Scanner(System.in);
        UserInput input = new UserInput(scanner, true);
        CommandRunner runner = new CommandRunner(manager, input, System.out);

        System.out.println("Введите help, чтобы посмотреть доступные команды.");

        while (true) {
            try {
                System.out.print("> ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\s+", 2);
                String cmd = parts[0].toLowerCase();
                String rest = parts.length > 1 ? parts[1].trim() : "";

                if (runner.execute(cmd, rest)) {
                    break;
                }
            } catch (Exception e) {
                System.err.println("Ошибка: " + e.getMessage());
            }
        }
    }
}
