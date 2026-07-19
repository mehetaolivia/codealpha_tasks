import java.io.*;
import java.util.*;

public class StockTradingPlatform {

    // ---------------- STOCK CLASS ----------------
    static class Stock {
        String symbol;
        String name;
        double price;

        Stock(String symbol, String name, double price) {
            this.symbol = symbol;
            this.name = name;
            this.price = price;
        }

        void updatePrice(double newPrice) {
            price = newPrice;
        }
    }

    // ---------------- TRANSACTION CLASS ----------------
    static class Transaction {
        String type;
        String symbol;
        int quantity;
        double price;

        Transaction(String type, String symbol, int quantity, double price) {
            this.type = type;
            this.symbol = symbol;
            this.quantity = quantity;
            this.price = price;
        }

        public String toString() {
            return type + " " + quantity + " " + symbol + " @ " + price;
        }
    }

    // ---------------- USER CLASS ----------------
    static class User {
        String name;
        double balance;
        Map<String, Integer> portfolio;
        List<Transaction> history;

        User(String name, double balance) {
            this.name = name;
            this.balance = balance;
            portfolio = new HashMap<>();
            history = new ArrayList<>();
        }

        void buyStock(Stock stock, int qty) {
            double cost = stock.price * qty;

            if (cost > balance) {
                System.out.println("Insufficient balance!");
                return;
            }

            balance -= cost;
            portfolio.put(stock.symbol,
                    portfolio.getOrDefault(stock.symbol, 0) + qty);

            history.add(new Transaction("BUY", stock.symbol, qty, stock.price));

            System.out.println("Stock Purchased Successfully.");
        }

        void sellStock(Stock stock, int qty) {

            int owned = portfolio.getOrDefault(stock.symbol, 0);

            if (owned < qty) {
                System.out.println("Not enough shares.");
                return;
            }

            portfolio.put(stock.symbol, owned - qty);

            if (portfolio.get(stock.symbol) == 0)
                portfolio.remove(stock.symbol);

            balance += stock.price * qty;

            history.add(new Transaction("SELL", stock.symbol, qty, stock.price));

            System.out.println("Stock Sold Successfully.");
        }

        void showPortfolio(Map<String, Stock> market) {

            System.out.println("\n------ Portfolio ------");

            double total = balance;

            System.out.println("Cash Balance : $" + balance);

            for (String s : portfolio.keySet()) {

                int qty = portfolio.get(s);
                double value = qty * market.get(s).price;

                total += value;

                System.out.println(
                        s + " -> " + qty + " shares | Value : $" + value);
            }

            System.out.println("-----------------------");
            System.out.println("Total Net Worth : $" + total);
        }

        void showHistory() {

            System.out.println("\nTransaction History");

            if (history.isEmpty()) {
                System.out.println("No transactions.");
                return;
            }

            for (Transaction t : history)
                System.out.println(t);
        }

        void savePortfolio() {

            try {
                PrintWriter pw = new PrintWriter(new FileWriter("portfolio.txt"));

                pw.println(balance);

                for (String s : portfolio.keySet()) {
                    pw.println(s + "," + portfolio.get(s));
                }

                pw.close();

            } catch (Exception e) {
                System.out.println("Error Saving File.");
            }
        }

        void loadPortfolio() {

            try {

                File file = new File("portfolio.txt");

                if (!file.exists())
                    return;

                Scanner sc = new Scanner(file);

                balance = Double.parseDouble(sc.nextLine());

                while (sc.hasNextLine()) {

                    String line = sc.nextLine();

                    String parts[] = line.split(",");

                    portfolio.put(parts[0],
                            Integer.parseInt(parts[1]));
                }

                sc.close();

            } catch (Exception e) {
                System.out.println("Error Loading File.");
            }
        }

    }

    // ---------------- MAIN ----------------

    public static void main(String args[]) {

        Scanner sc = new Scanner(System.in);

        Map<String, Stock> market = new HashMap<>();

        market.put("AAPL", new Stock("AAPL", "Apple", 190));
        market.put("GOOG", new Stock("GOOG", "Google", 135));
        market.put("MSFT", new Stock("MSFT", "Microsoft", 340));
        market.put("TSLA", new Stock("TSLA", "Tesla", 250));
        market.put("AMZN", new Stock("AMZN", "Amazon", 145));

        User user = new User("Investor", 10000);

        user.loadPortfolio();

        while (true) {

            System.out.println("\n===== STOCK TRADING PLATFORM =====");

            System.out.println("1. Display Market");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. Transaction History");
            System.out.println("6. Update Market Prices");
            System.out.println("7. Save Portfolio");
            System.out.println("8. Exit");

            System.out.print("Enter Choice : ");

            int choice = sc.nextInt();

            switch (choice) {

                case 1:

                    System.out.println("\n------ Market Data ------");

                    for (Stock s : market.values()) {
                        System.out.println(s.symbol + " | "
                                + s.name + " | $"
                                + s.price);
                    }

                    break;

                case 2:

                    System.out.print("Enter Stock Symbol : ");
                    String buy = sc.next().toUpperCase();

                    if (!market.containsKey(buy)) {
                        System.out.println("Invalid Symbol");
                        break;
                    }

                    System.out.print("Quantity : ");
                    int qty = sc.nextInt();

                    user.buyStock(market.get(buy), qty);

                    break;

                case 3:

                    System.out.print("Enter Stock Symbol : ");
                    String sell = sc.next().toUpperCase();

                    if (!market.containsKey(sell)) {
                        System.out.println("Invalid Symbol");
                        break;
                    }

                    System.out.print("Quantity : ");
                    qty = sc.nextInt();

                    user.sellStock(market.get(sell), qty);

                    break;

                case 4:

                    user.showPortfolio(market);

                    break;

                case 5:

                    user.showHistory();

                    break;

                case 6:

                    Random r = new Random();

                    for (Stock s : market.values()) {

                        double change = (r.nextDouble() * 20) - 10;

                        s.updatePrice(
                                Math.round((s.price + change) * 100.0) / 100.0);
                    }

                    System.out.println("Market Prices Updated.");

                    break;

                case 7:

                    user.savePortfolio();

                    System.out.println("Portfolio Saved.");

                    break;

                case 8:

                    user.savePortfolio();

                    System.out.println("Thank You!");

                    System.exit(0);

                default:

                    System.out.println("Invalid Choice.");
            }

        }

    }
}