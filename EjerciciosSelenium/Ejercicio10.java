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

public class Ejercicio10 {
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
        String tarea = "ejercicio 10";

        String nombreUsuario = "Isabella Dev";
        String correoUsuario = "isabella.dev@test.com";

        File carpetaLogs = new File("logs");
        if (!carpetaLogs.exists()){
            carpetaLogs.mkdir();
        }

        log = new FileWriter("logs/ejercicios2.log", true);

        try {
            log.write("\n===========================================\n");
            log.write(LocalDateTime.now() + " Inicio de prueba - Ejercicio 10\n");
            log.flush();

            driver = new ChromeDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            driver.manage().window().maximize();

            driver.get("https://automationexercise.com/login");

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("signup-form")));
            escribirLog("Inicio: Navegando a la sección de Login y Registro de Automation Exercise.");
            capturarPantalla(sitioWeb, tarea, "01_pagina_inicio_registro");

            WebElement campoNombre = driver.findElement(By.xpath("//div[@class='signup-form']//input[@name='name']"));
            capturarElemento(campoNombre, sitioWeb, tarea, "02_campo_nombre_individual");
            escribirLog("Campo Nombre de registro identificado y capturado.");

            WebElement campoCorreo = driver.findElement(By.xpath("//div[@class='signup-form']//input[@name='email']"));
            capturarElemento(campoCorreo, sitioWeb, tarea, "03_campo_correo_individual");
            escribirLog("Campo Correo de registro identificado y capturado.");

            WebElement botonSignup = driver.findElement(By.xpath("//div[@class='signup-form']//button[@type='submit']"));
            capturarElemento(botonSignup, sitioWeb, tarea, "04_boton_signup_individual");
            escribirLog("Botón Signup identificado y capturado.");

            campoNombre.sendKeys(nombreUsuario);
            campoCorreo.sendKeys(correoUsuario);
            escribirLog("Datos principales usados para el inicio del registro - Nombre: " + nombreUsuario + ", Correo: " + correoUsuario);

            escribirLog("Captura del bloque de datos iniciales completada.");
            capturarPantalla(sitioWeb, tarea, "05_datos_ingresados_formulario_inicial");

            botonSignup.click();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("id_gender2")));
            escribirLog("Formulario detallado de registro cargado y capturado en pantalla completa.");
            capturarPantalla(sitioWeb, tarea, "06_formulario_registro_completo");

            escribirLog("Proceso inicial de registro de usuario validado con éxito.");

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