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

public class Ejercicio9 {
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
        String tarea = "ejercicio 9";

        File carpetaLogs = new File("logs");
        if (!carpetaLogs.exists()){
            carpetaLogs.mkdir();
        }

        log = new FileWriter("logs/ejercicios2.log", true);

        try {
            log.write("\n===========================================\n");
            log.write(LocalDateTime.now() + " Inicio de prueba - Ejercicio 9\n");
            log.flush();

            driver = new ChromeDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            driver.manage().window().maximize();

            driver.get("https://automationexercise.com/products");

            WebElement contenedorProductos = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("features_items")));
            escribirLog("Inicio: Navegando a la sección de productos y capturando pantalla completa.");
            capturarPantalla(sitioWeb, tarea, "01_pantalla_completa_productos");

            List<WebElement> tarjetasProductos = driver.findElements(By.xpath("//div[@class='single-products']"));
            escribirLog("Cantidad de productos detectados: " + tarjetasProductos.size());

            if (tarjetasProductos.size() >= 3) {
                capturarElemento(tarjetasProductos.get(0), sitioWeb, tarea, "02_tarjeta_individual_1");
                capturarElemento(tarjetasProductos.get(1), sitioWeb, tarea, "03_tarjeta_individual_2");
                capturarElemento(tarjetasProductos.get(2), sitioWeb, tarea, "04_tarjeta_individual_3");
                escribirLog("Tres tarjetas de productos individuales capturadas con éxito.");

                WebElement primeraTarjeta = tarjetasProductos.get(0);

                WebElement precioProducto = primeraTarjeta.findElement(By.xpath(".//h2"));
                capturarElemento(precioProducto, sitioWeb, tarea, "05_precio_producto_individual");
                escribirLog("Elemento del precio capturado individualmente.");

                WebElement nombreProducto = primeraTarjeta.findElement(By.xpath(".//p"));
                capturarElemento(nombreProducto, sitioWeb, tarea, "06_nombre_producto_individual");
                escribirLog("Elemento del nombre capturado individualmente.");

                WebElement imagenProducto = primeraTarjeta.findElement(By.xpath(".//img"));
                capturarElemento(imagenProducto, sitioWeb, tarea, "07_imagen_producto_individual");
                escribirLog("Elemento de la imagen capturado individualmente.");
            } else {
                escribirLog("Alerta: No se encontraron suficientes productos para realizar las capturas individuales.");
            }

            escribirLog("Validación de productos visibles finalizada con éxito.");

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