package textanalyzer;

import java.io.IOException;
import java.util.Locale;
import java.util.Scanner;
import textanalyzer.io.ResourceReader;
import textanalyzer.model.TextDocument;
import textanalyzer.model.WordLists;
import textanalyzer.nlp.DocumentParser;
import textanalyzer.report.ReportBuilder;
import textanalyzer.ui.Menu;

/**
 * Entry point. Run it from the project root so that the data/ folder is found.
 *
 * <pre>
 *   java -cp out textanalyzer.Main                       interactive menu, asks for the file
 *   java -cp out textanalyzer.Main article_input.txt     interactive menu for this file
 *   java -cp out textanalyzer.Main --report in.txt out.txt   writes the full report and exits
 * </pre>
 */
public final class Main {

    private static final String DATA_FOLDER = "data";

    private Main() {
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        WordLists lists;
        try {
            lists = ResourceReader.loadWordLists(DATA_FOLDER);
        } catch (IOException e) {
            System.out.println("Cannot read the \"" + DATA_FOLDER + "\" folder: " + e.getMessage());
            System.out.println("Run the program from the project root.");
            return;
        }
        if (args.length == 3 && args[0].equals("--report")) {
            writeReport(args[1], args[2], lists);
            return;
        }
        new Menu(new Scanner(System.in), lists).run(args.length > 0 ? args[0] : null);
    }

    private static void writeReport(String input, String output, WordLists lists) {
        try {
            TextDocument doc = new DocumentParser(lists).parse(input, ResourceReader.readText(input));
            ResourceReader.writeText(output, ReportBuilder.build(doc, lists));
            System.out.println("Report saved to " + output);
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
