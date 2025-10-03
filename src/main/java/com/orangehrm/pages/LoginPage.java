package com.orangehrm.pages;

import com.orangehrm.actiondriver.ActionDriver;
import com.orangehrm.base.BaseClass;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage {

    private ActionDriver actionDriver;

    //Define the locators
    private By userNameField = By.xpath("//input[@name='username']");
    private By passwordField = By.xpath("//input[@name='password']");
    private By loginButton = By.xpath("//button[@type = 'submit']");
    private By errorMessage = By.xpath("//p[text() = \"Invalid credentials\"]");

    // Initialize the ActionDriver object by passing WebDriver instance
//     public LoginPage(WebDriver driver){
//        this.actionDriver = new ActionDriver(driver);
//    }

    public LoginPage(WebDriver driver){
        this.actionDriver = BaseClass.getActionDriver();
    }

    //Method to perform login
    public void login(String userName, String password){
        actionDriver.enterText(userNameField, userName);
        actionDriver.enterText(passwordField, password);
        actionDriver.click(loginButton);
    }

    //Method to check error is displaying
    public boolean isErrorMessageDisplayed(){
        return actionDriver.isDisplayed(errorMessage);
    }

    //Method to get text from error.
    public String getErrorMessage(){
        return actionDriver.gettext(errorMessage);
    }

    //Verify the error text
    public boolean verifyErrorMessage(String expectedError){

         return actionDriver.compareText(errorMessage, expectedError);
    }
}
