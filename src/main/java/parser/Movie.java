package main.java.parser;

import java.util.Objects;
import java.util.UUID;

public class Movie {

    private String id;
    private String title;
    private int year;
    private String director;

    public Movie() {
        this.id = UUID.randomUUID().toString();
        this.title = "";
        this.year = -1;
        this.director = "";
    }

    public Movie(String title, int year, String director) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.year = year;
        this.director = director;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setDirector(String director) {
        this.director = director;
    }

    public String getId() { return id; }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    public String getDirector() {
        return director;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Movie movie = (Movie) o;
        return year == movie.year && Objects.equals(title, movie.title) && Objects.equals(director, movie.director);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, year, director);
    }
}

