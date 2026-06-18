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

public class Ejercicio2 {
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
        String sitioWeb = "automation";
        String tarea = "ejercicio 2";
        String productoABuscar = "dress";

        File carpetaLogs = new File("logs");
        if (!carpetaLogs.exists()){
            carpetaLogs.mkdir();
        }

        log = new FileWriter("logs/ejercicios2.log", true);

        try {
            log.write("\n===========================================\n");
            log.write(LocalDateTime.now() + " Inicio de prueba - Ejercicio 2\n");
            log.flush();

            driver = new ChromeDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            driver.manage().window().maximize();

            escribirLog("Iniciando prueba: Navegando a Automation Exercise.");
            driver.get("https://automationexercise.com");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body")));

            escribirLog("Navegando de forma directa a la sección de productos.");
            driver.get("https://automationexercise.com/products");

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("features_items")));
            escribirLog("Sección 'Products' cargada y capturada con éxito.");
            capturarPantalla(sitioWeb, tarea, "01_seccion_productos");

            WebElement campoBusqueda = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("search_product")));
            capturarElemento(campoBusqueda, sitioWeb, tarea, "02_campo_busqueda");
            escribirLog("Campo de búsqueda identificado y capturado individualmente.");

            WebElement botonBuscar = driver.findElement(By.id("submit_search"));
            capturarElemento(botonBuscar, sitioWeb, tarea, "03_boton_buscar");
            escribirLog("Botón de búsqueda identificado y capturado individualmente.");

            campoBusqueda.sendKeys(productoABuscar);
            escribirLog("Búsqueda realizada: Texto ingresado '" + productoABuscar + "'.");
            botonBuscar.click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("title")));
            capturarPantalla(sitioWeb, tarea, "04_resultado_busqueda");

            List<WebElement> productosEncontrados = driver.findElements(By.xpath("//div[@class='single-products']"));

            if (productosEncontrados.size() > 0) {
                escribirLog("Resultados encontrados. Se detectaron " + productosEncontrados.size() + " productos.");

                WebElement tarjetaIndividual = productosEncontrados.get(0);
                capturarElemento(tarjetaIndividual, sitioWeb, tarea, "05_tarjeta_producto_individual");
                escribirLog("Primera tarjeta de producto capturada individualmente.");

                escribirLog("Pantalla del producto encontrado en los resultados guardada.");
                capturarPantalla(sitioWeb, tarea, "06_producto_encontrado_contexto");
            } else {
                escribirLog("Alerta: No se encontraron productos para la búsqueda: " + productoABuscar);
                escribirLog("Omitiendo capturas individuales.");
            }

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
                System.out.println("LOG: Navegador cerrado correctamente. Fin del ejercicio.");
            }
        }
    }
}