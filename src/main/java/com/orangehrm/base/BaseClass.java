package com.orangehrm.base;

import com.orangehrm.actiondriver.ActionDriver;
//import com.orangehrm.utilities.ExtentManager;
import com.orangehrm.utilities.LoggerManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;



import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import org.apache.logging.log4j.Logger;

public class BaseClass {

    protected static Properties prop;
//    protected static WebDriver driver;
//    private static ActionDriver actionDriver;

    private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
    private static final ThreadLocal<ActionDriver> actionDriver = new ThreadLocal<>();

    private static final Logger logger = LoggerManager.getLogger(BaseClass.class);

    public static Properties getProp() {
        return prop;
    }

    public static void setProp(Properties prop) {
        BaseClass.prop = prop;
    }

    @BeforeSuite
    public void loadConfig() throws IOException {
        //load the configuration file

        prop = new Properties();
        FileInputStream fis = new FileInputStream("src/main/resources/config.properties");
        prop.load(fis);
        logger.info("config file loaded");

        //Start the Extent Report
//        ExtentManager.getReporter();
    }


    @BeforeMethod
    public synchronized void setup() throws IOException {
        System.out.println("Setting up webdriver for " + this.getClass().getSimpleName());
        launchBrowser();
        configureBrowser();
        staticWait(2);
        logger.info("Webdriver initialised and browser maximized");
        logger.trace("Trace message");
        logger.error("Error message");
        logger.debug("Debug message");
        logger.fatal("Fatal message");
        logger.warn("Warn message");

        //Initialize the actionDriver only once
//            if (actionDriver == null){
//                actionDriver = new ActionDriver(driver);
//                logger.info("Action driver instance is created");
//            }

        actionDriver.set(new ActionDriver(getDriver()));
        logger.info("ActionDriver initialize for thread : " + Thread.currentThread().getId() );
    }

    //Initialize the WebDriver based on browser defined in config.properties file
    private void launchBrowser(){

        String browser = prop.getProperty("browser");

        if(browser.equalsIgnoreCase("chrome")){
//            driver = new ChromeDriver();
            driver.set(new ChromeDriver());
//            ExtentManager.registerDriver(getDriver());
            logger.info("ChromeDriver instance is created");

        }
        else if (browser.equalsIgnoreCase("firefox")){
//            driver = new FirefoxDriver();
            driver.set(new FirefoxDriver());
//            ExtentManager.registerDriver(getDriver());
            logger.info("FireFoxDriver instance is created");
        }
        else if (browser.equalsIgnoreCase("edge")){
//            driver = new EdgeDriver();
            driver.set(new EdgeDriver());
//            ExtentManager.registerDriver(getDriver());
            logger.info("EdgeDriver instance is created");
        }
        else throw new IllegalArgumentException("Browser not supported " + browser);
    }

    //Initialize the webdriver based on browser defined in config file properties
    private void configureBrowser(){
        //Implicit wait
        int implicitWait = Integer.parseInt(prop.getProperty("implicitWait"));
        getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));

        //Maximize the window
        getDriver().manage().window().maximize();

        //Navigate to Url
        try {
            getDriver().get(prop.getProperty("url"));
        } catch (Exception e) {
            System.out.println("Failed to navigate the URL"+ e.getMessage());
        }
    }

    //static method for wait
    public void staticWait(int seconds){
        LockSupport.parkNanos(TimeUnit.SECONDS.toNanos(seconds)  );
    }

    @AfterMethod
    public synchronized void tearDown(){
        if (getDriver()!=null){
            try {
                getDriver().quit();
            } catch (Exception e) {
                System.out.println("Unable to quit the browser" + e.getMessage());
            }
        }
        logger.info("Webdriver instance is closed");
        driver.remove();
        actionDriver.remove();
        //        actionDriver=null;
//        driver = null;

    }

    //Method for get driver outside the package
//    public WebDriver getDriver(){
//        return driver;
//    }

    //Getter method for Webdriver
    public static WebDriver getDriver(){
        if (driver.get() == null){
            System.out.println("Webdriver is not initialised");
            throw new IllegalStateException("Webdriver is not initialised");
        }
        return driver.get();
    }

    // Driver setter method
    public void setDriver(ThreadLocal<WebDriver> driver) {
        BaseClass.driver = driver;
    }

    //Getter method for ActionDriver
    public static ActionDriver getActionDriver(){
        if (actionDriver.get() == null){
            System.out.println("ActionDriver is not initialised");
            throw new IllegalStateException("ActionDriver is not initialised");
        }
        return actionDriver.get();
    }


}
