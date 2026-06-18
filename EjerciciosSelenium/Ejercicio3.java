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

public class Ejercicio3 {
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
        String sitioWeb = "orange";
        String tarea = "ejercicio 3";

        File carpetaLogs = new File("logs");
        if (!carpetaLogs.exists()){
            carpetaLogs.mkdir();
        }

        log = new FileWriter("logs/ejercicios2.log", true);

        try {
            log.write("\n===========================================\n");
            log.write(LocalDateTime.now() + " Inicio de prueba - Ejercicio 3\n");
            log.flush();

            driver = new ChromeDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            driver.manage().window().maximize();

            driver.get("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("orangehrm-login-slot")));
            escribirLog("Inicio: Navegando a la página de login de OrangeHRM y capturando inicio.");
            capturarPantalla(sitioWeb, tarea, "01_pantalla_inicial_login");

            WebElement campoUsuario = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));
            capturarElemento(campoUsuario, sitioWeb, tarea, "02_campo_usuario_vacio");

            WebElement campoContrasena = driver.findElement(By.name("password"));
            capturarElemento(campoContrasena, sitioWeb, tarea, "03_campo_contrasena_vacio");

            WebElement botonLogin = driver.findElement(By.xpath("//button[@type='submit']"));
            capturarElemento(botonLogin, sitioWeb, tarea, "04_boton_login");
            escribirLog("Elementos de interfaz (inputs y botón) identificados y capturados individualmente.");

            campoUsuario.sendKeys("UsuarioInvalido");
            campoContrasena.sendKeys("ClaveErronea123");
            escribirLog("Credenciales inválidas ingresadas en el formulario.");
            capturarPantalla(sitioWeb, tarea, "05_formulario_diligenciado");

            botonLogin.click();

            WebElement mensajeError = wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("oxd-alert")));
            capturarElemento(mensajeError, sitioWeb, tarea, "06_mensaje_error_individual");

            capturarPantalla(sitioWeb, tarea, "07_pantalla_error_completa");

            String textoError = mensajeError.getText().replace("\n", " - ");
            escribirLog("Error mostrado en la interfaz: " + textoError);
            escribirLog("Flujo de validación de error completado con éxito.");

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