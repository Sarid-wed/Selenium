package Ejercicios2;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.io.FileHandler;

import java.io.File;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Ejercicio18 {
    static WebDriver driver;
    static FileWriter log;

    public static void escribirLog(String mensaje) throws Exception {
        String hora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        log.write("[" + hora + "] " + mensaje + "\n");
        log.flush();
        System.out.println("[" + hora + "] " + mensaje);
    }

    public static void capturar(String sitio, String subTarea, String nombre) throws Exception {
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

    public static void registrar(String seccion) throws Exception {
        String hora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        log.write("\n[" + hora + "] " + seccion + "\n");
        log.write("URL: " + driver.getCurrentUrl() + "\n");
        log.flush();
        System.out.println("\n[" + hora + "] " + seccion);
        System.out.println("URL: " + driver.getCurrentUrl());
    }

    public static void main(String[] args) throws Exception {
        String sitioWeb = "wikipedia";
        String tarea = "ejercicio 18";

        File carpetaLogs = new File("logs");
        if (!carpetaLogs.exists()){
            carpetaLogs.mkdir();
        }

        log = new FileWriter("logs/ejercicios2.log", true);

        try {
            log.write("\n===========================================\n");
            log.write(LocalDateTime.now() + " Inicio de prueba - Ejercicio 18\n");
            log.flush();

            driver = new ChromeDriver();
            driver.manage().window().maximize();

            driver.get("https://es.wikipedia.org");
            Thread.sleep(2000);

            registrar("Inicio Wikipedia");
            capturar(sitioWeb, tarea, "01_inicio");

            WebElement logo = driver.findElement(By.className("mw-logo"));
            capturarElemento(logo, sitioWeb, tarea, "06_logo");

            driver.get("https://es.wikipedia.org/wiki/Java_(lenguaje_de_programación)");
            Thread.sleep(2000);

            registrar("Java");
            capturar(sitioWeb, tarea, "02_java");

            WebElement tituloJava = driver.findElement(By.id("firstHeading"));
            capturarElemento(tituloJava, sitioWeb, tarea, "07_titulo_java");

            driver.get("https://es.wikipedia.org/wiki/Selenium");
            Thread.sleep(2000);

            registrar("Selenium");
            capturar(sitioWeb, tarea, "03_selenium");

            WebElement tituloSelenium = driver.findElement(By.id("firstHeading"));
            capturarElemento(tituloSelenium, sitioWeb, tarea, "08_titulo_selenium");

            driver.get("https://es.wikipedia.org/wiki/Automatización");
            Thread.sleep(2000);

            registrar("Automatización");
            capturar(sitioWeb, tarea, "04_automatizacion");

            WebElement parrafo = driver.findElement(By.xpath("//p"));
            capturarElemento(parrafo, sitioWeb, tarea, "09_primer_parrafo");

            driver.get("https://es.wikipedia.org/wiki/Programación_orientada_a_objetos");
            Thread.sleep(2000);

            registrar("Programación Orientada a Objetos");
            capturar(sitioWeb, tarea, "05_poo");

            WebElement contenido = driver.findElement(By.id("firstHeading"));
            capturarElemento(contenido, sitioWeb, tarea, "10_titulo_poo");

            escribirLog("Recorrido finalizado correctamente.");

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
                Thread.sleep(3000);
                driver.quit();
                System.out.println("LOG: Navegador cerrado de forma segura.");
            }
        }
    }
}