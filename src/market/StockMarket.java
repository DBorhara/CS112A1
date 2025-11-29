package market;

import edu.rutgers.cs112.LL.LLNode;

/**
 * The StockMarket simulates a single user's stock trading activities over a period of time. It
 * manages stock data, user portfolio, transaction history, and account balance.
 *
 * <p>Linked Lists are used for transaction history and portfolio holdings, while an array is used
 * for stock data.
 *
 * @author Vishal Saravanan
 * @author George Janulis
 * @author Sadhana Vasanthakumar
 */
public class StockMarket {

  private Stock[] stockData; // All stock data for the market
  private LLNode<Holding> portfolio; // User's current stock holdings
  private LLNode<Transaction> transactions; // History of all transactions

  private double balance;
  private int currentDay;
  private int transactionCount;
  private int numHoldings;

  /**
   * Constructs a new StockMarket instance with the specified initial balance. Initializes all data
   * structures to null and sets default values for tracking variables.
   *
   * @param initialBalance the starting balance for trading operations
   */
  public StockMarket(double initialBalance) {
    this.stockData = null;
    this.portfolio = null;
    this.transactions = null;
    this.balance = initialBalance;
    this.currentDay = 0;
    this.transactionCount = 0;
    this.numHoldings = 0;
  }

  /**
   * Creates and initializes the stock data array from a CSV input file. Parses the file to extract
   * stock symbols and their historical price data, creating Stock objects for each symbol with
   * complete price history.
   *
   * <p>The first row contains a single integer, the number of unique stocks. Each subsequent row
   * contains the symbol for a single stock, followed by its price history.
   *
   * @param inputFile the path to the CSV file containing stock data.
   */
  public void readStockData(String inputFile) {
    StdIn.setFile(inputFile);

    int stockDataLength = Integer.parseInt(StdIn.readLine());

    this.stockData = new Stock[stockDataLength];
    int stockIndex = 0;

    for (int i = 0; i < stockData.length; i++) {
      String currentStockLine = StdIn.readLine();

      String[] currentStock = currentStockLine.split(",");
      double[] stockPrices = new double[currentStock.length - 1];

      String ticker = currentStock[0];

      for (int j = 1; j < currentStock.length; j++) {
        double price = Double.parseDouble(currentStock[j]);
        stockPrices[j - 1] = price;
      }

      this.stockData[i] = new Stock(ticker, stockPrices);
      stockIndex = stockIndex + 1;
    }
  }

  /**
   * Advances the simulation to the next day. Increment currentDay by 1. Then check if currentDay is
   * less than the length of the price history of ANY stock. (all stocks should have the same price
   * history length)
   *
   * @return true if currentDay is less than the stock price history length
   */
  public boolean nextDay() {
    currentDay++;
    int priceHistoryLength = stockData[0].getPriceHistory().length;

    if (currentDay < priceHistoryLength) {
      return true;
    } else {
      return false;
    }
  }

  /**
   * Updates the account balance based on a transaction. Decreases balance for buy transactions and
   * increases for sell transactions.
   *
   * @param quantity the quantity of stocks involved in the transaction
   * @param pricePerShare the price per share at the time of transaction
   * @param type the transaction type (Transaction.BUY decreases balance, Transaction.SELL increases
   *     balance)
   */
  public void updateBalance(int quantity, double pricePerShare, String type) {
    double totalValue = quantity * pricePerShare;

    if (type.equals("BUY")) {
      balance = balance - totalValue;
    }

    if (type.equals("SELL")) {
      balance = balance + totalValue;
    }
  }

