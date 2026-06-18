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

public class Ejercicio16 {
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

    public static void main(String[] args) throws Exception {
        String sitioWeb = "wikipedia";
        String tarea = "ejercicio 16";

        File carpetaLogs = new File("logs");
        if (!carpetaLogs.exists()){
            carpetaLogs.mkdir();
        }

        log = new FileWriter("logs/ejercicios2.log", true);

        try {
            log.write("\n===========================================\n");
            log.write(LocalDateTime.now() + " Inicio de prueba - Ejercicio 16\n");
            log.flush();

            driver = new ChromeDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            driver.manage().window().maximize();

            driver.get("https://es.wikipedia.org");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("search")));
            escribirLog("Inicio: Navegando a Wikipedia y capturando inicio.");
            capturar(sitioWeb, tarea, "01_wikipedia_inicio");

            String tema = "Java";
            driver.findElement(By.name("search")).sendKeys(tema);
            escribirLog("Término de búsqueda '" + tema + "' ingresado.");
            capturar(sitioWeb, tarea, "02_busqueda");

            driver.findElement(By.name("search")).sendKeys(Keys.ENTER);

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("firstHeading")));
            escribirLog("Artículo de Wikipedia cargado y capturado.");
            capturar(sitioWeb, tarea, "03_articulo");

            WebElement titulo = driver.findElement(By.id("firstHeading"));
            capturarElemento(titulo, sitioWeb, tarea, "04_titulo");
            escribirLog("Elemento del título capturado individualmente.");

            WebElement primerParrafo = driver.findElement(By.xpath("(//div[@id='mw-content-text']//p[normalize-space()])[1]"));
            capturarElemento(primerParrafo, sitioWeb, tarea, "05_primer_parrafo");
            escribirLog("Primer párrafo del artículo capturado individualmente.");

            try {
                WebElement tabla = driver.findElement(By.className("infobox"));
                capturarElemento(tabla, sitioWeb, tarea, "06_tabla_lateral");
                escribirLog("Tabla lateral (infobox) capturada de forma individual.");
            } catch (Exception e) {
                escribirLog("El artículo no tiene tabla lateral.");
            }

            escribirLog("Tema consultado: " + tema);
            escribirLog("Título obtenido: " + titulo.getText());
            escribirLog("Flujo de consulta en Wikipedia finalizado con éxito.");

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