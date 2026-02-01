package test;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.*;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;

public class DDTSauceDemoTest {

    private static final String USERNAME = "bsuser_wafru5";
    private static final String ACCESS_KEY = "kFPbTHC945T7HykPyiCx";

    @DataProvider(name = "browsers")
    public Object[][] browserProvider() {
        return new Object[][]{
                {"Edge"},
                {"Firefox"}
        };
    }

    @Test(dataProvider = "browsers")
    public void runDDTTestsOnBrowserStack(String browser) throws Exception {

        HashMap<String, Object> browserstackOptions = new HashMap<>();
        browserstackOptions.put("os", "Windows");
        browserstackOptions.put("osVersion", "11");
        browserstackOptions.put("sessionName", "Assignment6 - " + browser);
        browserstackOptions.put("buildName", "Assignment6-MultiBrowser");

        DesiredCapabilities caps = new DesiredCapabilities();
        caps.setCapability("browserName", browser);
        caps.setCapability("browserVersion", "latest");
        caps.setCapability("bstack:options", browserstackOptions);

        WebDriver driver = new RemoteWebDriver(
                new URL("https://" + USERNAME + ":" + ACCESS_KEY + "@hub.browserstack.com/wd/hub"),
                caps
        );

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        FileInputStream file = new FileInputStream("testdata.xlsx");
        Workbook workbook = new XSSFWorkbook(file);
        Sheet sheet = workbook.getSheet("TestCases");

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {

            Row row = sheet.getRow(i);
            if (row == null) continue;

            String testId = row.getCell(0).getStringCellValue();
            String testType = row.getCell(1).getStringCellValue();
            String username = row.getCell(2).getStringCellValue();
            String password = row.getCell(3).getStringCellValue();
            String product = row.getCell(4) != null ? row.getCell(4).getStringCellValue() : "";
            String expected = row.getCell(5).getStringCellValue();

            String status = "FAILED";

            try {
                // ===== OPEN SITE =====
                driver.get("https://www.saucedemo.com/");

                // ===== LOGIN =====
                wait.until(ExpectedConditions.elementToBeClickable(By.id("user-name"))).clear();
                driver.findElement(By.id("user-name")).sendKeys(username);

                driver.findElement(By.id("password")).clear();
                driver.findElement(By.id("password")).sendKeys(password);

                driver.findElement(By.id("login-button")).click();

                // ===== LOGIN TEST =====
                if (testType.equalsIgnoreCase("login")) {

                    if (expected.equalsIgnoreCase("success")) {
                        wait.until(ExpectedConditions.urlContains("inventory"));
                        status = "PASSED";
                    }

                    if (expected.equalsIgnoreCase("error")) {
                        wait.until(ExpectedConditions.visibilityOfElementLocated(
                                By.className("error-message-container")));
                        status = "PASSED";
                    }
                }

                // ===== ADD TO CART =====
                if (testType.equalsIgnoreCase("add_to_cart")) {

                    wait.until(ExpectedConditions.elementToBeClickable(
                            By.xpath("//div[text()='" + product + "']/../../..//button")
                    )).click();

                    wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.className("shopping_cart_badge")));
                    status = "PASSED";
                }

                // ===== REMOVE FROM CART =====
                if (testType.equalsIgnoreCase("remove_from_cart")) {

                    wait.until(ExpectedConditions.elementToBeClickable(
                            By.xpath("//div[text()='" + product + "']/../../..//button")
                    )).click();

                    wait.until(ExpectedConditions.invisibilityOfElementLocated(
                            By.className("shopping_cart_badge")));
                    status = "PASSED";
                }

                // ===== OPEN CART =====
                if (testType.equalsIgnoreCase("open_cart")) {

                    wait.until(ExpectedConditions.elementToBeClickable(
                            By.className("shopping_cart_link")
                    )).click();

                    wait.until(ExpectedConditions.urlContains("cart"));
                    status = "PASSED";
                }

                // ===== LOGOUT =====
                if (testType.equalsIgnoreCase("logout")) {

                    wait.until(ExpectedConditions.elementToBeClickable(
                            By.id("react-burger-menu-btn")
                    )).click();

                    wait.until(ExpectedConditions.elementToBeClickable(
                            By.id("logout_sidebar_link")
                    )).click();

                    wait.until(ExpectedConditions.visibilityOfElementLocated(
                            By.id("login-button")));
                    status = "PASSED";
                }

            } catch (Exception e) {
                status = "FAILED";
            }

            // ===== WRITE RESULT =====
            Cell resultCell = row.getCell(6);
            if (resultCell == null) {
                resultCell = row.createCell(6);
            }
            resultCell.setCellValue(status);

            System.out.println(browser + " | " + testId + " -> " + status);
        }

        file.close();
        FileOutputStream out = new FileOutputStream("testdata.xlsx");
        workbook.write(out);
        out.close();

        driver.quit();
    }
}
