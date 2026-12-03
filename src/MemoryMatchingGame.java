import java.io.*;
import java.util.*;

/*
 * Memory Matching Game
 * COSC 112 Project
 *
 * Concepts Used:
 * - Arrays
 * - Loops
 * - Conditionals
 * - Methods
 * - File Input
 * - File Output
 * - Randomization
 */

public class MemoryMatchingGame {
     public static void main(String[] args) {
        Scanner keyboard = new Scanner(System.in);

        boolean playAgain = true;

        System.out.println("================================");
        System.out.println("      MEMORY MATCHING GAME");
        System.out.println("================================");

        while (playAgain) {
            String[] cards = readCardsFromFile("cards.txt");

            if (cards == null) {
                System.out.println("Error reading cards.txt");
                keyboard.close();
                return;
            }

            shuffleCards(cards);

            boolean[] matched = new boolean[cards.length];
            boolean[] revealed = new boolean[cards.length];

            int moves = 0;
            int matchesFound = 0;
            int totalPairs = cards.length / 2;

            while (matchesFound < totalPairs) {
                displayBoard(cards, revealed, matched);

                int firstChoice = getValidChoice(
                        keyboard,
                        revealed,
                        matched,
                        "Select first card (1-" + cards.length + "): ");

                revealed[firstChoice] = true;

                displayBoard(cards, revealed, matched);

                int secondChoice = getValidChoice(
                        keyboard,
                        revealed,
                        matched,
                        "Select second card (1-" + cards.length + "): ");

                revealed[secondChoice] = true;

                displayBoard(cards, revealed, matched);

                moves++;

                if (checkMatch(cards, firstChoice, secondChoice)) {
                    System.out.println("\n*** MATCH FOUND! ***");

                    matched[firstChoice] = true;
                    matched[secondChoice] = true;

                    matchesFound++;
                } else {
                    System.out.println("\nNot a match.");

                    revealed[firstChoice] = false;
                    revealed[secondChoice] = false;
                }

                System.out.println("Moves: " + moves);
                System.out.println(
                        "Pairs Found: " +
                                matchesFound +
                                "/" +
                                totalPairs);

                System.out.println("\nPress ENTER to continue...");
                keyboard.nextLine();
            }

            System.out.println("\n================================");
            System.out.println("CONGRATULATIONS!");
            System.out.println("You matched all pairs.");
            System.out.println("Total Moves: " + moves);
            System.out.println("================================");

            saveResults(moves, matchesFound);

            System.out.print(
                    "\nWould you like to play again? (Y/N): ");

            String answer = keyboard.nextLine().trim();

            if (!answer.equalsIgnoreCase("Y")) {
                playAgain = false;
            }
        }

        System.out.println("\nThank you for playing!");

        keyboard.close();
    }

    /**
     * Reads card symbols from a text file.
     */
    public static String[] readCardsFromFile(String fileName) {
        ArrayList<String> symbols = new ArrayList<>();

        try {
            Scanner fileInput = new Scanner(new File(fileName));

            while (fileInput.hasNextLine()) {
                String symbol = fileInput.nextLine().trim();

                if (!symbol.isEmpty()) {
                    symbols.add(symbol);
                }
            }

            fileInput.close();

            String[] cards = new String[symbols.size()];

            for (int i = 0; i < symbols.size(); i++) {
                cards[i] = symbols.get(i);
            }

            return cards;
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Randomly shuffles the cards.
     */
    public static void shuffleCards(String[] cards) {
        Random rand = new Random();

        for (int i = 0; i < cards.length; i++) {
            int randomIndex = rand.nextInt(cards.length);

            String temp = cards[i];
            cards[i] = cards[randomIndex];
            cards[randomIndex] = temp;
        }
    }

    /**
     * Displays the game board.
     */
    public static void displayBoard(
            String[] cards,
            boolean[] revealed,
            boolean[] matched) {
        System.out.println("\nCurrent Board:");

        for (int i = 0; i < cards.length; i++) {
            System.out.printf("%2d:", i + 1);

            if (revealed[i] || matched[i]) {
                System.out.printf("%-3s ", cards[i]);
            } else {
                System.out.printf("%-3s ", "*");
            }

            if ((i + 1) % 4 == 0) {
                System.out.println();
            }
        }

        System.out.println();
    }

    /**
     * Checks whether two cards match.
     */
    public static boolean checkMatch(
            String[] cards,
            int firstChoice,
            int secondChoice) {
        return cards[firstChoice]
                .equals(cards[secondChoice]);
    }

    /**
     * Gets a valid card selection from the user.
     */
    public static int getValidChoice(
            Scanner keyboard,
            boolean[] revealed,
            boolean[] matched,
            String prompt) {
        int choice;

        while (true) {
            System.out.print(prompt);

            try {
                choice =
                        Integer.parseInt(
                                keyboard.nextLine()) - 1;

                if (choice < 0 ||
                        choice >= revealed.length) {
                    System.out.println(
                            "Invalid card number.");
                } else if (revealed[choice] ||
                        matched[choice]) {
                    System.out.println(
                            "Card has already been selected.");
                } else {
                    return choice;
                }
            } catch (NumberFormatException e) {
                System.out.println(
                        "Please enter a valid whole number.");
            }
        }
    }

    /**
     * Saves the game results to a file.
     */
    public static void saveResults(
            int moves,
            int matchesFound) {
        try {
            PrintWriter output =
                    new PrintWriter(
                            new FileWriter("results.txt"));

            output.println(
                    "Memory Matching Game Results");
            output.println(
                    "----------------------------");
            output.println(
                    "Matches Found: " + matchesFound);
            output.println(
                    "Moves Used: " + moves);

            output.close();

            System.out.println(
                    "\nResults saved to results.txt");
        } catch (IOException e) {
            System.out.println(
                    "\nError saving results.");
        }
    }
}