package Ejercicios2;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.io.FileHandler;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.io.FileWriter;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Ejercicio1 {
    static WebDriver driver;
    static FileWriter log;

    public static void escribirLog(String mensaje) throws Exception {
        String hora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        log.write("[" + hora + "] " + mensaje + "\n");
        log.flush();
        System.out.println("[" + hora + "] " + mensaje);
    }

    public static void capturarPantalla(String sitio, String subTarea, String nombre) throws Exception {
        File carpeta = new File("evidencias/" + sitio + "/" + subTarea);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String ruta = "evidencias/" + sitio + "/" + subTarea + "/" + nombre + "_" + fecha + ".png";

        TakesScreenshot screenshot = (TakesScreenshot) driver;
        File origen = screenshot.getScreenshotAs(OutputType.FILE);
        File destino = new File(ruta);
        FileHandler.copy(origen, destino);

        escribirLog("Evidencia creada: " + destino.getName());
    }

    public static void capturarElemento(WebElement elemento, String sitio, String subTarea, String nombre) throws Exception {
        File carpeta = new File("evidencias/" + sitio + "/" + subTarea);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String ruta = "evidencias/" + sitio + "/" + subTarea + "/" + nombre + "_" + fecha + ".png";

        File origen = elemento.getScreenshotAs(OutputType.FILE);
        File destino = new File(ruta);
        FileHandler.copy(origen, destino);

        escribirLog("Evidencia de elemento creada: " + destino.getName());
    }

    public static void main(String[] args) throws Exception {
        String sitioWeb = "demo";
        String tarea = "ejercicio 1";

        File carpetaLogs = new File("logs");
        if (!carpetaLogs.exists()){
            carpetaLogs.mkdir();
        }

        log = new FileWriter("logs/ejercicios2.log", true);

        try {
            log.write("\n===========================================\n");
            log.write(LocalDateTime.now() + " Inicio de prueba - Ejercicio 1\n");
            log.flush();

            driver = new ChromeDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            driver.manage().window().maximize();

            escribirLog("Se inicia la prueba.");
            driver.get("https://www.demoblaze.com/");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("tbodyid")));
            escribirLog("Página inicial cargada y captura de pantalla.");
            capturarPantalla(sitioWeb, tarea, "01_pagina_inicial");

            WebElement tarjetaProducto = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[@class='card h-100']")
            ));
            capturarElemento(tarjetaProducto, sitioWeb, tarea, "02_tarjeta_producto");
            escribirLog("Tarjeta del producto capturada individualmente.");

            driver.findElement(By.linkText("Samsung galaxy s6")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("product-content")));
            escribirLog("Detalle del producto cargado y capturado.");
            capturarPantalla(sitioWeb, tarea, "03_detalle_producto");

            WebElement botonAddToCart = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(text(),'Add to cart')]")
            ));
            capturarElemento(botonAddToCart, sitioWeb, tarea, "04_boton_add_to_cart");
            botonAddToCart.click();
            escribirLog("Botón 'Add to cart' capturado y presionado.");

            wait.until(ExpectedConditions.alertIsPresent());
            driver.switchTo().alert().accept();
            escribirLog("Alerta de confirmación aceptada.");

            driver.findElement(By.id("cartur")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[contains(text(),'Place Order')]")));
            escribirLog("Carrito de compras cargado y capturado.");
            capturarPantalla(sitioWeb, tarea, "05_carrito");

            driver.findElement(By.xpath("//button[contains(text(),'Place Order')]")).click();

            wait.until(ExpectedConditions.elementToBeClickable(By.id("name")));

            driver.findElement(By.id("name")).sendKeys("Test Name");
            driver.findElement(By.id("card")).sendKeys("1234567890");
            escribirLog("Formulario rellenado con éxito.");

            driver.findElement(By.xpath("//button[contains(text(),'Purchase')]")).click();
            escribirLog("Formulario enviado.");

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("sweet-alert")));
            escribirLog("Compra finalizada con éxito y capturada.");
            capturarPantalla(sitioWeb, tarea, "06_confirmacion_compra");

            driver.findElement(By.xpath("//button[contains(text(),'OK')]")).click();

            log.write(LocalDateTime.now() + " Prueba finalizada con éxito \n");
            log.write("==========================================\n");
            log.flush();

        } catch (Exception e) {
            log.write("[ERROR] Ocurrió un fallo en la automatización: " + e.getMessage() + "\n");
            log.write("==========================================\n");
            log.flush();
            throw e;
        } finally {
            log.close();
            if (driver != null) {
                driver.quit();
                System.out.println("LOG: Navegador cerrado. Prueba finalizada.");
            }
        }
    }
}