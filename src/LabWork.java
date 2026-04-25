import java.time.ZonedDateTime;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Элемент коллекции — лабораторная работа.
 * Реализует естественный порядок по полю {@code minimalPoint} ({@link Comparable}).
 */
public class LabWork implements Comparable<LabWork> {
    private long id;
    private String name;
    private Coordinates coordinates;
    private ZonedDateTime creationDate;
    private float minimalPoint;
    private Difficulty difficulty;
    private Discipline discipline;

    /**
     * Конструктор для ввода с консоли: {@code id} и {@code creationDate} задаются при вставке в коллекцию
     * ({@link CollectionManager#insert(Long, LabWork)}).
     *
     * @param name название
     * @param coordinates координаты
     * @param minimalPoint минимальный балл (&gt; 0)
     * @param difficulty сложность (может быть {@code null})
     * @param discipline дисциплина
     * @throws IllegalArgumentException при нарушении ограничений полей
     */
    public LabWork(String name, Coordinates coordinates, float minimalPoint,
                   Difficulty difficulty, Discipline discipline) {
        setName(name);
        setCoordinates(coordinates);
        setMinimalPoint(minimalPoint);
        this.difficulty = difficulty;
        setDiscipline(discipline);
    }

    /**
     * Полный конструктор для десериализации (например из CSV).
     *
     * @param id уникальный идентификатор (&gt; 0)
     * @param name название
     * @param coordinates координаты
     * @param creationDate дата создания
     * @param minimalPoint минимальный балл (&gt; 0)
     * @param difficulty сложность (может быть {@code null})
     * @param discipline дисциплина
     * @throws IllegalArgumentException при нарушении ограничений полей
     */
    public LabWork(long id, String name, Coordinates coordinates, ZonedDateTime creationDate,
                   float minimalPoint, Difficulty difficulty, Discipline discipline) {
        setId(id);
        setName(name);
        setCoordinates(coordinates);
        setCreationDate(creationDate);
        setMinimalPoint(minimalPoint);
        this.difficulty = difficulty;
        setDiscipline(discipline);
    }

    /**
     * @return идентификатор элемента
     */
    public long getId() {
        return id;
    }

    /**
     * @param id новый идентификатор (&gt; 0)
     * @throws IllegalArgumentException если {@code id} &le; 0
     */
    public void setId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("id должно быть больше 0");
        }
        this.id = id;
    }

    /**
     * @return название лабораторной работы
     */
    public String getName() {
        return name;
    }

    /**
     * @param name новое название
     * @throws IllegalArgumentException если {@code name} равен {@code null} или пустой после {@code trim}
     */
    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Поле name не может быть null или пустым");
        }
        this.name = name.trim();
    }

    /**
     * @return координаты
     */
    public Coordinates getCoordinates() {
        return coordinates;
    }

    /**
     * @param coordinates новые координаты
     * @throws IllegalArgumentException если {@code coordinates} равен {@code null}
     */
    public void setCoordinates(Coordinates coordinates) {
        if (coordinates == null) {
            throw new IllegalArgumentException("Поле coordinates не может быть null");
        }
        this.coordinates = coordinates;
    }

    /**
     * @return дата создания записи
     */
    public ZonedDateTime getCreationDate() {
        return creationDate;
    }

    /**
     * @param creationDate новая дата создания
     * @throws IllegalArgumentException если {@code creationDate} равен {@code null}
     */
    public void setCreationDate(ZonedDateTime creationDate) {
        if (creationDate == null) {
            throw new IllegalArgumentException("Поле creationDate не может быть null");
        }
        this.creationDate = creationDate;
    }

    /**
     * @return минимальный балл
     */
    public float getMinimalPoint() {
        return minimalPoint;
    }

    /**
     * @param minimalPoint новое значение (&gt; 0)
     * @throws IllegalArgumentException если {@code minimalPoint} &le; 0
     */
    public void setMinimalPoint(float minimalPoint) {
        if (minimalPoint <= 0) {
            throw new IllegalArgumentException("minimalPoint должно быть больше 0");
        }
        this.minimalPoint = minimalPoint;
    }

    /**
     * @return сложность или {@code null}
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /**
     * @param difficulty новая сложность (допускается {@code null})
     */
    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    /**
     * @return дисциплина
     */
    public Discipline getDiscipline() {
        return discipline;
    }

    /**
     * @param discipline новая дисциплина
     * @throws IllegalArgumentException если {@code discipline} равен {@code null}
     */
    public void setDiscipline(Discipline discipline) {
        if (discipline == null) {
            throw new IllegalArgumentException("Поле discipline не может быть null");
        }
        this.discipline = discipline;
    }

    /**
     * Сравнивает по {@code minimalPoint} (возрастающий порядок),
     * при равенстве — по {@code id}.
     *
     * @param o другой элемент
     * @return результат сравнения
     */
    @Override
    public int compareTo(LabWork o) {
        int byPoint = Float.compare(this.minimalPoint, o.minimalPoint);
        if (byPoint != 0) {
            return byPoint;
        }
        return Long.compare(this.id, o.id);
    }

    /**
     * @return строковое представление всех полей
     */
    @Override
    public String toString() {
        return "LabWork{id=" + id + ", name='" + name + "', coordinates=" + coordinates
                + ", creationDate=" + creationDate + ", minimalPoint=" + formatOneDecimal(minimalPoint)
                + ", difficulty=" + difficulty + ", discipline=" + discipline + "}";
    }

    private String formatOneDecimal(double value) {
        return BigDecimal.valueOf(value)
                .setScale(1, RoundingMode.DOWN)
                .toPlainString();
    }
}
