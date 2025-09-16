import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class CIATester {
    public static void main(String[] args) throws IOException {

        //begins by initializing all countries currently considered in the World Factbook
        CIAParser cparse = new CIAParser();
        cparse.getCountries();

        System.out.println("Welcome to the CIA World Fact Book! Which question would you like to answer?");
        System.out.println("Question 1: List all countries with flags containing both red and green colors");
        System.out.println("Question 2: What is the lowest point in the Atlantic Ocean?");
        System.out.println("Question 3: Find the largest country in Africa in terms of Electricity Production.");
        System.out.println("Question 4: Which country in Europe has the largest coastline to land area ratio?");
        System.out.println("Question 5: What is the population of the country in South America with the highest " +
                "mean elevation?");
        System.out.println("Question 6: Many islands rely on imports from larger countries. Which countries are the " +
                "Imports Partners for the third largest island (by total area) in the Caribbean?");
        System.out.println("Question 7: Provide a list of all countries starting with the letter “D”, " +
                "sorted by total area, smallest to largest.");
        System.out.println("Question 8: Find the difference between the Area of the Arctic Ocean and the area of " +
                "the largest country in Europe.");
        System.out.println();

        //enters data using BufferReader
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(System.in));

        //reads data using readLine
        String questionNumber = reader.readLine();

        if (questionNumber.equals("1") || questionNumber.equals("Question 1")) {
            System.out.println("What is the first flag color you would like to find the countries for?");
            String flagColors1 = reader.readLine();
            System.out.println("What is the second flag color you would like to find the countries for?");
            String flagColors2 = reader.readLine();

            cparse.getCountries();
            cparse.getFlagColors(flagColors1, flagColors2);
        }

        if (questionNumber.equals("2") || questionNumber.equals("Question 2")) {
            System.out.println("What ocean would you like to get the lowest point for?");
            String lowestPoint = reader.readLine();

            System.out.println();
            System.out.println("Answer:");
            cparse.getOceans();
            cparse.getLowestPoint(lowestPoint);
        }

        if (questionNumber.equals("3") || questionNumber.equals("Question 3")) {
            System.out.println("For what region would you like to find the highest electricity production?");
            System.out.println("Insert a country or region:");
            String region = reader.readLine();
            System.out.println();
            System.out.println("Answer:");
            ArrayList<String> countriesByRegion = cparse.sortCountriesByRegion(region);
            cparse.getHighestElectricity(countriesByRegion, region);
        }

        if (questionNumber.equals("4") || questionNumber.equals("Question 4")) {
            System.out.println("For what region would you like to find the country with the largest " +
                    "coastline/land ratio?");
            System.out.println("Insert a country or region:");
            String region = reader.readLine();
            System.out.println();
            System.out.println("Answer:");
            ArrayList<String> countries = cparse.sortCountriesByRegion(region);
            cparse.findLandRatio(countries, region);
        }

        if (questionNumber.equals("5") || questionNumber.equals("Question 5")) {
            System.out.println("For what region would you like to find the population of the country with the highest " +
                    "elevation?");
            System.out.println("Insert a country or region: ");
            String region = reader.readLine();
            System.out.println();
            System.out.println("Answer:");
            ArrayList<String> countries = cparse.sortCountriesByRegion(region);
            String country = cparse.findHighestElevation(countries, region);
            cparse.findPopulation(country);
        }

        if (questionNumber.equals("6") || questionNumber.equals("Question 6")) {
            System.out.println("For which region would you like to find the Import Partners of the country " +
                    "with the third largest area?");
            System.out.println("Insert a country or region: ");
            String region = reader.readLine();
            System.out.println();
            System.out.println("Answer:");
            ArrayList<String> countries = cparse.sortCountriesByRegion(region);
            String country = cparse.getThirdLargestArea(countries, region);
            cparse.getImportPartners(country);
        }

        if (questionNumber.equals("7") || questionNumber.equals("Question 7")) {
            System.out.println("Insert letter (capital only): ");
            char letter = reader.readLine().charAt(0);
            System.out.println();
            System.out.println("Answer:");
            cparse.sortCountriesByArea(cparse.getCountriesByLetter(letter), letter);
            cparse.getCountriesByLetter(letter);
        }

        if (questionNumber.equals("8") || questionNumber.equals("Question 8")) {
            System.out.println("Which ocean would you like to compare the area to?");
            String ocean = reader.readLine();

            System.out.println("Which region would you like to find the country with the largest area?");
            String region = reader.readLine();
            System.out.println();
            System.out.println("Answer:");
            cparse.getDifference(ocean, region);

        }

        System.out.println();
        System.out.println("Please re-run program to ask another question");
    }
}