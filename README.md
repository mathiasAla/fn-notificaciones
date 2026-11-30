# fn-notificaciones

Función serverless (AWS Lambda, Java 17) de la Biblioteca Digital EDUCA+.
Consume los avisos de préstamo desde una cola SQS y registra la notificación.

## Flujo
`ms-prestamos` -> cola SQS `educa-prestamos-avisos` -> Lambda `fn-notificaciones` -> CloudWatch Logs

## Requisitos
- JDK 17 o superior y Maven 3.9

## Compilar
```bash
mvn clean package
```
Genera `target/fn-notificaciones-1.0.0.jar`, con las dependencias incluidas.

## Despliegue (consola de AWS)
1. Crear una cola SQS estándar llamada `educa-prestamos-avisos`.
2. Crear una función Lambda: runtime Java 17, rol existente `LabRole`.
3. Subir `target/fn-notificaciones-1.0.0.jar`.
4. Handler: `com.educa.notificaciones.NotificacionHandler::handleRequest`
5. Configuración general: memoria 512 MB, timeout 15 segundos.
6. Agregar un disparador SQS con la cola `educa-prestamos-avisos` y tamaño de lote 1.

## Prueba
Enviar un mensaje a la cola desde la consola de SQS (Enviar y recibir mensajes):
```json
{"prestamoId":1,"usuarioId":1,"libroId":3,"fechaDevolucionEstimada":"2026-12-13"}
```
En CloudWatch Logs de la función debe aparecer la línea que empieza con `NOTIFICACION:`.
También se puede probar con `events/sqs-evento-ejemplo.json` desde la pestaña Test de Lambda.