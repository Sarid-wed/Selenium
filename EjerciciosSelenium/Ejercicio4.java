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

public class Ejercicio4 {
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
        String sitioWeb = "wikipedia";
        String tarea = "ejercicio 4";
        String palabraABuscar = "Selenium";

        File carpetaLogs = new File("logs");
        if (!carpetaLogs.exists()){
            carpetaLogs.mkdir();
        }

        log = new FileWriter("logs/ejercicios2.log", true);

        try {
            log.write("\n===========================================\n");
            log.write(LocalDateTime.now() + " Inicio de prueba - Ejercicio 4\n");
            log.flush();

            driver = new ChromeDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            driver.manage().window().maximize();

            driver.get("https://es.wikipedia.org/wiki/Wikipedia:Portada");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("content")));
            escribirLog("URL cargada correctamente: " + driver.getCurrentUrl());
            capturarPantalla(sitioWeb, tarea, "01_pagina_principal");

            WebElement barraBusqueda = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("search")));
            capturarElemento(barraBusqueda, sitioWeb, tarea, "02_barra_busqueda_individual");
            escribirLog("Barra de búsqueda identificada y capturada de forma individual.");

            WebElement botonBuscar = driver.findElement(By.className("cdx-search-input__end-button"));
            capturarElemento(botonBuscar, sitioWeb, tarea, "03_boton_busqueda_individual");
            escribirLog("Botón de búsqueda identificado y capturado de forma individual.");

            barraBusqueda.sendKeys(palabraABuscar);
            escribirLog("Palabra buscada en la interfaz: '" + palabraABuscar + "'");
            botonBuscar.click();

            WebElement tituloArticulo = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("firstHeading")));
            escribirLog("Página de resultados cargada por completo.");
            capturarPantalla(sitioWeb, tarea, "04_resultado_busqueda_completo");

            capturarElemento(tituloArticulo, sitioWeb, tarea, "05_titulo_articulo_individual");
            escribirLog("Título del artículo capturado de forma individual.");

            capturarPantalla(sitioWeb, tarea, "06_pantalla_titulo_contexto");

            String textoResultado = tituloArticulo.getText();
            escribirLog("Resultado encontrado de forma exitosa en Wikipedia: " + textoResultado);
            escribirLog("Flujo de consulta finalizado correctamente.");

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