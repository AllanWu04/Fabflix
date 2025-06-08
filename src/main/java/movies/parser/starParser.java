package movies.parser;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashSet;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import org.xml.sax.helpers.DefaultHandler;

public class starParser extends DefaultHandler {

    private HashSet<Star> stars;
    private HashSet<Pair<String, Star>> InMovies;

    private String tempVal;
    private String tempDir;

    //to maintain context
    private Star tempStar;
    private Movie tempMovie;

    private ArrayList<String> errors;

    public starParser() {
        stars = new HashSet<>();
        InMovies = new HashSet<>();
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

            //get a new instance of movies.parser
            SAXParser sp = spf.newSAXParser();

            // set encoding
            FileInputStream fis = new FileInputStream("src/movies.parser/casts124.xml");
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

    public HashSet<Star> getStars() {
        return stars;
    }

    public HashSet<Pair<String, Star>> getInMovies() {
        return InMovies;
    }

    public ArrayList<String> getErrors() {
        return errors;
    }

    /**
     * Iterate through the list and print
     * the contents
     */
    public void printData() {

        System.out.println("******* starParser Data *******\n");

        System.out.println("Number of Stars - " + stars.size());
        System.out.println("Number of Stars in Movies - " + InMovies.size());
        System.out.println("Errors - " + errors.size());
        for(String error : errors) {
            System.out.println("\t" + error);
        }

        System.out.println("\n*******************************");
    }

    //Event Handlers
    public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
        //reset
        tempVal = "";

        // reset director
        if (qName.equalsIgnoreCase("is")) {
            tempDir = "";
        }

        // create a new Star
        else if (qName.equalsIgnoreCase("a")) {
            tempStar = new Star();
        }

        // create a new movie
        else if (qName.equalsIgnoreCase("t")) {
            tempMovie = new Movie();
            // use context of director
            tempMovie.setDirector(tempDir);
        }
    }

    public void characters(char[] ch, int start, int length) throws SAXException {
        tempVal += new String(ch, start, length);
    }

    public void endElement(String uri, String localName, String qName) throws SAXException {

        // save director context
        if (qName.equalsIgnoreCase("is")) {
            tempDir = tempVal.strip();

            if(tempDir.isEmpty()) {
                errors.add("ERROR: <is>\"" + tempVal + "\"</is>");
            }
        }

        else if (qName.equalsIgnoreCase("t")) {
            tempMovie.setTitle(tempVal.strip());

            if (tempMovie.getTitle().isEmpty()) {
                errors.add("ERROR: <t>\"" + tempVal + "\"</t>");
            }
        }

        // set Star name | OPTIMIZATION - SA CHECKER
        else if (qName.equalsIgnoreCase("a") && ! tempVal.replaceAll("\\s+", "").equalsIgnoreCase("sa")) {
            tempStar.setName(tempVal.strip());

            // add star if exists
            if (! tempStar.getName().isBlank()) {
                stars.add(tempStar);
            }

            else {
                errors.add("ERROR: <a>\"" + tempVal + "\"</a>");
            }

            // add relationship if both star and movie exist
            if (! tempStar.getName().isBlank() && ! tempMovie.getTitle().isBlank()) {
                InMovies.add(new Pair<>(tempMovie.getTitle() +"::" + tempMovie.getDirector(), tempStar));
            }
        }
    }

    public static void main(String[] args) {
        starParser sp = new starParser();
        sp.runParser();
    }
}