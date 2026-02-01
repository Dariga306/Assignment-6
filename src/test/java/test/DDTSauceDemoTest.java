package test;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.*;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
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
                {"Chrome"},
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

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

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
            String expected = row.getCell(5).getStringCellValue();

            String status = "FAILED";

            try {
                driver.get("https://www.saucedemo.com/");

                driver.findElement(By.id("user-name")).sendKeys(username);
                driver.findElement(By.id("password")).sendKeys(password);
                driver.findElement(By.id("login-button")).click();

                if (testType.equalsIgnoreCase("login")) {
                    if (expected.equalsIgnoreCase("success")
                            && driver.getCurrentUrl().contains("inventory")) {
                        status = "PASSED";
                    }

                    if (expected.equalsIgnoreCase("error")
                            && driver.findElements(By.className("error-message-container")).size() > 0) {
                        status = "PASSED";
                    }
                }

            } catch (Exception e) {
                status = "FAILED";
            }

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
