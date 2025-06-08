package main.java.parser;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import org.xml.sax.helpers.DefaultHandler;

public class movieParser extends DefaultHandler {
    private HashSet<Movie> movies;
    private HashSet<String> genres;
    private HashMap<String, Movie> movieIds;
    private HashSet<Pair<String, Movie>> InGenres;

    private String tempVal;
    private String tempDir;

    //to maintain context
    private Movie tempMovie;

    private ArrayList<String> errors;

    public movieParser() {
        movies = new HashSet<>();
        genres = new HashSet<>();
        InGenres = new HashSet<>();
        movieIds = new HashMap<>();
        errors = new ArrayList<>();
    }

    public void runParser() {
        parseDocument();
        printData();
    }

    public void parseDocument() {

        //get a factory
        SAXParserFactory spf = SAXParserFactory.newInstance();

        try {

            //get a new instance of parser
            SAXParser sp = spf.newSAXParser();

            // set encoding
            FileInputStream fis = new FileInputStream("src/parser/mains243.xml");
            InputStreamReader isr = new InputStreamReader(fis, "ISO-8859-1");
            InputSource inputSource = new InputSource(isr);
            inputSource.setEncoding("ISO-8859-1");

            //parse the file and also register this class for call backs
            sp.parse(inputSource, this);

        } catch (SAXException se) {
            se.printStackTrace();
        } catch (ParserConfigurationException pce) {
            pce.printStackTrace();
        } catch (IOException ie) {
            ie.printStackTrace();
        }
    }

    public HashSet<Movie> getMovies() {
        return movies;
    }

    public HashSet<String> getGenres() {
        return genres;
    }

    public HashSet<Pair<String, Movie>> getInGenres() {
        return InGenres;
    }

    public HashMap<String, Movie> getMovieIds() { return movieIds; }

    public ArrayList<String> getErrors() {
        return errors;
    }

    /**
     * Iterate through the list and print
     * the contents
     */
    public void printData() {
        System.out.println("******* movieParser Data *******\n");

        System.out.println("Number of Movies - " + movies.size());
        System.out.println("Number of Genres - " + genres.size());
        System.out.println("Number of Movies in Genres - " + InGenres.size());
        System.out.println("Errors - " + errors.size());
        for(String error : errors) {
            System.out.println("\t" + error);
        }

        for(Movie movie : movies) {
            if (movie.getYear() == -1) {
                System.out.println("\t" + movie.getTitle());
            }
        }

        System.out.println("\n********************************");
    }

    //Event Handlers
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        //reset
        tempVal = "";

        // reset director
        if (qName.equalsIgnoreCase("dirname")) {
            tempDir = "";
        }

        // create a new movie
        else if (qName.equalsIgnoreCase("t")) {
            tempMovie = new Movie();
        }
    }

    public void characters(char[] ch, int start, int length) throws SAXException {
        tempVal += new String(ch, start, length);
    }

    public void endElement(String uri, String localName, String qName) throws SAXException {

        // save director context
        if (qName.equalsIgnoreCase("dirname")) {
            tempDir = tempVal.strip();

            if (tempDir.isEmpty()) {
                errors.add("ERROR: \"<dirname>" + tempVal + "</dirname>\"");
            }
        }

        if (qName.equalsIgnoreCase("t") && ! tempDir.isEmpty() && tempMovie != null) {
            String title = tempVal.strip();

            if (! title.isEmpty()) {
                tempMovie.setTitle(title);

                // use context of director from dirname
                tempMovie.setDirector(tempDir);
            }

            else {
                errors.add("ERROR: \"<t>" + tempVal + "</t>\"");
                tempMovie = null;
            }
        }

        if (tempMovie != null) {
            if (qName.equalsIgnoreCase("year")) {
                try {

                    int year = Integer.parseInt(tempVal.strip());

                    if (year <= 0 || year >= 2026) {
                        throw new NumberFormatException();
                    }


                    tempMovie.setYear(year);
                }

                catch (NumberFormatException nfe) {
                    errors.add("ERROR: \"<year>" + tempVal + "</year>\"");
                    tempMovie = null;
                }
            }

            // adds categories
            else if (qName.equalsIgnoreCase("cat")) {
                String genre = tempVal.strip();

                if(genre.isEmpty()) {
                    errors.add("ERROR: \"<cat>" + tempVal + "</cat>\"");
                }

                else {
                    genres.add(genre);
                    InGenres.add(new Pair<>(genre, tempMovie));
                }
            }

            else if (qName.equalsIgnoreCase("cats")) {
                movies.add(tempMovie);

                if (! movieIds.containsKey(tempMovie.getTitle() + "::" + tempMovie.getDirector())) {
                    movieIds.put(tempMovie.getTitle() + "::" + tempMovie.getDirector(), tempMovie);
                }
            }
        }
    }

    public static void main(String[] args) {
        movieParser mp = new movieParser();
        mp.runParser();
    }
}