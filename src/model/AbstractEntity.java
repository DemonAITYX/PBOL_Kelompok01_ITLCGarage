package model;

import java.util.Objects;

/**
 * Kelas abstrak induk semua entity. Menyimpan identitas (id) dan
 * memaksa subclass mendefinisikan label tampilannya (polymorphism).
 */
public abstract class AbstractEntity {

    private int id;

    protected AbstractEntity() {
        this(0);
    }

    protected AbstractEntity(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    /** Teks ringkas untuk ditampilkan di UI (combo box, log, dsb). */
    public abstract String getDisplayName();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AbstractEntity other = (AbstractEntity) o;
        return id != 0 && id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + id + ", " + getDisplayName() + "]";
    }
}
