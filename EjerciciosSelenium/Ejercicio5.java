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

public class Ejercicio5 {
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
        String tarea = "ejercicio 5";

        File carpetaLogs = new File("logs");
        if (!carpetaLogs.exists()){
            carpetaLogs.mkdir();
        }

        log = new FileWriter("logs/ejercicios2.log", true);

        try {
            log.write("\n===========================================\n");
            log.write(LocalDateTime.now() + " Inicio de prueba - Ejercicio 5\n");
            log.flush();

            driver = new ChromeDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            driver.manage().window().maximize();

            escribirLog("Inicio: Navegando a Demoblaze.");
            driver.get("https://www.demoblaze.com/");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("tbodyid")));

            driver.findElement(By.linkText("Samsung galaxy s6")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("product-content")));
            escribirLog("Detalle del Producto 1 cargado y capturado.");
            capturarPantalla(sitioWeb, tarea, "01_detalle_producto1");

            // CORRECCIÓN: Esperar visibilidad usando el tag h2 con clase name
            WebElement nombreProducto1 = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h2[@class='name']")));
            capturarElemento(nombreProducto1, sitioWeb, tarea, "02_nombre_producto1_individual");
            escribirLog("Producto agregado: " + nombreProducto1.getText());

            WebElement botonAdd1 = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(text(),'Add to cart')]")));
            botonAdd1.click();

            wait.until(ExpectedConditions.alertIsPresent());
            driver.switchTo().alert().accept();

            escribirLog("Regresando al inicio para seleccionar el segundo producto.");
            driver.get("https://www.demoblaze.com/");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("tbodyid")));

            driver.findElement(By.linkText("Nokia lumia 1520")).click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("product-content")));
            escribirLog("Detalle del Producto 2 cargado y capturado.");
            capturarPantalla(sitioWeb, tarea, "03_detalle_producto2");

            // CORRECCIÓN: Esperar visibilidad usando el tag h2 con clase name
            WebElement nombreProducto2 = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h2[@class='name']")));
            capturarElemento(nombreProducto2, sitioWeb, tarea, "04_nombre_producto2_individual");
            escribirLog("Producto agregado: " + nombreProducto2.getText());

            WebElement botonAdd2 = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[contains(text(),'Add to cart')]")));
            botonAdd2.click();

            wait.until(ExpectedConditions.alertIsPresent());
            driver.switchTo().alert().accept();

            escribirLog("Navegando al carrito para verificar los productos.");
            driver.findElement(By.id("cartur")).click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[contains(text(),'Place Order')]")));
            Thread.sleep(2000);

            escribirLog("Pantalla del carrito con ambos productos capturada.");
            capturarPantalla(sitioWeb, tarea, "05_carrito_con_ambos_productos");

            WebElement elementoTotal = driver.findElement(By.id("totalp"));
            capturarElemento(elementoTotal, sitioWeb, tarea, "06_total_precio_individual");

            String precioTotal = elementoTotal.getText();
            escribirLog("El valor total de la compra es: $" + precioTotal);
            escribirLog("Flujo de dos productos completado con éxito.");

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
                System.out.println("LOG: Navegador cerrado.");
            }
        }
    }
}