  /**
   * Executes a buy transaction for the specified stock and quantity. Attempts to buy the stock if
   * it exists and sufficient funds are available.
   *
   * <p>View the assignment description for exact implementation details.
   *
   * @param stockID the unique identifier of the stock to purchase
   * @param qty the quantity of shares to buy
   * @return true if transaction successful, false otherwise
   */
  public boolean buyStock(String stockID, int qty) {
    if (qty <= 0) {
      return false;
    }

    Stock selectedStock = null;
    for (int i = 0; i < stockData.length; i++) {
      Stock currentStock = stockData[i];
      if (currentStock.getStockID().equals(stockID)) {
        selectedStock = currentStock;
        break;
      }
    }
    if (selectedStock == null) {
      return false;
    }

    double currentStockPrice = selectedStock.getPriceHistory()[currentDay];

    double totalPrice = qty * currentStockPrice;

    if (totalPrice > balance) {
      return false;
    }
    int nextHoldingId = getNextHoldingID();
    Holding stockPurchase = new Holding(nextHoldingId, selectedStock, qty, totalPrice, currentDay);
    LLNode<Holding> currentNode = new LLNode<Holding>(stockPurchase);
    currentNode.setNext(portfolio);
    portfolio = currentNode;
    numHoldings++;

    updateBalance(qty, currentStockPrice, Transaction.BUY);
    addTransaction(stockPurchase, qty, currentDay, Transaction.BUY);
    return true;
  }

  /**
   * Executes a sell transaction for the specified stock and quantity. Attempts to sell the stock if
   * a holding for it exists. May have to search through and sell multiple holdings to reach the
   * desired quantity, and if so, should sell the highest value holdings first (ignoring their
   * cost).
   *
   * <p>View the assignment description for exact implementation details.
   *
   * @param stockID the unique identifier of the stock to sell
   * @param qty the quantity of shares to sell
   * @return true if transaction successful, false otherwise
   */
  public boolean sellStock(String stockID, int qty) {
    if (qty <= 0) {
      return false;
    }
    if (portfolio == null) {
      return false;
    }

    LLNode<Holding> previousNode = null;
    LLNode<Holding> currentNode = portfolio;

    LLNode<Holding> bestPrev = null;
    LLNode<Holding> bestNode = null;
    double bestValue = 0;

    while (currentNode != null) {
      Holding currentHolding = currentNode.getData();
      if (currentHolding.getStock().getStockID().equals(stockID)) {
        double priceNow = currentHolding.getStock().getPriceHistory()[currentDay];
        double valueNow = priceNow * currentHolding.getQuantity();
        if (bestNode == null || valueNow > bestValue) {
          bestNode = currentNode;
          bestPrev = previousNode;
          bestValue = valueNow;
        }
      }
      previousNode = currentNode;
      currentNode = currentNode.getNext();
    }
    if (bestNode == null) return false;

    Holding bestValueHolding = bestNode.getData();
    double currentMarketPrice = bestValueHolding.getStock().getPriceHistory()[currentDay];

    int sellQty = Math.min(qty, bestValueHolding.getQuantity());

    updateBalance(sellQty, currentMarketPrice, Transaction.SELL);
    addTransaction(bestValueHolding, sellQty, currentDay, Transaction.SELL);

    boolean soldAny = false;
    if (sellQty > 0) {
      soldAny = true;
    }

    if (bestValueHolding.getQuantity() > sellQty) {
      bestValueHolding.setQuantity(bestValueHolding.getQuantity() - sellQty);
    } else {
      if (bestPrev == null) {
        portfolio = bestNode.getNext();
      } else {
        bestPrev.setNext(bestNode.getNext());
      }
      numHoldings--;
    }
    int remaining = qty - sellQty;
    if (remaining > 0) {
      boolean soldMore = sellStock(stockID, remaining);
      soldAny = soldAny || soldMore;
    }
    return soldAny;
  }

