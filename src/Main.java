import engine.TransactionEngine;
import engine.TransactionEngine.TransactionResult;
import model.Account;
import model.Transaction;
import model.TransactionStatus;
import utils.RandomDataGenerator;
import utils.LoggingService;
import graph.Graph;
import trees.AnalyticsEngine;

import java.util.List;
import java.util.Scanner;

/**
 * Global Financial Transaction Routing & Risk Detection System
 *
 * Main application entry point with CLI-based menu system.
 *
 * Features:
 * - Add accounts with initial balances
 * - Configure transaction routes
 * - Process transactions with risk analysis
 * - View analytics and fraud detection
 *
 * @author Financial System
 * @version 1.0
 */
public class Main {
    private static TransactionEngine engine;
    private static final Scanner scanner = new Scanner(System.in);
    private static boolean running = true;

    /**
     * Main application entry point.
     */
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════════════════════════════╗");
        System.out.println("║   Global Financial Transaction Routing & Risk Detection System    ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════╝");
        System.out.println();

        initializeSystem();

        while (running) {
            displayMenu();
            int choice = getIntInput("Enter your choice (1-12): ", 1, 12);

            switch (choice) {
                case 1:
                    addAccountMenu();
                    break;
                case 2:
                    addRouteMenu();
                    break;
                case 3:
                    processTransactionMenu();
                    break;
                case 4:
                    computeShortestPathMenu();
                    break;
                case 5:
                    displayAnalyticsMenu();
                    break;
                case 6:
                    detectSuspiciousBehaviorMenu();
                    break;
                case 7:
                    displayFlaggedAccountsMenu();
                    break;
                case 8:
                    generateRandomTransactionsMenu();
                    break;
                case 9:
                    displayAllAccountsMenu();
                    break;
                case 10:
                    displayStatisticsMenu();
                    break;
                case 11:
                    clearAllDataMenu();
                    break;
                case 12:
                    running = false;
                    System.out.println("\nThank you for using the Financial Transaction System. Goodbye!");
                    break;
            }
            System.out.println();
        }

