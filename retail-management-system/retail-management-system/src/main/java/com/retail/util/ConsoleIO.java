package com.retail.util;

import java.math.BigDecimal;
import java.util.Scanner;

/** Tiny helper around {@link Scanner} for menu-driven console I/O. */
public final class ConsoleIO {

    private static final Scanner SC = new Scanner(System.in);

    private ConsoleIO() { }

    public static String readLine(String prompt) {
        System.out.print(prompt);
        return SC.nextLine().trim();
    }

    public static int readInt(String prompt) {
        while (true) {
            String s = readLine(prompt);
            try { return Integer.parseInt(s); }
            catch (NumberFormatException e) { System.out.println("  ! Please enter a valid integer."); }
        }
    }

    public static int readIntOrDefault(String prompt, int def) {
        String s = readLine(prompt);
        if (s.isEmpty()) return def;
        try { return Integer.parseInt(s); }
        catch (NumberFormatException e) { return def; }
    }

    public static BigDecimal readDecimal(String prompt) {
        while (true) {
            String s = readLine(prompt);
            try { return new BigDecimal(s); }
            catch (NumberFormatException e) { System.out.println("  ! Please enter a valid number."); }
        }
    }

    public static void pause() {
        System.out.print("\n[Enter] to continue...");
        SC.nextLine();
    }

    public static void hr() {
        System.out.println("------------------------------------------------------------");
    }

    public static void title(String t) {
        hr();
        System.out.println("  " + t);
        hr();
    }
}