  /**
   * Adds a new transaction to the transaction history linked list. Creates a Transaction object
   * with the provided details and adds it to the front of the transaction history list.
   * Automatically assigns a unique transaction ID.
   *
   * @param s the Stock object involved in the transaction
   * @param transactionDay the day when the transaction occurred
   * @param type the type of transaction, Transaction.BUY or Transaction.SELL
   */
  public void addTransaction(Holding s, int quantity, int transactionDay, String type) {
    Stock stock = s.getStock();
    double pricePerStock = stock.getPriceHistory()[transactionDay];
    double totalPrice = quantity * pricePerStock;
    Transaction t =
        new Transaction(
            transactionCount, transactionDay, stock, quantity, pricePerStock, totalPrice, type);
    LLNode<Transaction> newHead = new LLNode<Transaction>(t);

    newHead.setNext(transactions);
    transactions = newHead;
    transactionCount++;
  }

  /**
   * Calculates the Return on Investment (ROI) for a specific stock in the portfolio. ROI is
   * calculated as ((currentValue - totalCost) / totalCost) * 100.
   *
   * @param stockID the unique identifier of the stock to calculate ROI for
   * @return the ROI as a percentage (positive for gains, negative for losses), or 0.0 if the stock
   *     is not found or original price is zero
   */
  public double calculateROI(String stockID) {
    // WRITE YOUR CODE HERE
    double totalCost = 0.00;
    double totalValue = 0.00;
    LLNode<Holding> currentNode = portfolio;
    while (currentNode != null) {
      Holding currentHolding = currentNode.getData();
      double currentHoldingPrice = currentHolding.getStock().getPriceHistory()[currentDay];
      if (currentHolding.getStock().getStockID().equals(stockID)) {
        totalCost += currentHolding.getCost();
        totalValue += (currentHolding.getQuantity() * currentHoldingPrice);
      }
      currentNode = currentNode.getNext();
    }
    if (totalValue == 0.00) {
      return 0.00;
    } else {
      return ((totalValue - totalCost) / totalCost) * 100.0;
    }
  }

  /**
   * Iterates through all portfolio holdings to determine which stocks represent the maximum and
   * minimum total profit values.
   *
   * @return a string array containing the two stock IDs for the extremas.
   */
  public String[] findExtrema() {
    if (portfolio == null) {
      return new String[] {"", ""};
    }

    LLNode<Holding> currentNode = portfolio;

    Holding highestProfitValueHolding = currentNode.getData();
    Holding lowestProfitValueHolding = currentNode.getData();

    double marketPrice = highestProfitValueHolding.getStock().getPriceHistory()[currentDay];
    double mostProfit =
        highestProfitValueHolding.getQuantity() * marketPrice - highestProfitValueHolding.getCost();
    double leastProfit = mostProfit;

    while (currentNode != null) {
      Holding currentHolding = currentNode.getData();

      double holdingMarketPrice = currentHolding.getStock().getPriceHistory()[currentDay];
      double profit =
          (currentHolding.getQuantity() * holdingMarketPrice) - currentHolding.getCost();

      if (profit > mostProfit) {
        mostProfit = profit;
        highestProfitValueHolding = currentHolding;
      }
      if (profit < leastProfit) {
        leastProfit = profit;
        lowestProfitValueHolding = currentHolding;
      }
      currentNode = currentNode.getNext();
    }

    return new String[] {
      highestProfitValueHolding.getStock().getStockID(),
      lowestProfitValueHolding.getStock().getStockID()
    };
  }

  // Getter Methods
  public Stock[] getStockData() {
    return stockData;
  }

  public LLNode<Holding> getPortfolio() {
    return portfolio;
  }

  public LLNode<Transaction> getTransactions() {
    return transactions;
  }

  public double getBalance() {
    return balance;
  }

  public int getCurrentDay() {
    return currentDay;
  }

  public int getTransactionCount() {
    return transactionCount;
  }

  public int getHoldings() {
    return numHoldings;
  }

  public int getNextHoldingID() {
    LLNode<Transaction> current = transactions;
    int ID = 1;
    while (current != null) {
      if (current.getData().getType() == Transaction.BUY) {
        ID++;
      }
      current = current.getNext();
    }
    return ID;
  }
}
