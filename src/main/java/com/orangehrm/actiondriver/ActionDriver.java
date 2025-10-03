package com.orangehrm.actiondriver;

import com.orangehrm.base.BaseClass;
//import com.orangehrm.utilities.ExtentManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ActionDriver {

    protected static Properties prop;
    private WebDriver driver;
    private WebDriverWait wait;
    public static final Logger logger = LogManager.getLogger(ActionDriver.class);


    public ActionDriver(WebDriver driver) {
        this.driver = driver;
        int explicitWait = Integer.parseInt(BaseClass.getProp().getProperty("explicitWait"));
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(explicitWait));
        logger.info("WebDriver instance is created" + Thread.currentThread().getId());
    }

    //wait for elements to be clickable
    private void waitForWebElementToBeClickable(By by) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(by));
        } catch (Exception e) {
            System.out.println("Element is not clickable" + e.getMessage());
        }
    }

    //Wait for elements to be visible
    private void waitForElementToBeVisible(By by) {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(by));
        } catch (Exception e) {
            System.out.println("Element is not visible: " + e.getMessage());
        }
    }

    //Scroll to element
    public void scrollToElement(By by) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            WebElement element = driver.findElement(by);
            js.executeScript("arguments[0],scrollIntoView(true)", element);
        } catch (Exception e) {
            System.out.println("Unable to locate element: " + e.getMessage());
        }
    }

    // Wait for the page to load
    public void waitForPageLoad(int timeOutInSec) {
        try {
            wait.withTimeout(Duration.ofSeconds(timeOutInSec)).until(WebDriver -> ((JavascriptExecutor) WebDriver)
                    .executeScript("return document.readyState").equals("complete"));
            System.out.println("Page load successfully");
        } catch (Exception e) {
            System.out.println("Page did not load" + timeOutInSec + "seconds. Exceptions: " + e.getMessage());
        }
    }

    //Method to click an elements
    public void click(By by) {
        String elementDescription = getElementDescription(by);
        try {
            waitForWebElementToBeClickable(by);
            driver.findElement(by).click();
//            ExtentManager.logStep("clicked an element: "+elementDescription);
            logger.info("clicked an element-->" + elementDescription);
        } catch (Exception e) {

            System.out.println("Unable to click element:" + e.getMessage());
//            ExtentManager.logFailure(BaseClass.getDriver(), "Unable to click element:", elementDescription+"_unable to click");
            logger.error("unable to click element");
        }
    }

    //Method to fill input field
    public void enterText(By by, String value) {
        try {
            waitForElementToBeVisible(by);
//            driver.findElement(by).clear();
//            driver.findElement(by).sendKeys(value);
            WebElement element = driver.findElement(by);
            element.clear();
            element.sendKeys(value);
            logger.info("Entered Value: " +  getElementDescription(by) +"-->  "+ value);
        } catch (Exception e) {
            logger.error("Unable to add text in input field: " + e.getMessage());

        }
    }

    //method for get text
    public String gettext(By by) {
        try {
            waitForElementToBeVisible(by);
            return driver.findElement(by).getText();
        } catch (Exception e) {
            System.out.println("unable to get the text: " + e.getMessage());
            return "";
        }
    }

    //method to compare two texts
    public boolean compareText(By by, String expectedText) {
        try {
            waitForElementToBeVisible(by);
            String actualText = driver.findElement(by).getText();
            if (expectedText.equals(actualText)) {
               logger.info("Text is matched: " + expectedText + "equals" + actualText);
//                ExtentManager.logStepWithScreenshot(BaseClass.getDriver(), "Compare Text", "Text Verified Successfully! "+actualText+ " equals "+expectedText);

                return true;
            } else {
                logger.error("The text is not matched" + expectedText + "is not equals to " + actualText);
//                ExtentManager.logFailure(BaseClass.getDriver(), "Text Comparison Failed!", "Text Comparison Failed! "+actualText+ " not equals "+expectedText);

                return false;
            }
        } catch (Exception e) {
            System.out.println("Unable to compare text: " + e.getMessage());
        }
        return false;
    }

    //method to check if the element is displayed
//    public boolean isDisplayed(By by){
//        try {
//            waitForElementToBeVisible(by);
//            boolean isDisplayed = driver.findElement(by).isDisplayed();
//            if (isDisplayed){
//                System.out.println("Element is visible");
//                return isDisplayed;
//            }
//            else {
//                return isDisplayed;
//            }
//        } catch (Exception e) {
//            System.out.println("Elements is not displayed" + e.getMessage());
//            return false;
//        }
//    }

    public boolean isDisplayed(By by) {
        try {
            waitForElementToBeVisible(by);
            logger.info("Element is displayed " + getElementDescription(by));
//            ExtentManager.logStep("Element is displayed: "+getElementDescription(by));
//            ExtentManager.logStepWithScreenshot(BaseClass.getDriver(), "Element is displayed: ", "Element is displayed: "+getElementDescription(by));
            return driver.findElement(by).isDisplayed();
        } catch (Exception e) {
            logger.error("Elements is not displayed " + e.getMessage());
        //    ExtentManager.logFailure(BaseClass.getDriver(),"Element is not displayed: ","Elemenet is not displayed: "+getElementDescription(by));
            return false;
        }
    }

    // Method to get the description of an element using By locator
    public String getElementDescription(By locator) {
        // Check for null driver or locator to avoid NullPointerException
        if (driver == null) {
            return "Driver is not initialized.";
        }
        if (locator == null) {
            return "Locator is null.";
        }

        try {
            // Find the element using the locator
            WebElement element = driver.findElement(locator);

            // Get element attributes
            String name = element.getDomProperty("name");
            String id = element.getDomProperty("id");
            String text = element.getText();
            String className = element.getDomProperty("class");
            String placeholder = element.getDomProperty("placeholder");

            // Return a description based on available attributes
            if (isNotEmpty(name)) {
                return "Element with name: " + name;
            } else if (isNotEmpty(id)) {
                return "Element with ID: " + id;
            } else if (isNotEmpty(text)) {
                return "Element with text: " + truncate(text, 50);
            } else if (isNotEmpty(className)) {
                return "Element with class: " + className;
            } else if (isNotEmpty(placeholder)) {
                return "Element with placeholder: " + placeholder;
            } else {
                return "Element located using: " + locator.toString();
            }
        } catch (Exception e) {
            // Log exception for debugging
            e.printStackTrace(); // Replace with a logger in a real-world scenario
            return "Unable to describe element due to error: " + e.getMessage();
        }
    }

    // Utility method to check if a string is not null or empty
    private boolean isNotEmpty(String value) {
        return value != null && !value.isEmpty();
    }

    // Utility method to truncate long strings
    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength) + "...";
    }
}

