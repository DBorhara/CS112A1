package test;

import static org.junit.Assert.*;
import org.junit.*;

import market.*;
 


/*
* This is a JUnit Test Class, which uses the JUnit package to create
* and run tests (just like in Lab 2)
* 
* You can use this to evaluate your code. Examine these tests, as writing
* similar test cases will help you immensly on other Assignments/Labs, as
* well as moving forward in your CS career.
*
* You WILL NOT SUBMIT THIS CLASS. This is for your own testing purposes only.
*/
public class StockMarketTest {
    

    @Test
    public void testReadStockData(){
        int initPrice = 1000;
        StockMarket market = new StockMarket(initPrice);
        market.readStockData("input1.txt");
        Stock[] stocks = market.getStockData();
        
        // Iterate over the stocks array, and for each check that the data matches the stocks from input1.txt
        // You can hardcode the values from input1.txt here to compare against.
        
        fail("Test not implemented"); // remove this once you write the test
    }

    @Test
    public void testNextDay() { 
        int initPrice = 1000;
        StockMarket market = new StockMarket(initPrice); 
        market.readStockData("input1.txt");
        assertTrue(market.getCurrentDay() == 0);

        // Call market.nextDay() multiple times and verify that the current day is incremented correctly
        
        fail("Test not implemented"); // remove this once you write the test
    }

    @Test
    public void testUpdateBalance() {
        int initPrice = 1000;
        StockMarket market = new StockMarket(initPrice); 
        market.readStockData("input1.txt");
        assertTrue(market.getBalance() == initPrice);

        // Call market.updateBalance() with various amounts and verify that the balance is updated correctly
        
        fail("Test not implemented"); // remove this once you write the test
    }

    @Test
    public void testBuyStock() {
        int initPrice = 1000;
        StockMarket market = new StockMarket(initPrice);  
        market.readStockData("input1.txt");

        // Call market.buyStock() with various amounts and verify that the balance and portfolio
        // Be sure to test the boolean output of buyStock(), which should return false if the purchase failed
        
        fail("Test not implemented"); // remove this once you write the test
    }
    
    @Test
    public void testSellStock() {
        int initPrice = 1000;
        StockMarket market = new StockMarket(initPrice);  
        market.readStockData("input1.txt");

        // First call market.buyStock() to buy some stocks to sell later
        // Call market.sellStock() with various amounts and verify that the balance and portfolio
        // Be sure to test the boolean output of sellStock(), which should return false if the sale failed
        
        fail("Test not implemented"); // remove this once you write the test
    }

    @Test
    public void testAddTransaction() {
        int initPrice = 1000;
        StockMarket market = new StockMarket(initPrice);  
        market.readStockData("input1.txt");
         
        // Call market.addTransaction() multiple times and verify that the transactions linked list contains the correct data
        // You do NOT need to call buyStock() or sellStock() to do this, you can directly call addTransaction()
        
        fail("Test not implemented"); // remove this once you write the test
    }

    @Test
    public void testCalculateROI() {
        int initPrice = 1000;
        StockMarket market = new StockMarket(initPrice); 
        market.readStockData("input1.txt"); 

        // First call market.buyStock() to buy some stocks. Increment the day to change stock prices.
        // Call market.calculateROI() and verify that it returns the correct ROI value
        
        fail("Test not implemented"); // remove this once you write the test
    }

    @Test
    public void testFindExtrema() {
        int initPrice = 1000;
        StockMarket market = new StockMarket(initPrice);  
        market.readStockData("input1.txt");
        
        // First call market.buyStock() to buy some stocks. Increment the day to change stock prices.
        // Call market.findExtrema() and verify that it returns the correct highest and lowest price stocks
        
        fail("Test not implemented"); // remove this once you write the test
    }
}
