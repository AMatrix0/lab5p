/**
 * Дисциплина, к которой относится {@link LabWork}.
 * Название обязательно; часы самостоятельной работы могут быть {@code null}.
 */
public class Discipline {
    private String name;
    private Integer selfStudyHours;

    /**
     * @param name название дисциплины (не {@code null}, не пустая строка после обрезки пробелов)
     * @param selfStudyHours часы самостоятельной работы или {@code null}
     * @throws IllegalArgumentException если {@code name} некорректен
     */
    public Discipline(String name, Integer selfStudyHours) {
        setName(name);
        this.selfStudyHours = selfStudyHours;
    }

    /**
     * @return название дисциплины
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
     * @return часы самостоятельной работы или {@code null}
     */
    public Integer getSelfStudyHours() {
        return selfStudyHours;
    }

    /**
     * @param selfStudyHours новое значение часов или {@code null}
     */
    public void setSelfStudyHours(Integer selfStudyHours) {
        this.selfStudyHours = selfStudyHours;
    }

    /**
     * @return строковое представление дисциплины
     */
    @Override
    public String toString() {
        return "Discipline{name='" + name + "', selfStudyHours=" + selfStudyHours + "}";
    }
}