        scanner.close();
    }

    /**
     * Initializes the transaction engine with sample data.
     */
    private static void initializeSystem() {
        System.out.println("Initializing Financial Transaction System...");
        engine = new TransactionEngine(100, 500, 100);

        // Add some sample accounts
        engine.addAccount("Alice Johnson", 50000.0);
        engine.addAccount("Bob Smith", 30000.0);
        engine.addAccount("Carol Williams", 75000.0);
        engine.addAccount("David Brown", 25000.0);
        engine.addAccount("Eve Davis", 100000.0);

        // Add some routes
        engine.addRoute("ACC-1", "ACC-2", 1.5);
        engine.addRoute("ACC-2", "ACC-3", 2.0);
        engine.addRoute("ACC-3", "ACC-4", 1.0);
        engine.addRoute("ACC-4", "ACC-5", 2.5);
        engine.addRoute("ACC-1", "ACC-3", 3.0);
        engine.addRoute("ACC-2", "ACC-4", 1.5);
        engine.addRoute("ACC-3", "ACC-5", 1.0);

        System.out.println("✓ System initialized with 5 sample accounts and 7 routes.");
        System.out.println();
    }

    /**
     * Displays the main menu.
     */
    private static void displayMenu() {
        System.out.println("╔════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                          MAIN MENU                                 ║");
        System.out.println("╠════════════════════════════════════════════════════════════════════╣");
        System.out.println("║  1. Add Account                                                    ║");
        System.out.println("║  2. Add Transaction Route                                          ║");
        System.out.println("║  3. Process Transaction                                            ║");
        System.out.println("║  4. Compute Shortest Path                                          ║");
        System.out.println("║  5. Display Analytics                                              ║");
        System.out.println("║  6. Detect Suspicious Behavior                                     ║");
        System.out.println("║  7. Display Flagged Accounts                                       ║");
        System.out.println("║  8. Generate Random Transactions                                   ║");
        System.out.println("║  9. Display All Accounts                                           ║");
        System.out.println("║ 10. Display Statistics                                             ║");
        System.out.println("║ 11. Clear All Data                                                 ║");
        System.out.println("║ 12. Exit                                                           ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════╝");
    }

    /**
     * Menu for adding a new account.
     */
    private static void addAccountMenu() {
        System.out.println("\n--- ADD NEW ACCOUNT ---");
        System.out.print("Enter account holder name: ");
        String name = scanner.nextLine();

        double initialBalance = getDoubleInput("Enter initial balance: ", 0, Double.MAX_VALUE);
        String accountId = engine.addAccount(name, initialBalance);

        System.out.println("\n✓ Account created successfully!");
        System.out.println("  Account ID: " + accountId);
        System.out.println("  Name: " + name);
        System.out.println("  Balance: ₹" + String.format("%.2f", initialBalance));
    }

    /**
     * Menu for adding a transaction route.
     */
    private static void addRouteMenu() {
        System.out.println("\n--- ADD TRANSACTION ROUTE ---");
        System.out.print("Enter source account ID: ");
        String from = scanner.nextLine().trim();

        System.out.print("Enter destination account ID: ");
        String to = scanner.nextLine().trim();

        double cost = getDoubleInput("Enter route cost (time/distance): ", 0.1, 100.0);

        engine.addRoute(from, to, cost);
        System.out.println("\n✓ Route added: " + from + " -> " + to + " (cost: " + cost + ")");
    }

    /**
     * Menu for processing a transaction.
     */
    private static void processTransactionMenu() {
        System.out.println("\n--- PROCESS TRANSACTION ---");

        System.out.print("Enter sender account ID: ");
        String from = scanner.nextLine().trim();

        System.out.print("Enter receiver account ID: ");
        String to = scanner.nextLine().trim();

        double amount = getDoubleInput("Enter amount (₹): ", 0.01, Double.MAX_VALUE);

        System.out.print("Enter description (optional, press Enter to skip): ");
        String description = scanner.nextLine().trim();
        if (description.isEmpty()) {
            description = null;
        }

        TransactionResult result = engine.performTransaction(from, to, amount, description);

        System.out.println("\n╔════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                        TRANSACTION RESULT                         ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════╝");
        System.out.println("Transaction ID: " + result.getTransactionId());
        System.out.println("From: " + result.getFromAccountId() + " → To: " + result.getToAccountId());
        System.out.println("Amount: ₹" + String.format("%.2f", result.getAmount()));
        System.out.println("Risk Score: " + String.format("%.1f", result.getRiskScore()));

        // Display risk level
        double risk = result.getRiskScore();
        String riskLevel = risk < 30 ? "LOW" : risk < 60 ? "MEDIUM" : risk < 80 ? "HIGH" : "CRITICAL";
        String riskColor = risk < 30 ? "✓" : risk < 60 ? "⚠" : risk < 80 ? "⚡" : "🔥";
        System.out.println("Risk Level: " + riskColor + " " + riskLevel);

        System.out.println("Route: " + (result.getRoute().isEmpty() ? "No path found" : String.join(" → ", result.getRoute())));
        System.out.println("Route Cost: " + String.format("%.2f", result.getRouteCost()));
        System.out.println("Processing Time: " + result.getProcessingTime() + "ms");

        System.out.println("\nDecision: " + result.getDecision());
        if (!result.isSuccess()) {
            System.out.println("Reason: " + result.getErrorMessage());
        }
    }

    /**
     * Menu for computing shortest path.
     */
    private static void computeShortestPathMenu() {
        System.out.println("\n--- COMPUTE SHORTEST PATH ---");

        System.out.print("Enter source account ID: ");
        String from = scanner.nextLine().trim();

        System.out.print("Enter destination account ID: ");
        String to = scanner.nextLine().trim();

        graph.PathResult result = engine.computeShortestPath(from, to);

        if (result.isFound()) {
            System.out.println("\n✓ Path found!");
            System.out.println("Path: " + result.formatPath());
            System.out.println("Total Cost: " + String.format("%.2f", result.getTotalCost()));
            System.out.println("\nDistances from " + from + ":");
            for (java.util.Map.Entry<String, Double> entry : result.getAllDistances().entrySet()) {
                if (entry.getValue() < Double.POSITIVE_INFINITY) {
                    System.out.println("  " + entry.getKey() + ": " + String.format("%.2f", entry.getValue()));
                }
            }
        } else {
            System.out.println("\n✗ No path found between " + from + " and " + to);
        }
    }

    /**
     * Menu for displaying analytics.
     */
    private static void displayAnalyticsMenu() {
        System.out.println("\n--- TRANSACTION ANALYTICS ---");

        int count = getIntInput("Enter number of recent transactions to analyze: ", 1, 1000);

        TransactionEngine.AnalyticsData analytics = engine.getAnalytics(count);

        System.out.println("\n╔════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                        ANALYTICS SUMMARY                          ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════╝");
        System.out.println("Transactions Analyzed: " + analytics.getTransactionCount());
        System.out.println("Total Volume: ₹" + String.format("%.2f", analytics.getTotalVolume()));
        System.out.println("Maximum Transaction: ₹" + String.format("%.2f", analytics.getMaxTransaction()));
        System.out.println("Average Amount: ₹" + String.format("%.2f", analytics.getAverageAmount()));

        // Show recent transactions
        System.out.println("\nRecent Transaction Amounts:");
        List<Integer> recent = engine.getRecentTransactionHistory(10);
        for (int i = 0; i < Math.min(10, recent.size()); i++) {
            System.out.println("  " + (i + 1) + ". ₹" + recent.get(i));
        }
    }

    /**
     * Menu for detecting suspicious behavior.
     */
    private static void detectSuspiciousBehaviorMenu() {
        System.out.println("\n--- SUSPICIOUS BEHAVIOR DETECTION ---");

        List<String> suspicious = engine.detectSuspiciousBehavior();

        System.out.println("\n╔════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                      SUSPICIOUS ACTIVITIES                        ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════╝");

        if (suspicious.isEmpty()) {
            System.out.println("No suspicious activities detected.");
        } else {
            System.out.println("Found " + suspicious.size() + " suspicious activity(-ies):");
            for (int i = 0; i < suspicious.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + suspicious.get(i));
            }
        }
    }

    /**
     * Menu for displaying flagged accounts.
     */
    private static void displayFlaggedAccountsMenu() {
        System.out.println("\n--- FLAGGED ACCOUNTS ---");

        List<String> flagged = engine.getFlaggedAccounts();

        System.out.println("\n╔════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                        FLAGGED ACCOUNTS                           ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════╝");

        if (flagged.isEmpty()) {
            System.out.println("No accounts flagged.");
        } else {
            System.out.println("Found " + flagged.size() + " flagged account(s):");
            for (int i = 0; i < flagged.size(); i++) {
                String accountId = flagged.get(i);
                Account account = engine.getAccountStore().get(accountId);
                if (account != null) {
                    System.out.println("  " + (i + 1) + ". " + accountId + " (" + account.getAccountName() + ")");
                    System.out.println("     Balance: ₹" + String.format("%.2f", account.getBalance()) +
                            " | Transactions: " + account.getTransactionCount());
                }
            }
        }
    }

    /**
     * Menu for generating random transactions.
     */
    private static void generateRandomTransactionsMenu() {
        System.out.println("\n--- GENERATE RANDOM TRANSACTIONS ---");

        int count = getIntInput("Enter number of transactions to generate: ", 1, 100);

        java.util.List<String> accountIds = new java.util.ArrayList<>(engine.getAccountStore().keySet());
        if (accountIds.size() < 2) {
            System.out.println("Error: Need at least 2 accounts to generate transactions.");
            return;
        }

        int successful = 0;
        int flagged = 0;
        int blocked = 0;

        for (int i = 0; i < count; i++) {
            String from = accountIds.get((int) (Math.random() * accountIds.size()));
            String to = accountIds.get((int) (Math.random() * accountIds.size()));

            // Ensure from != to
            while (from.equals(to)) {
                to = accountIds.get((int) (Math.random() * accountIds.size()));
            }

            double amount = RandomDataGenerator.generateAmount(100, 50000);

            TransactionResult result = engine.performTransaction(from, to, amount, null);

            if (result.getDecision().equals("ALLOWED")) {
                successful++;
            } else if (result.getDecision().equals("FLAGGED")) {
                flagged++;
            } else {
                blocked++;
            }
        }

        System.out.println("\n✓ Generated " + count + " random transactions:");
        System.out.println("  Successful: " + successful);
        System.out.println("  Flagged: " + flagged);
        System.out.println("  Blocked: " + blocked);
    }

    /**
     * Menu for displaying all accounts.
     */
    private static void displayAllAccountsMenu() {
        System.out.println("\n--- ALL ACCOUNTS ---");

        System.out.println("\n╔════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                        ACCOUNT LIST                               ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════╝");

        int count = 0;
        for (String accountId : engine.getAccountStore().keySet()) {
            Account account = engine.getAccountStore().get(accountId);
            System.out.println("  " + (++count) + ". " + account.toString());
        }

        if (count == 0) {
            System.out.println("No accounts found.");
        } else {
            System.out.println("\nTotal: " + count + " accounts");
        }
    }

    /**
     * Menu for displaying system statistics.
     */
    private static void displayStatisticsMenu() {
        System.out.println("\n--- SYSTEM STATISTICS ---");

        System.out.println("\n╔════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                       SYSTEM STATISTICS                           ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════╝");

        System.out.println("Accounts: " + engine.getAccountCount());
        System.out.println("Routes: " + engine.getRouteCount());

        System.out.println("\nGraph Statistics:");
        Graph graph = engine.getGraph();
        System.out.println("  Nodes: " + graph.getNodeCount());
        System.out.println("  Edges: " + graph.getEdgeCount());

        System.out.println("\nAnalytics:");
        AnalyticsEngine analytics = engine.getAnalyticsEngine();
        System.out.println("  Transactions Tracked: " + analytics.getSize());
        System.out.println("  Total Volume: ₹" + String.format("%.2f", analytics.getTotalVolume(analytics.getSize())));
        System.out.println("  Max Transaction: ₹" + analytics.getMaxTransaction(analytics.getSize()));

        System.out.println("\nFraud Detection:");
        System.out.println("  Fraud Networks: " + engine.getFraudDetector().getComponentCount());
    }

    /**
     * Menu for clearing all data.
     */
    private static void clearAllDataMenu() {
        System.out.println("\n--- CLEAR ALL DATA ---");
        System.out.println("WARNING: This will delete all accounts, routes, and transaction data!");

        String confirm = getStringInput("Are you sure? Type 'YES' to confirm: ");

        if (confirm.equalsIgnoreCase("YES")) {
            engine.clear();
            System.out.println("✓ All data cleared successfully.");
        } else {
            System.out.println("✗ Clear operation cancelled.");
        }
    }

    /**
     * Helper method to get integer input with validation.
     */
    private static int getIntInput(String prompt, int min, int max) {
        int value;
        while (true) {
            System.out.print(prompt);
            try {
                value = Integer.parseInt(scanner.nextLine().trim());
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Error: Please enter a value between " + min + " and " + max);
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid input. Please enter a number.");
            }
        }
    }

    /**
     * Helper method to get double input with validation.
     */
    private static double getDoubleInput(String prompt, double min, double max) {
        double value;
        while (true) {
            System.out.print(prompt);
            try {
                value = Double.parseDouble(scanner.nextLine().trim());
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Error: Please enter a value between " + min + " and " + max);
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid input. Please enter a number.");
            }
        }
    }

    /**
     * Helper method to get string input.
     */
    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
