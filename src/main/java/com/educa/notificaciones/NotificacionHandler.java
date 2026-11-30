package com.educa.notificaciones;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class NotificacionHandler implements RequestHandler<SQSEvent, String> {

    @Override
    public String handleRequest(SQSEvent evento, Context contexto) {
        LambdaLogger log = contexto.getLogger();
        int procesados = 0;

        for (SQSEvent.SQSMessage mensaje : evento.getRecords()) {
            String cuerpo = mensaje.getBody();

            if (cuerpo == null || cuerpo.isBlank()) {
                log.log("Mensaje vacio ignorado. messageId=" + mensaje.getMessageId());
                continue;
            }

            String prestamo = campo(cuerpo, "prestamoId");
            String usuario = campo(cuerpo, "usuarioId");
            String fecha = campo(cuerpo, "fechaDevolucionEstimada");

            log.log("NOTIFICACION: el prestamo " + prestamo + " del usuario " + usuario
                    + " vence el " + fecha + ". Se enviaria un aviso por correo.");
            procesados++;
        }

        return "Mensajes procesados: " + procesados;
    }

    // Extrae el valor de un campo de un JSON simple, sin librerías externas
    private static String campo(String json, String nombre) {
        Matcher m = Pattern.compile("\"" + nombre + "\"\\s*:\\s*\"?([^\",}]*)\"?").matcher(json);
        return m.find() ? m.group(1) : "desconocido";
    }
}