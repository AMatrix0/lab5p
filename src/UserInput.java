import java.util.Scanner;

/**
 * Чтение значений примитивов и составных типов из {@link Scanner}.
 * В интерактивном режиме выводит подсказки и сообщения об ошибках; в режиме скрипта приглашения отключены.
 */
public class UserInput {

    private final Scanner scanner;
    private final boolean interactive;

    /**
     * @param scanner источник строк (консоль или файл скрипта)
     * @param interactive {@code true} — печатать {@link #prompt(String)} и пояснения об ошибках на консоль
     */
    public UserInput(Scanner scanner, boolean interactive) {
        this.scanner = scanner;
        this.interactive = interactive;
    }

    /**
     * Читает следующую строку или возвращает пустую строку, если строк больше нет.
     *
     * @return содержимое строки без изменений или {@code ""}
     */
    public String readLine() {
        if (scanner.hasNextLine()) {
            return scanner.nextLine();
        }
        return "";
    }

    /**
     * Выводит текст приглашения, если {@link #interactive} равен {@code true}.
     *
     * @param message текст (без автоматического перевода строки)
     */
    public void prompt(String message) {
        if (interactive) {
            System.out.print(message);
        }
    }

    /**
     * Читает непустую строку с повтором при ошибке; пустой ввод трактуется как {@code null}, если разрешено.
     *
     * @param promptMessage текст приглашения
     * @param allowNull если {@code true}, пустая строка после {@code trim} даёт {@code null}
     * @return строка или {@code null}
     */
    public String readNonEmptyString(String promptMessage, boolean allowNull) {
        while (true) {
            prompt(promptMessage);
            String s = readLine();
            if (s == null) s = "";
            s = s.trim();
            if (s.isEmpty()) {
                if (allowNull) return null;
                if (interactive) System.out.println("Ошибка: значение не может быть пустым. Повторите ввод.");
                continue;
            }
            return s;
        }
    }

    /**
     * Читает {@code long} с нижней границей включительно.
     *
     * @param promptMessage приглашение
     * @param allowNull пустой ввод → {@code null}
     * @param minInclusive минимально допустимое значение
     * @return число или {@code null}
     */
    public Long readLong(String promptMessage, boolean allowNull, long minInclusive) {
        while (true) {
            prompt(promptMessage);
            String s = readLine();
            if (s != null) s = s.trim();
            if (s == null || s.isEmpty()) {
                if (allowNull) return null;
                if (interactive) System.out.println("Ошибка: введите число. Повторите ввод.");
                continue;
            }
            try {
                long v = Long.parseLong(s);
                if (v < minInclusive) {
                    if (interactive) System.out.println("Ошибка: число должно быть >= " + minInclusive + ". Повторите ввод.");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                if (interactive) System.out.println("Ошибка: введена строка вместо числа. Повторите ввод.");
            }
        }
    }

    /**
     * Читает {@code int}; при {@code allowNull} пустой ввод даёт {@code null}.
     *
     * @param promptMessage приглашение
     * @param allowNull допускается ли отсутствие значения
     * @return {@link Integer} или {@code null}
     */
    public Integer readInt(String promptMessage, boolean allowNull) {
        while (true) {
            prompt(promptMessage);
            String s = readLine();
            if (s != null) s = s.trim();
            if (s == null || s.isEmpty()) {
                if (allowNull) return null;
                if (interactive) System.out.println("Ошибка: введите число. Повторите ввод.");
                continue;
            }
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                if (interactive) System.out.println("Ошибка: введена строка вместо числа. Повторите ввод.");
            }
        }
    }

