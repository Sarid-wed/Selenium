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

public class Ejercicio17 {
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
        String sitioWeb = "orange";
        String tarea = "ejercicio 17";

        File carpetaLogs = new File("logs");
        if (!carpetaLogs.exists()){
            carpetaLogs.mkdir();
        }

        log = new FileWriter("logs/ejercicios2.log", true);

        try {
            log.write("\n===========================================\n");
            log.write(LocalDateTime.now() + " Inicio de prueba - Ejercicio 17\n");
            log.flush();

            driver = new ChromeDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            driver.manage().window().maximize();

            driver.get("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
            escribirLog("Inicio: Navegando a OrangeHRM y capturando pantalla de login.");
            capturar(sitioWeb, tarea, "01_login");

            driver.findElement(By.name("username")).sendKeys("Admin");
            driver.findElement(By.name("password")).sendKeys("admin123");
            escribirLog("Credenciales de acceso ingresadas en el formulario.");
            capturar(sitioWeb, tarea, "02_datos_ingresados");

            WebElement botonLogin = driver.findElement(By.xpath("//button[@type='submit']"));
            capturarElemento(botonLogin, sitioWeb, tarea, "06_boton_login");
            escribirLog("Elemento del botón de inicio de sesión capturado individualmente.");

            botonLogin.click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h6[text()='Dashboard']")));
            escribirLog("Panel principal (Dashboard) cargado tras la autenticación.");
            capturar(sitioWeb, tarea, "03_dashboard");

            WebElement tituloDashboard = driver.findElement(By.xpath("//h6[text()='Dashboard']"));
            capturarElemento(tituloDashboard, sitioWeb, tarea, "07_titulo_dashboard");
            escribirLog("Elemento del título del Dashboard capturado individualmente.");

            WebElement menuLateral = driver.findElement(By.className("oxd-sidepanel"));
            capturarElemento(menuLateral, sitioWeb, tarea, "08_menu_lateral");
            escribirLog("Elemento del menú de navegación lateral capturado individualmente.");

            escribirLog("Captura del estado del panel de navegación guardada.");
            capturar(sitioWeb, tarea, "04_menu_lateral_visible");

            WebElement usuario = driver.findElement(By.className("oxd-userdropdown-name"));
            capturarElemento(usuario, sitioWeb, tarea, "09_usuario");
            escribirLog("Elemento del perfil de usuario capturado de forma individual.");

            escribirLog("Vista de la sección superior del perfil del usuario registrada.");
            capturar(sitioWeb, tarea, "05_usuario_visible");

            try {
                WebElement logo = driver.findElement(By.xpath("//img[contains(@alt,'client brand banner')]"));
                capturarElemento(logo, sitioWeb, tarea, "10_logo");
                escribirLog("Elemento del logo corporativo capturado individualmente.");
            } catch (Exception e) {
                escribirLog("No se encontró el logo corporativo en la interfaz.");
            }

            escribirLog("Flujo de validación en OrangeHRM completado con éxito.");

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
                Thread.sleep(2000);
                driver.quit();
                System.out.println("LOG: Navegador cerrado de forma segura.");
            }
        }
    }
}