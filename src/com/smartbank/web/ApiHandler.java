package com.smartbank.web;

import com.smartbank.exception.SmartBankException;
import com.smartbank.model.Account;
import com.smartbank.model.CurrentAccount;
import com.smartbank.model.Customer;
import com.smartbank.model.SavingsAccount;
import com.smartbank.model.Transaction;
import com.smartbank.service.BankManager;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST API Handler that processes JSON / Form HTTP requests for SmartBank.
 * Pure Java 17 implementation without any external heavy frameworks.
 */
public class ApiHandler implements HttpHandler {
    private final BankManager bankManager;

    public ApiHandler(BankManager bankManager) {
        this.bankManager = bankManager;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Set CORS headers for flexible frontend integration
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            if (path.equals("/api/accounts") && "GET".equalsIgnoreCase(method)) {
                handleGetAccounts(exchange);
            } else if (path.startsWith("/api/account") && "GET".equalsIgnoreCase(method)) {
                handleGetSingleAccount(exchange);
            } else if (path.equals("/api/deposit") && "POST".equalsIgnoreCase(method)) {
                handleDeposit(exchange);
            } else if (path.equals("/api/withdraw") && "POST".equalsIgnoreCase(method)) {
                handleWithdraw(exchange);
            } else if (path.equals("/api/transfer") && "POST".equalsIgnoreCase(method)) {
                handleTransfer(exchange);
            } else if (path.equals("/api/interest") && "POST".equalsIgnoreCase(method)) {
                handleApplyInterest(exchange);
            } else if (path.equals("/api/create-account") && "POST".equalsIgnoreCase(method)) {
                handleCreateAccount(exchange);
            } else {
                sendJsonResponse(exchange, 404, "{\"error\": \"Endpoint not found: " + path + "\"}");
            }
        } catch (SmartBankException e) {
            sendJsonResponse(exchange, 400, "{\"success\": false, \"error\": \"" + escapeJson(e.getMessage()) + "\"}");
        } catch (Exception e) {
            e.printStackTrace();
            sendJsonResponse(exchange, 500, "{\"success\": false, \"error\": \"Internal server error: " + escapeJson(e.getMessage()) + "\"}");
        }
    }

    private void handleGetAccounts(HttpExchange exchange) throws IOException {
        List<Account> accounts = bankManager.getAllAccounts();
        StringBuilder json = new StringBuilder();
        json.append("{\"success\": true, \"bankName\": \"").append(escapeJson(bankManager.getBankName())).append("\", \"accounts\": [");

        for (int i = 0; i < accounts.size(); i++) {
            if (i > 0) json.append(",");
            json.append(accountToJson(accounts.get(i)));
        }
        json.append("]}");
        sendJsonResponse(exchange, 200, json.toString());
    }

    private void handleGetSingleAccount(HttpExchange exchange) throws IOException, SmartBankException {
        String query = exchange.getRequestURI().getQuery();
        Map<String, String> queryParams = parseQueryParams(query);
        String id = queryParams.getOrDefault("id", "SB-1001");

        Account account = bankManager.getAccount(id);
        sendJsonResponse(exchange, 200, "{\"success\": true, \"account\": " + accountToJson(account) + "}");
    }

    private void handleDeposit(HttpExchange exchange) throws IOException, SmartBankException {
        Map<String, String> params = readRequestBody(exchange);
        String accountNo = params.get("accountNumber");
        if (accountNo == null || accountNo.isEmpty()) {
            accountNo = params.get("account");
        }
        double amount = Double.parseDouble(params.getOrDefault("amount", "0"));
        String desc = params.getOrDefault("description", "Web Portal Deposit");

        bankManager.deposit(accountNo, amount, desc);
        Account account = bankManager.getAccount(accountNo);

        sendJsonResponse(exchange, 200, String.format(
                "{\"success\": true, \"message\": \"Successfully deposited ₹%.2f\", \"balance\": %.2f, \"account\": %s}",
                amount, account.getBalance(), accountToJson(account)));
    }

    private void handleWithdraw(HttpExchange exchange) throws IOException, SmartBankException {
        Map<String, String> params = readRequestBody(exchange);
        String accountNo = params.get("accountNumber");
        if (accountNo == null || accountNo.isEmpty()) {
            accountNo = params.get("account");
        }
        double amount = Double.parseDouble(params.getOrDefault("amount", "0"));
        String desc = params.getOrDefault("description", "Web Portal Withdrawal");

        bankManager.withdraw(accountNo, amount, desc);
        Account account = bankManager.getAccount(accountNo);

        sendJsonResponse(exchange, 200, String.format(
                "{\"success\": true, \"message\": \"Successfully withdrawn ₹%.2f\", \"balance\": %.2f, \"account\": %s}",
                amount, account.getBalance(), accountToJson(account)));
    }

    private void handleTransfer(HttpExchange exchange) throws IOException, SmartBankException {
        Map<String, String> params = readRequestBody(exchange);
        String fromAccount = params.get("fromAccount");
        String toAccount = params.get("toAccount");
        double amount = Double.parseDouble(params.getOrDefault("amount", "0"));
        String desc = params.getOrDefault("description", "Web Fund Transfer");

        bankManager.transfer(fromAccount, toAccount, amount, desc);
        Account source = bankManager.getAccount(fromAccount);

        sendJsonResponse(exchange, 200, String.format(
                "{\"success\": true, \"message\": \"Transferred ₹%.2f to %s\", \"balance\": %.2f, \"account\": %s}",
                amount, toAccount, source.getBalance(), accountToJson(source)));
    }

    private void handleApplyInterest(HttpExchange exchange) throws IOException {
        bankManager.applyInterestToAllAccounts();
        sendJsonResponse(exchange, 200, "{\"success\": true, \"message\": \"Annual interest calculated and applied successfully!\"}");
    }

    private void handleCreateAccount(HttpExchange exchange) throws IOException, SmartBankException {
        Map<String, String> params = readRequestBody(exchange);
        String fullName = params.getOrDefault("fullName", "New Customer");
        String email = params.getOrDefault("email", "customer@smartbank.io");
        String phone = params.getOrDefault("phone", "+91 99999 00000");
        String type = params.getOrDefault("type", "SAVINGS");
        double initialDeposit = Double.parseDouble(params.getOrDefault("initialDeposit", "1000"));

        Customer customer = new Customer("CUST-" + (System.currentTimeMillis() % 10000), fullName, email, phone, "Registered via Web");
        Account newAccount;
        if ("CURRENT".equalsIgnoreCase(type)) {
            newAccount = bankManager.createCurrentAccount(customer, initialDeposit, 15000.0);
        } else {
            newAccount = bankManager.createSavingsAccount(customer, initialDeposit, 4.5, 1000.0);
        }

        sendJsonResponse(exchange, 201, "{\"success\": true, \"message\": \"Account created successfully!\", \"account\": " + accountToJson(newAccount) + "}");
    }

    private String accountToJson(Account account) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"accountNumber\": \"").append(account.getAccountNumber()).append("\",");
        sb.append("\"accountType\": \"").append(account.getAccountType()).append("\",");
        sb.append("\"balance\": ").append(account.getBalance()).append(",");
        sb.append("\"active\": ").append(account.isActive()).append(",");
        sb.append("\"holderName\": \"").append(escapeJson(account.getCustomer().getFullName())).append("\",");
        sb.append("\"email\": \"").append(escapeJson(account.getCustomer().getEmail())).append("\",");

        if (account instanceof SavingsAccount sa) {
            sb.append("\"interestRate\": ").append(sa.getAnnualInterestRate()).append(",");
            sb.append("\"minimumBalance\": ").append(sa.getMinimumBalance()).append(",");
        } else if (account instanceof CurrentAccount ca) {
            sb.append("\"overdraftLimit\": ").append(ca.getOverdraftLimit()).append(",");
            sb.append("\"availableOverdraft\": ").append(ca.getAvailableOverdraft()).append(",");
        }

        sb.append("\"transactions\": [");
        List<Transaction> txns = account.getTransactions();
        for (int i = 0; i < txns.size(); i++) {
            if (i > 0) sb.append(",");
            Transaction t = txns.get(i);
            sb.append("{");
            sb.append("\"id\": \"").append(t.getId()).append("\",");
            sb.append("\"type\": \"").append(t.getType().name()).append("\",");
            sb.append("\"displayName\": \"").append(escapeJson(t.getType().getDisplayName())).append("\",");
            sb.append("\"symbol\": \"").append(t.getType().getSymbol()).append("\",");
            sb.append("\"amount\": ").append(t.getAmount()).append(",");
            sb.append("\"balanceAfter\": ").append(t.getBalanceAfter()).append(",");
            sb.append("\"description\": \"").append(escapeJson(t.getDescription())).append("\",");
            sb.append("\"timestamp\": \"").append(t.getFormattedTimestamp()).append("\"");
            sb.append("}");
        }
        sb.append("]");
        sb.append("}");
        return sb.toString();
    }

    private Map<String, String> readRequestBody(HttpExchange exchange) throws IOException {
        Map<String, String> map = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
            StringBuilder body = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
            String raw = body.toString().trim();
            if (raw.startsWith("{") && raw.endsWith("}")) {
                // Simple JSON parser for basic key-values
                String clean = raw.substring(1, raw.length() - 1);
                String[] pairs = clean.split(",");
                for (String pair : pairs) {
                    String[] kv = pair.split(":", 2);
                    if (kv.length == 2) {
                        String key = kv[0].trim().replace("\"", "");
                        String val = kv[1].trim().replace("\"", "");
                        map.put(key, val);
                    }
                }
            } else if (raw.contains("=")) {
                // URL-encoded form data
                String[] pairs = raw.split("&");
                for (String pair : pairs) {
                    String[] kv = pair.split("=", 2);
                    if (kv.length == 2) {
                        String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
                        String val = URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
                        map.put(key, val);
                    }
                }
            }
        }
        return map;
    }

    private Map<String, String> parseQueryParams(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isEmpty()) return map;
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8), URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return map;
    }

    private void sendJsonResponse(HttpExchange exchange, int statusCode, String json) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