    /**
     * Читает положительный {@code float} (строго больше нуля).
     *
     * @param promptMessage приглашение
     * @return корректное значение
     */
    public float readFloatGreaterZero(String promptMessage) {
        while (true) {
            prompt(promptMessage);
            String s = readLine();
            if (s != null) s = s.trim();
            if (s == null || s.isEmpty()) {
                if (interactive) System.out.println("Ошибка: введите число. Повторите ввод.");
                continue;
            }
            try {
                s = s.replace(',', '.');
                float v = Float.parseFloat(s);
                if (v <= 0) {
                    if (interactive) System.out.println("Ошибка: значение должно быть больше 0. Повторите ввод.");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                if (interactive) System.out.println("Ошибка: введена строка вместо числа. Повторите ввод.");
            }
        }
    }

    /**
     * Читает {@code double} для координаты {@code x}: не {@code null}, не больше 105.
     *
     * @param promptMessage приглашение
     * @return значение в допустимом диапазоне
     */
    public Double readDoubleX(String promptMessage) {
        while (true) {
            prompt(promptMessage);
            String s = readLine();
            if (s != null) s = s.trim();
            if (s == null || s.isEmpty()) {
                if (interactive) System.out.println("Ошибка: поле не может быть null. Введите число. Повторите ввод.");
                continue;
            }
            try {
                s = s.replace(',', '.');
                double v = Double.parseDouble(s);
                if (v > 105) {
                    if (interactive) System.out.println("Ошибка: максимальное значение поля: 105. Повторите ввод.");
                    continue;
                }
                return v;
            } catch (NumberFormatException e) {
                if (interactive) System.out.println("Ошибка: введена строка вместо числа. Повторите ввод.");
            }
        }
    }

    /**
     * Читает константу перечисления (регистр имени не важен). При {@code allowNull} пустой ввод → {@code null}.
     *
     * @param promptMessage приглашение
     * @param enumClass класс enum
     * @param allowNull допускается ли {@code null}
     * @param <E> тип enum
     * @return константа или {@code null}
     */
    @SuppressWarnings("unchecked")
    public <E extends Enum<E>> E readEnum(String promptMessage, Class<E> enumClass, boolean allowNull) {
        if (interactive) {
            System.out.println("Допустимые значения: " + java.util.Arrays.toString(enumClass.getEnumConstants()));
        }
        while (true) {
            prompt(promptMessage);
            String s = readLine();
            if (s != null) s = s.trim();
            if (s == null || s.isEmpty()) {
                if (allowNull) return null;
                if (interactive) System.out.println("Ошибка: введите одну из констант. Повторите ввод.");
                continue;
            }
            try {
                return (E) Enum.valueOf(enumClass, s.toUpperCase());
            } catch (IllegalArgumentException e) {
                if (interactive) System.out.println("Ошибка: введена строка, не являющаяся именем константы. Повторите ввод.");
            }
        }
    }

    /**
     * Читает сложность в специальном формате:
     * {@code 0} или пустая строка — {@code null},
     * {@code 1} — {@link Difficulty#VERY_EASY},
     * {@code 2} — {@link Difficulty#IMPOSSIBLE},
     * {@code 3} — {@link Difficulty#HOPELESS}.
     * Также поддерживается ввод имени константы.
     *
     * @param promptMessage приглашение
     * @return выбранная сложность или {@code null}
     */
    public Difficulty readDifficulty(String promptMessage) {
        while (true) {
            prompt(promptMessage);
            String s = readLine();
            if (s != null) s = s.trim();
            if (s == null || s.isEmpty() || "0".equals(s)) {
                return null;
            }
            switch (s) {
                case "1":
                    return Difficulty.VERY_EASY;
                case "2":
                    return Difficulty.IMPOSSIBLE;
                case "3":
                    return Difficulty.HOPELESS;
                default:
                    try {
                        return Difficulty.valueOf(s.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        if (interactive) {
                            System.out.println("Ошибка: введите 0, 1, 2, 3 или имя константы difficulty.");
                        }
                    }
            }
        }
    }

    /**
     * Последовательно запрашивает поля {@link Coordinates}.
     *
     * @return новый объект координат
     */
    public Coordinates readCoordinates() {
        Double x = readDoubleX("Введите координату x (Double, макс. 105): ");
        int y = readInt("Введите координату y (int): ", false);
        return new Coordinates(x, y);
    }

    /**
     * Последовательно запрашивает поля {@link Discipline}.
     *
     * @return новая дисциплина
     */
    public Discipline readDiscipline() {
        String name = readNonEmptyString("Введите название дисциплины: ", false);
        Integer hours = readInt("Введите часы самостоятельной работы (Integer, пустая строка — null): ", true);
        return new Discipline(name, hours);
    }

    /**
     * Собирает {@link LabWork} из ввода; {@code id} и {@code creationDate} не запрашиваются
     * (их выставляет {@link CollectionManager}).
     *
     * @return новый элемент без установленных {@code id} и даты создания
     */
    public LabWork readLabWork() {
        String name = readNonEmptyString("Введите название (name): ", false);
        Coordinates coordinates = readCoordinates();
        float minimalPoint = readFloatGreaterZero("Введите minimalPoint (float > 0): ");
        Difficulty difficulty = readDifficulty(
                "Введите difficulty (0 — пусто, 1 — VERY_EASY, 2 — IMPOSSIBLE, 3 — HOPELESS): "
        );
        Discipline discipline = readDiscipline();
        return new LabWork(name, coordinates, minimalPoint, difficulty, discipline);
    }

    /**
     * @return {@code true}, если у сканера есть ещё строка
     */
    public boolean hasNextLine() {
        return scanner.hasNextLine();
    }
}
