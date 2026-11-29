package ui;

import java.io.Console;
import java.util.Scanner;

/**
 * One shared place to read keyboard input, so every screen behaves the same.
 */
public final class ConsoleInput {

    private static final Scanner SCANNER = new Scanner(System.in);

    private ConsoleInput() {
    }

    public static String readLine(String prompt) {
        System.out.print(prompt);
        return SCANNER.hasNextLine() ? SCANNER.nextLine().trim() : "";
    }

    /** Hides what is typed when running in a real terminal. */
    public static char[] readPassword(String prompt) {
        Console console = System.console();
        if (console != null) {
            char[] pw = console.readPassword(prompt);
            return pw == null ? new char[0] : pw;
        }
        return readLine(prompt).toCharArray(); // IDE consoles: typing will be visible
    }

    public static int readInt(String prompt) {
        while (true) {
            String s = readLine(prompt);
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                if (!SCANNER.hasNextLine() && s.isEmpty())
                    return -1;
                System.out.println("Please enter a number.");
            }
        }
    }

    public static String readSearchInput(String prompt) {

        return readLine(prompt);
    }
}
