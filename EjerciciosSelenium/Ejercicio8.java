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
import java.util.List;

public class Ejercicio8 {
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
        String tarea = "ejercicio 8";

        File carpetaLogs = new File("logs");
        if (!carpetaLogs.exists()){
            carpetaLogs.mkdir();
        }

        log = new FileWriter("logs/ejercicios2.log", true);

        try {
            log.write("\n===========================================\n");
            log.write(LocalDateTime.now() + " Inicio de prueba - Ejercicio 8\n");
            log.flush();

            driver = new ChromeDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            driver.manage().window().maximize();

            driver.get("https://www.demoblaze.com/");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("tbodyid")));
            escribirLog("Inicio: Navegando a Demoblaze y capturando pantalla de inicio.");
            capturarPantalla(sitioWeb, tarea, "01_pagina_inicial");

            WebElement categoriaLaptops = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(text(),'Laptops')]")));
            capturarElemento(categoriaLaptops, sitioWeb, tarea, "02_enlace_categoria_individual");
            escribirLog("Enlace de la categoría 'Laptops' identificado y capturado.");

            categoriaLaptops.click();
            escribirLog("Categoría seleccionada: Laptops.");

            Thread.sleep(2000);

            escribirLog("Pantalla de la categoría seleccionada guardada.");
            capturarPantalla(sitioWeb, tarea, "03_categoria_seleccionada_completa");

            List<WebElement> productosVisibles = driver.findElements(By.xpath("//div[@id='tbodyid']/div"));
            escribirLog("Cantidad de productos visibles: " + productosVisibles.size());

            if (productosVisibles.size() > 0) {
                WebElement primeraTarjeta = productosVisibles.get(0);
                capturarElemento(primeraTarjeta, sitioWeb, tarea, "04_tarjeta_producto_individual");
                escribirLog("Primera tarjeta de producto de la categoría filtrada capturada individualmente.");
            }

            escribirLog("Pantalla final de productos mostrados capturada en su contexto.");
            capturarPantalla(sitioWeb, tarea, "05_productos_mostrados_contexto");

            escribirLog("Flujo de filtrado por categoría finalizado con éxito.");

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
                System.out.println("LOG: Navegador cerrado de forma segura.");
            }
        }
    }
}