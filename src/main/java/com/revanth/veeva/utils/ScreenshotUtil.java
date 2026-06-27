package com.revanth.veeva.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public class ScreenshotUtil {

    public static String captureScreenshot(WebDriver driver, String fileName) {

        File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);

        String destination = "test-output/screenshots/" + fileName + ".png";

        try {
            Files.createDirectories(new File("test-output/screenshots").toPath());

            Files.copy(source.toPath(),
                    new File(destination).toPath(),
                    StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException e) {
            e.printStackTrace();
        }

        return destination;
    }
}