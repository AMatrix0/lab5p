import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Вспомогательный класс координат для {@link LabWork}.
 * Поле {@code x} не может быть {@code null} и не превышает 105.
 */
public class Coordinates {
    private Double x;
    private int y;

    /**
     * Создаёт координаты с валидацией {@code x}.
     *
     * @param x координата по оси X (не {@code null}, не больше 105)
     * @param y координата по оси Y
     * @throws IllegalArgumentException если {@code x} равен {@code null} или {@code x} &gt; 105
     */
    public Coordinates(Double x, int y) {
        setX(x);
        setY(y);
    }

    /**
     * @return значение {@code x}
     */
    public Double getX() {
        return x;
    }

    /**
     * @param x новое значение {@code x}
     * @throws IllegalArgumentException если {@code x} равен {@code null} или {@code x} &gt; 105
     */
    public void setX(Double x) {
        if (x == null) {
            throw new IllegalArgumentException("Поле x не может быть null");
        }
        if (x > 105) {
            throw new IllegalArgumentException("Максимальное значение поля x: 105");
        }
        this.x = x;
    }

    /**
     * @return значение {@code y}
     */
    public int getY() {
        return y;
    }

    /**
     * @param y новое значение {@code y}
     */
    public void setY(int y) {
        this.y = y;
    }

    /**
     * @return строковое представление координат
     */
    @Override
    public String toString() {
        return "Coordinates{x=" + formatOneDecimal(x) + ", y=" + y + "}";
    }

    private String formatOneDecimal(double value) {
        return BigDecimal.valueOf(value)
                .setScale(1, RoundingMode.DOWN)
                .toPlainString();
    }
}
