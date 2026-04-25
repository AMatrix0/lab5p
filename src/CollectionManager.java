import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Управление коллекцией {@link LinkedHashMap} с ключом {@link Long} и значением {@link LabWork}:
 * вставка, обновление, удаление и запросы из условия лабораторной работы.
 */
public class CollectionManager {

    private final LinkedHashMap<Long, LabWork> collection;
    private final ZonedDateTime initializationDate;
    private long nextId = 1;

    /**
     * Создаёт менеджер с пустой коллекцией и фиксирует момент инициализации.
     */
    public CollectionManager() {
        this.collection = new LinkedHashMap<>();
        this.initializationDate = ZonedDateTime.now();
    }

    /**
     * Создаёт менеджер на основе загруженных данных; {@code nextId} вычисляется как максимальный
     * {@link LabWork#getId()} среди элементов плюс один.
     *
     * @param initial исходная карта (копируется)
     */
    public CollectionManager(LinkedHashMap<Long, LabWork> initial) {
        this.collection = new LinkedHashMap<>(initial);
        this.initializationDate = ZonedDateTime.now();
        this.nextId = collection.values().stream()
                .mapToLong(LabWork::getId)
                .max()
                .orElse(0) + 1;
    }

    /**
     * @return представление коллекции (та же карта, что хранится в менеджере)
     */
    public Map<Long, LabWork> getCollection() {
        return collection;
    }

    /**
     * @return дата и времени создания менеджера (инициализация коллекции в памяти)
     */
    public ZonedDateTime getInitializationDate() {
        return initializationDate;
    }

    /**
     * Выдаёт следующий свободный {@code id} для нового элемента и увеличивает внутренний счётчик.
     *
     * @return новый идентификатор
     */
    public long getNextId() {
        return nextId++;
    }

    /**
     * @param key ключ карты
     * @return {@code true}, если элемент с таким ключом есть
     */
    public boolean containsKey(Long key) {
        return collection.containsKey(key);
    }

    /**
     * Ищет элемент по полю {@link LabWork#getId()}, а не по ключу карты.
     *
     * @param id идентификатор {@link LabWork}
     * @return найденный элемент или {@code null}
     */
    public LabWork findById(long id) {
        return collection.values().stream()
                .filter(lab -> lab.getId() == id)
                .findFirst()
                .orElse(null);
    }

    /**
     * Вставляет элемент: назначает новый {@code id} и текущую дату создания.
     *
     * @param key ключ в карте
     * @param element элемент (будет изменён через сеттеры)
     */
    public void insert(Long key, LabWork element) {
        long id = getNextId();
        element.setId(id);
        element.setCreationDate(ZonedDateTime.now());
        collection.put(key, element);
    }

    /**
     * Заменяет элемент с заданным {@code id}, сохраняя его {@code id} и {@code creationDate}.
     *
     * @param id идентификатор {@link LabWork}
     * @param newElement новые данные
     * @return {@code true}, если элемент найден и обновлён
     */
    public boolean update(long id, LabWork newElement) {
        for (Map.Entry<Long, LabWork> e : new ArrayList<>(collection.entrySet())) {
            if (e.getValue().getId() == id) {
                Long key = e.getKey();
                newElement.setId(id);
                newElement.setCreationDate(e.getValue().getCreationDate());
                collection.put(key, newElement);
                return true;
            }
        }
        return false;
    }

    /**
     * @param key ключ
     * @return удалённый элемент или {@code null}
     */
    public LabWork removeByKey(Long key) {
        return collection.remove(key);
    }

    /** Удаляет все элементы из коллекции. */
    public void clear() {
        collection.clear();
    }

    /**
     * Удаляет все элементы, которые строго меньше эталона по {@link LabWork#compareTo(LabWork)}.
     *
     * @param reference эталонный элемент для сравнения
     * @return число удалённых элементов
     */
    public int removeLower(LabWork reference) {
        List<Long> toRemove = collection.entrySet().stream()
                .filter(e -> e.getValue().compareTo(reference) < 0)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        toRemove.forEach(collection::remove);
        return toRemove.size();
    }

    /**
     * Заменяет значение по ключу, только если новый элемент строго больше старого
     * по {@link LabWork#compareTo(LabWork)}. Сохраняются {@code id} и {@code creationDate} старого элемента.
     *
     * @param key ключ
     * @param newElement кандидат на замену
     * @return {@code true}, если замена выполнена
     */
    public boolean replaceIfGreater(Long key, LabWork newElement) {
        LabWork old = collection.get(key);
        if (old == null) return false;
        if (newElement.compareTo(old) <= 0) return false;
        newElement.setId(old.getId());
        newElement.setCreationDate(old.getCreationDate());
        collection.put(key, newElement);
        return true;
    }

    /**
     * Удаляет все пары, у которых ключ строго больше заданного.
     *
     * @param key граничный ключ
     * @return число удалённых элементов
     */
    public int removeGreaterKey(Long key) {
        List<Long> toRemove = collection.keySet().stream()
                .filter(k -> k > key)
                .collect(Collectors.toList());
        toRemove.forEach(collection::remove);
        return toRemove.size();
    }

    /**
     * @return сумма {@link LabWork#getMinimalPoint()} по всем элементам
     */
    public double sumOfMinimalPoint() {
        return collection.values().stream()
                .mapToDouble(LabWork::getMinimalPoint)
                .sum();
    }

    /**
     * @return множество уникальных значений {@code minimalPoint}
     */
    public Set<Float> uniqueMinimalPoints() {
        return collection.values().stream()
                .map(LabWork::getMinimalPoint)
                .collect(Collectors.toSet());
    }

    /**
     * @return список значений {@code minimalPoint} в порядке убывания
     */
    public List<Float> minimalPointsDescending() {
        return collection.values().stream()
                .map(LabWork::getMinimalPoint)
                .sorted((a, b) -> Float.compare(b, a))
                .collect(Collectors.toList());
    }

    /**
     * Сохраняет коллекцию через {@link CsvFileManager#save(Map)}.
     *
     * @throws IOException при ошибке записи файла
     */
    public void save() throws IOException {
        CsvFileManager.save(collection);
    }
}
