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

public class Ejercicio6 {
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
        String tarea = "ejercicio 6";

        File carpetaLogs = new File("logs");
        if (!carpetaLogs.exists()){
            carpetaLogs.mkdir();
        }

        log = new FileWriter("logs/ejercicios2.log", true);

        try {
            log.write("\n===========================================\n");
            log.write(LocalDateTime.now() + " Inicio de prueba - Ejercicio 6\n");
            log.flush();

            driver = new ChromeDriver();
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            driver.manage().window().maximize();

            escribirLog("Iniciando prueba: Navegando a la sección Contact Us de Automation Exercise.");
            driver.get("https://automationexercise.com/contact_us");

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("contact-us-form")));
            escribirLog("Página de contacto cargada y capturada con éxito.");
            capturarPantalla(sitioWeb, tarea, "01_pagina_de_contacto_vacia");

            WebElement campoNombre = driver.findElement(By.name("name"));
            capturarElemento(campoNombre, sitioWeb, tarea, "02_campo_nombre_individual");

            WebElement campoEmail = driver.findElement(By.name("email"));
            capturarElemento(campoEmail, sitioWeb, tarea, "03_campo_email_individual");

            WebElement campoAsunto = driver.findElement(By.name("subject"));
            capturarElemento(campoAsunto, sitioWeb, tarea, "04_campo_asunto_individual");

            WebElement campoMensaje = driver.findElement(By.id("message"));
            capturarElemento(campoMensaje, sitioWeb, tarea, "05_campo_mensaje_individual");

            WebElement botonEnviar = driver.findElement(By.name("submit"));
            capturarElemento(botonEnviar, sitioWeb, tarea, "06_boton_enviar_individual");
            escribirLog("Los 5 elementos de la interfaz fueron capturados de forma individual.");

            campoNombre.sendKeys("Isabella Test");
            escribirLog("Campo Nombre diligenciado.");

            campoEmail.sendKeys("isabella@test.com");
            escribirLog("Campo Email diligenciado.");

            campoAsunto.sendKeys("Soporte Técnico");
            escribirLog("Campo Asunto diligenciado.");

            campoMensaje.sendKeys("Esta es una prueba automatizada para el formulario de contacto.");
            escribirLog("Campo Mensaje diligenciado.");

            escribirLog("Captura del formulario lleno guardada correctamente.");
            capturarPantalla(sitioWeb, tarea, "07_formulario_lleno_completo");

            botonEnviar.click();

            wait.until(ExpectedConditions.alertIsPresent());
            driver.switchTo().alert().accept();
            escribirLog("Alerta de confirmación del navegador aceptada.");

            WebElement mensajeExito = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.className("status")
            ));

            escribirLog("Mensaje de éxito detectado en pantalla: " + mensajeExito.getText());
            capturarPantalla(sitioWeb, tarea, "08_mensaje_final_completo");

            escribirLog("Flujo del formulario de contacto finalizado con éxito.");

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