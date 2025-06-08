package main.java.parser;

import java.util.Objects;
import java.util.UUID;

public class Star {
    private String id;
    private String name;
    private int birthYear;

    public Star() {
        this.id = UUID.randomUUID().toString();
        this.name = "";
        this.birthYear = -1;
    }

    public Star(String name, int birthYear) {
        this.name = name;
        this.birthYear = birthYear;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setBirthYear(int birthYear) {
        this.birthYear = birthYear;
    }

    public String getId() { return id; }

    public String getName() {
        return name;
    }

    public int getBirthYear() {
        return birthYear;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Star star = (Star) o;
        return birthYear == star.birthYear && Objects.equals(name, star.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, birthYear);
    }
}
