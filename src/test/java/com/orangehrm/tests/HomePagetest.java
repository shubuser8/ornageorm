package com.orangehrm.tests;

import com.orangehrm.base.BaseClass;
import com.orangehrm.pages.HomePage;
import com.orangehrm.pages.LoginPage;
//import com.orangehrm.utilities.ExtentManager;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class HomePagetest extends BaseClass {

    private LoginPage loginPage;
    private HomePage homePage;

    @BeforeMethod
    public void setupPages(){
        loginPage = new LoginPage(getDriver());
        homePage = new HomePage(getDriver());
    }

    @Test
    public void verifyOrangeHRMLogo(){
//        ExtentManager.startTest("Home Page Verify Logo Test");
//        ExtentManager.logStep("Navigating to Login Page entering username and password");
//        loginPage.login(username, password);
        loginPage.login("admin", "admin123");
        Assert.assertTrue(homePage.verifyOrangeHRMlogo(), "Logo not visible");
//        ExtentManager.logStep("Validation Successful");
        homePage.logout();
//        ExtentManager.logStep("Logged out Successfully!");
    }

}