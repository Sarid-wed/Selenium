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

public class Ejercicio12 {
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

    public static void main(String[] args) throws Exception {
        String sitioWeb = "demo";
        String tarea = "ejercicio 12";

        File carpetaLogs = new File("logs");
        if (!carpetaLogs.exists()){
            carpetaLogs.mkdir();
        }

        log = new FileWriter("logs/ejercicios2.log", true);

        try {
            log.write("\n===========================================\n");
            log.write(LocalDateTime.now() + " Inicio de prueba - Ejercicio 12\n");
            log.flush();

            driver = new ChromeDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            driver.manage().window().maximize();

            driver.get("https://www.demoblaze.com");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body")));
            escribirLog("Inicio: Navegando a Demoblaze y capturando pantalla de inicio.");
            capturar(sitioWeb, tarea, "01_home");

            WebElement producto = wait.until(ExpectedConditions.elementToBeClickable(By.partialLinkText("Samsung")));
            producto.click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.linkText("Add to cart")));
            escribirLog("Detalle del producto cargado y capturado.");
            capturar(sitioWeb, tarea, "02_producto");

            driver.findElement(By.linkText("Add to cart")).click();

            Alert alerta = wait.until(ExpectedConditions.alertIsPresent());
            escribirLog("Alerta: " + alerta.getText());
            alerta.accept();

            escribirLog("Producto agregado al carrito de forma exitosa.");
            capturar(sitioWeb, tarea, "03_producto_agregado");

            driver.findElement(By.id("cartur")).click();
            wait.until(ExpectedConditions.urlContains("cart"));
            escribirLog("Sección del carrito cargada.");
            capturar(sitioWeb, tarea, "04_carrito");

            driver.findElement(By.xpath("//button[text()='Place Order']")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("orderModal")));
            escribirLog("Modal del formulario de compra abierto.");
            capturar(sitioWeb, tarea, "05_formulario");

            driver.findElement(By.id("name")).sendKeys("Isabella");
            escribirLog("Datos parciales ingresados en el formulario.");
            capturar(sitioWeb, tarea, "06_datos_incompletos");

            driver.findElement(By.xpath("//button[text()='Purchase']")).click();

            Alert alertaError = wait.until(ExpectedConditions.alertIsPresent());
            String mensaje = alertaError.getText();
            escribirLog("Validación mostrada por el sistema: " + mensaje);
            alertaError.accept();

            escribirLog("Alerta de validación de campos obligatorios capturada.");
            capturar(sitioWeb, tarea, "07_alerta_validacion");

            escribirLog("Flujo de validación de datos incompletos finalizado con éxito.");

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