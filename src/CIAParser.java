import com.sun.scenario.effect.impl.sw.sse.SSEBlend_SRC_OUTPeer;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import java.io.IOException;
import java.util.ArrayList;

public class CIAParser {
    private String baseURL;
    private Document currentDoc;
    ArrayList<String> countryLinks;
    ArrayList<String> countryList;
    ArrayList<String> oceanList;
    ArrayList<String> oceanLinks;
    ArrayList<String> newLinks;

    /**
     * Constructor that initializes the base URL and loads
     * the document produced from that URL
     */
    public CIAParser() {
        this.baseURL = "https://www.cia.gov/the-world-factbook/countries";
        try {
            this.currentDoc = Jsoup.connect(this.baseURL).get();
        } catch (IOException e) {
        }
    }


    /**
     * Uses the URL that lists the countries on Factbook to find the name of each country and add it and its links
     * to respective ArrayLists for later use
     * @return the ArrayList of country names
     */
    public ArrayList<String> getCountries() {
        this.countryList = new ArrayList<>();
        this.countryLinks = new ArrayList<>();
        try {
            Document countries =
                    Jsoup.connect("https://www.cia.gov/the-world-factbook/field/area/country-comparison").get();
            Elements articleElements = countries.select("a.text-button");  //gets all elements of type article

            for (Element article : articleElements) {
                String text = article.text();
                String linkHref = article.attr("abs:href");
                countryLinks.add(linkHref);
                countryList.add(text);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return countryList;
    }


    /**
     * Uses the map references link to find the region of each country, only sorts countries into a list if its
     * region matches the given parameter
     * @param region a String of the given parameter region
     * @return the ArrayList of countries in specified region
     */
    public ArrayList<String> sortCountriesByRegion(String region) {
        ArrayList<String> countriesByRegion = new ArrayList<>();
        if (region.equals("Caribbean")) {
            region = "Central America and the Caribbean";
        }
        if (region.equals("Central America")) {
            region = "Central America and the Caribbean";
        }
        this.newLinks = new ArrayList<>();

        try {
            Document newDoc = Jsoup.connect("https://www.cia.gov/the-world-factbook/field/map-references").get();
            Elements articleElements = newDoc.select("a");

            for (int i = 0; i < countryList.size(); i++) {
                for (Element article : articleElements) {
                    if (article.text().contains(countryList.get(i))) {
                        String mapReference = article.parent().nextElementSibling().text();
                        if (mapReference.equals(region)) {
                            countriesByRegion.add(countryList.get(i));
                            newLinks.add(countryLinks.get(i));
                        }
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
        return countriesByRegion;
    }


    /**
     * Uses the countries list and links to iterate through each country link and locate its flag description, prints
     * any country if its flag description contains BOTH colors
     * @param color1 given parameter for flag color
     * @param color2 second given parameter for flag color
     */
    public void getFlagColors(String color1, String color2) {
        System.out.println("The countries with " + color1 + " and " + color2 + " in their flag are: ");
        for (int i = 0; i < countryList.size(); i++) {
            try {
                Document newDoc = Jsoup.connect(countryLinks.get(i)).get();
                Elements articleElements = newDoc.select("a");
                for (Element article : articleElements)
                    if (article.text().contains("Flag")) {

                        Element flag = article.parent().nextElementSibling();

                        if (flag.text().contains(color1) && flag.text().contains(color2)) {
                            System.out.println(countryList.get(i));
                        }
                    }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    /**
     * Uses the oceans link in factbook to add each ocean and its links to respective ArrayLists
     */
    public void getOceans() {
        this.oceanList = new ArrayList<>();
        this.oceanLinks = new ArrayList<>();
        try {
            Document oceans = Jsoup.connect("https://www.cia.gov/the-world-factbook/oceans/").get();
            Elements articleElements = oceans.select("a.link-button");
            for (Element article : articleElements) {
                String text = article.text();
                String linkHref = article.attr("abs:href");
                oceanLinks.add(linkHref);
                oceanList.add(text);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    /**
     * Finds the lowest point by finding the element containing "elevation" and pattern matching through the
     * lowest point section. Prints the found point.
     * @param ocean given parameter of ocean to find lowest point
     */
    public void getLowestPoint(String ocean) {
        String lowest = "";
        for (int i = 0; i < oceanList.size(); i++) {
            if (ocean.equals(oceanList.get(i))) {
                try {
                    Document newDoc = Jsoup.connect(oceanLinks.get(i)).get();
                    Elements articleElements = newDoc.select("a");

                    for (Element article : articleElements)
                        if (article.text().contains("Elevation")) {
                            String elevation = article.parent().nextElementSibling().text();

                            Pattern pattern = Pattern.compile("lowest point:(.*) (.*?) m (.*?) depth:");
                            Matcher matcher = pattern.matcher(elevation);
                            if (matcher.find()) {
                                lowest += (matcher.group(2) + " meters");
                                System.out.println("The lowest point in the " + ocean + " is: " + lowest);
                            } else {
                                System.out.println("No lowest point");
                            }
                        }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    /**
     * Uses a newLinks arrayList of the links of countries in a specific region, pattern matches to find the element
     * and value containing the electricity production, if in the trillions, prioritizes, if no trillions, iterates
     * through countries containing production in the billions
     * @param countriesByRegion arrayList returned by sortCountriesByRegion
     * @param region given region
     */
    public void getHighestElectricity(ArrayList<String> countriesByRegion, String region) {
        double maxBillion = 0.0;
        double maxTrillion = 0.0;
        String number = "billion";
        String country = "";

        for (int i = 0; i < countriesByRegion.size(); i++) {
            try {
                Document newDoc = Jsoup.connect(newLinks.get(i)).get();
                Elements articleElements = newDoc.select("a");
                for (Element article : articleElements) {
                    if (article.text().contains("Electricity - production")) {
                        String electricity = article.parent().nextElementSibling().text();

                        //Figure out bigger number to shorten list of pattern matching, if trillion forget abt billions
                        if (electricity.contains("trillion")) {
                            number = "trillion";

                            //pattern match to find the double for comparison
                            Pattern pattern = Pattern.compile("(.*) trillion");
                            Matcher matcher = pattern.matcher(electricity);

                            //compare to current max value
                            if (matcher.find()) {
                                if (maxTrillion <= Double.parseDouble(matcher.group(1))) {
                                    maxTrillion = Double.parseDouble(matcher.group(1));
                                    country = countriesByRegion.get(i);
                                }
                            } else {
                                System.out.println("No trillions found");
                            }

                        } else if (electricity.contains("billion") && maxBillion == 0.0) {
                            Pattern pattern = Pattern.compile("(.*) billion");
                            Matcher matcher = pattern.matcher(electricity);

                            if (matcher.find()) {
                                if (maxBillion <= Double.parseDouble(matcher.group(1))) {
                                    maxBillion = Double.parseDouble(matcher.group(1));
                                    country = countriesByRegion.get(i);
                                }
                            } else {
                                System.out.println("No billions found");
                            }
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        if (maxTrillion > 0.0) {
            maxBillion = maxTrillion;
        }
        System.out.println("The country in " + region + " with the highest electricity production is: " +
                country + " with " + maxBillion + " " + number + " kWh");
    }


    /**
     * Takes in the region and finds the coastline area and land area for each country,
     * then finds the coastline to land ratio for each and compares
     * @param countriesByRegion arrayList returned by sortCountriesByRegion
     * @param region given region
     */
    public void findLandRatio(ArrayList<String> countriesByRegion, String region) {
        double land = 0.0;
        double coast = 0.0;
        double max = 0.0;
        String country = "";
        for (int i = 0; i < countriesByRegion.size(); i++) {
            try {
                Document newDoc = Jsoup.connect(newLinks.get(i)).get();
                Elements articleElements = newDoc.select("a");

                for (Element article : articleElements) {
                    String direct = "" + article;
                    if (direct.contains(">Area</a>")) {

                        String area = article.parent().nextElementSibling().text();

                        Pattern pattern = Pattern.compile("land: (.*?) sq km");
                        Matcher matcher = pattern.matcher(area);

                        if (matcher.find()) {
                            String match = matcher.group(1);
                            if (match.contains("million")) {
                                match = match.substring(0, match.indexOf(" "));
                                land = Double.parseDouble(match);
                                land = land * 1000000;
                            }
                            land = Double.parseDouble(match.replaceAll(",", ""));
                        } else {
                            System.out.println("No land area found");
                            land = 0;
                        }
                    }
                    if (article.text().contains("Coastline")) {
                        String coastline = article.parent().nextElementSibling().text();

                        Pattern pattern = Pattern.compile("(.*?) km");
                        Matcher matcher = pattern.matcher(coastline);

                        if (matcher.find()) {
                            coast = Double.parseDouble(matcher.group(1).replaceAll(",", ""));
                        } else {
                            System.out.println("No land area found");
                            land = 0;
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            if ((coast / land) > max) {
                country = countriesByRegion.get(i);
                max = (coast / land);
            }
        }
        System.out.println("The country in " + region +
                " with the highest coast/land ratio is: " + country + " with a ratio of: " + max);
    }


    /**
     * Iterates through countries to find country with highest elevation
     * @param countriesByRegion arrayList returned by sortCountriesByRegion
     * @param region chosen region
     * @return country with highest elevation
     */
    public String findHighestElevation(ArrayList<String> countriesByRegion, String region) {
        double max = 0;
        double current = 0;
        String country = "";
        for (int i = 0; i < countriesByRegion.size(); i++) {
            try {
                Document newDoc = Jsoup.connect(newLinks.get(i)).get();
                Elements articleElements = newDoc.select("a");

                for (Element article : articleElements) {
                    String direct = "" + article;

                    if (direct.contains("Elevation</a>")) {
                        String elevation = article.parent().nextElementSibling().text();

                        Pattern pattern = Pattern.compile("mean elevation: (.*) m");
                        Matcher matcher = pattern.matcher(elevation);

                        if (matcher.find()) {
                            current = Double.parseDouble(matcher.group(1).replaceAll("[^0-9\\.]", ""));
                        } else {
                            continue;
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (current > max) {
                max = current;
                country = countriesByRegion.get(i);
            }
        }
        System.out.println("The country with the highest mean elevation in " + region + " is: " + country);
        return country;
    }


    /**
     * Finds the population of a given country
     * @param country this is the country that will be returned by getHighestElevation
     */
    public void findPopulation(String country) {
        try {
            Document newDoc = Jsoup.connect
                    ("https://www.cia.gov/the-world-factbook/countries/" + country.toLowerCase()).get();
            Elements articleElements = newDoc.select("a");

            for (Element article : articleElements) {
                String direct = "" + article;
                if (direct.contains("Population</a>")) {
                    String population = article.parent().nextElementSibling().text();
                    population = population.substring(0, population.indexOf(" "));
                    System.out.println("The population of " + country + " is: " + population);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    /**
     * Gets the third largest country area of a continent by sorting the areas then finding the third to last
     * @param countriesByRegion arrayList returned by sortCountriesByRegion
     * @param region chosen region
     * @return the String of the country with third largest area
     */
    public String getThirdLargestArea(ArrayList<String> countriesByRegion, String region) {
        HashMap<Double, String> countriesByArea = new HashMap<>();
        double[] size = new double[countriesByRegion.size()];

        for (int i = 0; i < countriesByRegion.size(); i++) {
            try {
                Document newDoc = Jsoup.connect(newLinks.get(i)).get();
                Elements articleElements = newDoc.select("a");

                for (Element article : articleElements) {
                    String direct = "" + article;
                    if (direct.contains(">Area</a>")) {
                        String area = article.parent().nextElementSibling().text();

                        Pattern pattern = Pattern.compile("total: (.*?) sq km land:");
                        Matcher matcher = pattern.matcher(area);

                        if (matcher.find()) {
                            size[i] = Double.parseDouble(matcher.group(1).replaceAll("[^0-9\\.]", ""));
                            countriesByArea.put(size[i], countriesByRegion.get(i));
                        } else {
                            System.out.println("No land area found");
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        Arrays.sort(size);
        double third = size[size.length - 3];
        String country = countriesByArea.get(third);

        System.out.println("The country in " + region + " with the third largest area is: " + country);
        return country;
    }


    /**
     * prints the list of import partners of a given country
     * @param country the country returned by the thirdLargestArea
     */
    public void getImportPartners(String country) {
        ArrayList<String> importPartners = new ArrayList<>();

        try {
            Document newDoc = Jsoup.connect("https://www.cia.gov/the-world-factbook/field/imports-partners/").get();
            Elements articleElements = newDoc.select("a");

            for (Element article : articleElements) {
                String direct = "" + article;
                if (direct.contains(country + "</a>")) {
                    String imp = article.parent().nextElementSibling().text();

                    for (int i = 0; i < countryList.size(); i++) {
                        if (imp.contains(countryList.get(i))) {
                            importPartners.add(countryList.get(i));
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("The import partners of " + country + " are: " + importPartners);
    }


    /**
     * Simple function that just finds countries based on first letter by iterating through country list
     * @param c the first letter of country name
     * @return an ArrayLIst of the countries beginning with c
     */
    public ArrayList<String> getCountriesByLetter(char c) {
        ArrayList<String> newC = new ArrayList<>();
        this.newLinks = new ArrayList<>();
        for (int i = 0; i < countryList.size(); i++) {
            if (countryList.get(i).charAt(0) == c) {
                newC.add(countryList.get(i));
                newLinks.add(countryLinks.get(i));
            }
        }
        return newC;
    }


    /**
     * @param countries arrayList of countries (either by region or by first letter)
     * @param c takes in the first letter of the countries just to be used for a nicer print statement
     * @return the largest area of the countries
     */
    public double sortCountriesByArea(ArrayList<String> countries, char c) {
        HashMap<Double, String> countriesByArea = new HashMap<>();
        double[] size = new double[countries.size()];

        for (int i = 0; i < countries.size(); i++) {
            try {
                Document newDoc = Jsoup.connect(newLinks.get(i)).get();
                Elements articleElements = newDoc.select("a");

                for (Element article : articleElements) {
                    String direct = "" + article;
                    if (direct.contains(">Area</a>")) {

                        String area = article.parent().nextElementSibling().text();

                        Pattern pattern = Pattern.compile("total: (.*?) sq km");
                        Matcher matcher = pattern.matcher(area);

                        if (matcher.find()) {
                            size[i] = Double.parseDouble(matcher.group(1).replaceAll("[^0-9]", ""));
                            countriesByArea.put(size[i], countries.get(i));
                        } else {
                            System.out.println("No land area found: " + countries.get(i));
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        Arrays.sort(size);
        if (size.length == 0) {
            System.out.println("No countries currently begin with the letter " + c);
            return 0.0;
        }
        String[] sorted = new String[size.length];
        if (c != '1') {
            System.out.println("The countries starting with letter " + c + ", sorted by ascending area:");
            for (int i = 0; i < size.length; i++) {
                sorted[i] = countriesByArea.get(size[i]);
                System.out.println(sorted[i] + ": " + size[i] + " sq km");
            }
        }
        return size[size.length - 1];
    }


    /**
     * Finds the difference between the Area of the Arctic Ocean and the area of the largest country in Europe.
     * Uses other functions to find the largest area of a given region, then finds the area of a given ocean and
     * subtracts
     * @param ocean the ocean to be compared
     * @param region the region where the country with largest area will be compared
     */
    public void getDifference(String ocean, String region) {
        double countryArea = sortCountriesByArea(sortCountriesByRegion(region), '1');
        double oceanArea = 0.0;
        try {
            String newOcean = ocean.replaceAll(" ", "-").toLowerCase();
            Document newDoc = Jsoup.connect("https://www.cia.gov/the-world-factbook/oceans/" + newOcean).get();
            Elements articleElements = newDoc.select("a");

            for (Element article : articleElements) {
                String direct = "" + article;
                if (direct.contains(">Area</a>")) {

                    String area = article.parent().nextElementSibling().text();

                    Pattern pattern = Pattern.compile("total: (.*?) million sq km note:");
                    Matcher matcher = pattern.matcher(area);

                    if (matcher.find()) {
                        oceanArea = Double.parseDouble(matcher.group(1));
                        oceanArea = oceanArea * 1000000;
                    } else {
                        System.out.println("No land area found");
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        double diff = oceanArea - countryArea;
        System.out.println("Difference between the area of the " + ocean + " and the area of " + region + ": " + diff);
    }
}






