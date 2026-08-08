package com.smartbank;

import com.smartbank.cli.SmartBankCLI;
import com.smartbank.service.BankManager;
import com.smartbank.test.SmartBankTestSuite;
import com.smartbank.web.SmartBankWebServer;

import java.io.IOException;
import java.util.Scanner;

/**
 * Universal Entry Point for the SmartBank Java Application.
 * Supports:
 *  1. Interactive CLI Mode (Console Banking)
 *  2. Modern Web Server Mode (HTTP Server + Glassmorphic Web Dashboard)
 *  3. Automated OOP Test Suite
 */
public class Main {
    public static void main(String[] args) {
        BankManager bankManager = new BankManager("SmartBank National");

        if (args.length > 0) {
            String command = args[0].toLowerCase();
            switch (command) {
                case "--web":
                case "-w":
                case "web":
                case "server":
                    startWebServer(bankManager);
                    return;

                case "--test":
                case "-t":
                case "test":
                    new SmartBankTestSuite().runAllTests();
                    return;

                case "--cli":
                case "-c":
                case "cli":
                    new SmartBankCLI(bankManager).start();
                    return;

                case "--help":
                case "-h":
                    printHelp();
                    return;
            }
        }

        // Interactive mode selector when run without explicit arguments
        System.out.println("===============================================================");
        System.out.println("                  SMARTBANK APPLICATION (JAVA OOP)             ");
        System.out.println("===============================================================");
        System.out.println("Select your desired execution mode:");
        System.out.println("  1. 🌐 Web Server & Modern Dashboard (http://localhost:8080)");
        System.out.println("  2. 💻 Interactive Terminal CLI");
        System.out.println("  3. 🧪 Run Automated OOP Test Suite");
        System.out.println("  4. ❓ Help & Command Line Usage");
        System.out.println("  0. 🚪 Exit");
        System.out.println("---------------------------------------------------------------");
        System.out.print("👉 Choose an option (1-4): ");

        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                startWebServer(bankManager);
                break;
            case "2":
                new SmartBankCLI(bankManager).start();
                break;
            case "3":
                new SmartBankTestSuite().runAllTests();
                break;
            case "4":
                printHelp();
                break;
            default:
                System.out.println("Starting Web Server by default...");
                startWebServer(bankManager);
                break;
        }
    }

    private static void startWebServer(BankManager bankManager) {
        try {
            SmartBankWebServer server = new SmartBankWebServer(bankManager);
            server.start();
            System.out.println("\n💡 Press [ENTER] in this console anytime to stop the server...");
            new Scanner(System.in).nextLine();
            server.stop();
        } catch (IOException e) {
            System.err.println("❌ Failed to start SmartBank Web Server: " + e.getMessage());
        }
    }

    private static void printHelp() {
        System.out.println("\nSmartBank Command Line Usage:");
        System.out.println("  java -cp bin com.smartbank.Main --web    # Launch Web Server on port 8080");
        System.out.println("  java -cp bin com.smartbank.Main --cli    # Launch Interactive Terminal CLI");
        System.out.println("  java -cp bin com.smartbank.Main --test   # Run Automated OOP Unit Tests");
        System.out.println("  java -cp bin com.smartbank.Main --help   # Show this help dialog\n");
    }
}
