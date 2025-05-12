package parser;

import java.sql.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class xmlParser {
    private movieParser mp;
    private starParser sp;

    private AtomicInteger inserted = new AtomicInteger(0);
    private AtomicInteger duplicates = new AtomicInteger(0);
    private final AtomicInteger failed = new AtomicInteger(0);

    public xmlParser() {}

    private void runParsersConcurrently() {
        System.out.println("Parsing XML data...");
        System.out.println();

        CountDownLatch movieDone = new CountDownLatch(1);
        CountDownLatch genreDone = new CountDownLatch(1);
        CountDownLatch starDone = new CountDownLatch(1);
        
        Thread movieThread = new Thread(() -> {
            try {
                mp = new movieParser();
                mp.parseDocument();
                mp.printData();

                try (Connection connection = DriverManager.getConnection(
                             "jdbc:mysql://localhost:3306/moviedb",
                             "mytestuser",
                             "My6$Password")) {

                    connection.setAutoCommit(false);

                    try {
                        int in = 0;
                        int dup = 0;
                        int fail = 0;

                        for (Movie m : mp.getMovies()) {
                            try (PreparedStatement statement = connection.prepareStatement("INSERT INTO movies (id, title, year, director) VALUES (UUID(), ?, ?, ?); ")) {
                                statement.setString(1, m.getTitle());
                                statement.setInt(2, m.getYear());
                                statement.setString(3, m.getDirector());

                                int result = statement.executeUpdate();
                                if (result == 1) {
                                    inserted.incrementAndGet();
                                    ++in;

                                } else {
                                    failed.incrementAndGet();
                                    fail++;
                                }

                            } catch (SQLException e) {
                                if (e.getSQLState().startsWith("23")) {
                                    duplicates.incrementAndGet();
                                    dup++;
                                } else {
                                    failed.incrementAndGet();
                                    fail++;
                                    System.out.println("SQL Error: " + e.getMessage());
                                }
                            }
                        }
                        connection.commit();
                        System.out.println("Movies | in: " + in + " dup: " + dup + " fail: " + fail);
                    }

                    catch (Exception e) {
                        connection.rollback();
                        System.out.println("Transaction rolled back due to error: " + e.getMessage());
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            movieDone.countDown();
        });

        Thread genreThread = new Thread(() -> {
            try {
                try {
                    movieDone.await();
                }
                catch (InterruptedException e) {
                    e.printStackTrace();
                }

                try (Connection connection = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/moviedb",
                        "mytestuser",
                        "My6$Password")) {

                    connection.setAutoCommit(false);

                    try {
                        int in = 0;
                        int dup = 0;
                        int fail = 0;

                        for (String genre : mp.getGenres()) {
                            try (PreparedStatement statement = connection.prepareStatement("INSERT INTO genres (`name`) VALUES (?); ")) {
                                statement.setString(1, genre);

                                int result = statement.executeUpdate();
                                if (result == 1) {
                                    inserted.incrementAndGet();
                                    ++in;
                                } else {
                                    failed.incrementAndGet();
                                    ++fail;
                                }

                            } catch (SQLException e) {
                                if (e.getSQLState().startsWith("23")) {
                                    duplicates.incrementAndGet();
                                    ++dup;
                                } else {
                                    failed.incrementAndGet();
                                    ++fail;
                                    System.out.println("SQL Error: " + e.getMessage());
                                }
                            }
                        }
                        connection.commit();
                        System.out.println("Genres | in: " + in + " dup: " + dup + " fail: " + fail);
                    }

                    catch (Exception e) {
                        connection.rollback();
                        System.out.println("Transaction rolled back due to error: " + e.getMessage());
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            genreDone.countDown();
        });

        Thread starThread = new Thread(() -> {
            try {
                sp = new starParser();
                sp.parseDocument();
                sp.printData();

                try (Connection connection = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/moviedb",
                        "mytestuser",
                        "My6$Password")) {

                    connection.setAutoCommit(false);

                    try {
                        int in = 0;
                        int dup = 0;
                        int fail = 0;

                        for (Star s : sp.getStars()) {
                            try (PreparedStatement statement = connection.prepareStatement("INSERT INTO stars (id, name, birthYear) VALUES (UUID(), ?, ?); ")) {
                                statement.setString(1, s.getName());

                                int year = s.getBirthYear();
                                if (year == -1) {
                                    statement.setNull(2, Types.INTEGER);
                                }

                                else {
                                    statement.setInt(2, year);
                                }

                                int result = statement.executeUpdate();

                                if (result == 1) {
                                    inserted.incrementAndGet();
                                    ++in;
                                } else {
                                    failed.incrementAndGet();
                                    ++fail;
                                }

                            } catch (SQLException e) {
                                if (e.getSQLState().startsWith("23")) {
                                    duplicates.incrementAndGet();
                                    ++dup;
                                } else {
                                    failed.incrementAndGet();
                                    ++fail;
                                    System.out.println("SQL Error: " + e.getMessage());
                                }
                            }
                        }
                        connection.commit();
                        System.out.println("Stars | in: " + in + " dup: " + dup + " fail: " + fail);
                    }

                    catch (Exception e) {
                        connection.rollback();
                        System.out.println("Transaction rolled back due to error: " + e.getMessage());
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            starDone.countDown();
        });

        Thread genresInMoviesThread = new Thread(() -> {
            try {
                movieDone.await();
                genreDone.await();

            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            try {
                try (Connection connection = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/moviedb",
                        "mytestuser",
                        "My6$Password")) {

                    connection.setAutoCommit(false);

                    try {
                        int in = 0;
                        int dup = 0;
                        int fail = 0;

                        for (Pair<String, Movie> pair : mp.getInGenres()) {
                            try (PreparedStatement statement = connection.prepareStatement("INSERT INTO genres_in_movies (genreId, movieId) " +
                                    "SELECT g.id, m.id " +
                                    "FROM genres g, movies m " +
                                    "WHERE g.name = ? AND m.title = ? AND m.year = ? AND m.director = ?; ")) {

                                String genreName = pair.getKey();
                                Movie movie = pair.getValue();

                                statement.setString(1, genreName);
                                statement.setString(2, movie.getTitle());
                                statement.setInt(3, movie.getYear());
                                statement.setString(4, movie.getDirector());

                                int result = statement.executeUpdate();

                                if (result == 1) {
                                    inserted.incrementAndGet();
                                    ++in;
                                } else {
                                    failed.incrementAndGet();
                                    ++fail;
                                }

                            } catch (SQLException e) {
                                if (e.getSQLState().startsWith("23")) {
                                    duplicates.incrementAndGet();
                                    ++dup;
                                } else {
                                    failed.incrementAndGet();
                                    ++fail;
                                    System.out.println("SQL Error: " + e.getMessage());
                                }
                            }
                        }
                        connection.commit();
                        System.out.println("GenresInMovies | in: " + in + " dup: " + dup + " fail: " + fail);
                    }

                    catch (Exception e) {
                        connection.rollback();
                        System.out.println("Transaction rolled back due to error: " + e.getMessage());
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

        });

        Thread starsInMoviesThread = new Thread(() -> {
            try {
                movieDone.await();
                starDone.await();

            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            try {
                try (Connection connection = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/moviedb",
                        "mytestuser",
                        "My6$Password")) {

                    connection.setAutoCommit(false);

                    try {
                        int in = 0;
                        int dup = 0;
                        int fail = 0;

                        for (Pair<Movie, Star> pair : sp.getInMovies()) {
                            try (PreparedStatement statement = connection.prepareStatement("INSERT INTO stars_in_movies (movieId, starId) " +
                                    "SELECT m.id, s.id " +
                                    "FROM movies m, stars s " +
                                    "WHERE m.title = ? AND m.director = ? AND s.name = ? AND s.birthYear = ? " +
                                    "LIMIT 1; ")) {

                                Movie movie = pair.getKey();
                                Star star = pair.getValue();

                                statement.setString(1, movie.getTitle());
                                statement.setString(2, movie.getDirector());
                                statement.setString(3, star.getName());

                                int year = star.getBirthYear();
                                if (year == -1) {
                                    statement.setNull(4, Types.INTEGER);
                                }

                                else {
                                    statement.setInt(4, year);
                                }

                                int result = statement.executeUpdate();

                                if (result == 1) {
                                    ++in;
                                    inserted.incrementAndGet();
                                } else {
                                    failed.incrementAndGet();
                                    ++fail;
                                }

                            } catch (SQLException e) {
                                if (e.getSQLState().startsWith("23")) {
                                    duplicates.incrementAndGet();
                                    ++dup;
                                } else {
                                    failed.incrementAndGet();
                                    ++fail;
                                    System.out.println("SQL Error: " + e.getMessage());
                                }
                            }
                        }
                        connection.commit();
                        System.out.println("StarInMovies | in: " + in + " dup: " + dup + " fail: " + fail);
                    }

                    catch (Exception e) {
                        connection.rollback();
                        System.out.println("Transaction rolled back due to error: " + e.getMessage());
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

        });

        movieThread.start();
        genreThread.start();
        starThread.start();
        genresInMoviesThread.start();
        starsInMoviesThread.start();

        try {
            movieThread.join();
            genreThread.join();
            starThread.join();
            genresInMoviesThread.join();
            starsInMoviesThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        printData();
    }

    private void runParsers() {
        movieParser movieParser = new movieParser();
        starParser starParser = new starParser();

        mp = movieParser;
        sp = starParser;

        mp.parseDocument();
        sp.parseDocument();

        printData();
    }

    public void printData() {
        System.out.println("Total rows inserted: " + inserted.get());
        System.out.println("Total duplicate rows: " + duplicates.get());
        System.out.println("Total failed insertions: " + failed.get());
    }

    public static void main(String[] args) {
        xmlParser xp = new xmlParser();

        //xp.runParsers();
        xp.runParsersConcurrently();
    }
}
