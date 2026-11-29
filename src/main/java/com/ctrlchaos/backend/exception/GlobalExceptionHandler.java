package com.ctrlchaos.backend.exception;

import java.util.Map;
import java.util.LinkedHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> manejarEstado(
            ResponseStatusException ex) {

        Integer estado = ex.getStatusCode().value();

        String mensaje = ex.getReason() != null
                ? ex.getReason()
                : "Error en la solicitud";

        return ResponseEntity.status(estado)
                .body(crearRespuesta(estado, mensaje));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> manejarValidacion(
            MethodArgumentNotValidException ex) {

        Map<String, String> errores = new LinkedHashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errores.putIfAbsent(
                        error.getField(),
                        error.getDefaultMessage()
                ));

        Map<String, Object> respuesta = crearRespuesta(
                400,
                "Los datos ingresados no son validos"
        );

        respuesta.put("errores", errores);

        return ResponseEntity.badRequest().body(respuesta);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> manejarIntegridad(
            DataIntegrityViolationException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(crearRespuesta(
                        409,
                        "La operacion incumple una restriccion "
                                + "de la base de datos"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> manejarJson(
            HttpMessageNotReadableException ex) {

        return ResponseEntity.badRequest()
                .body(crearRespuesta(
                        400,
                        "El formato de los datos no es valido"));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> manejarParametro(
            MethodArgumentTypeMismatchException ex) {

        return ResponseEntity.badRequest()
                .body(crearRespuesta(
                        400,
                        "Parametro invalido: " + ex.getName()));
    }

    private Map<String, Object> crearRespuesta(
            Integer estado, String mensaje) {

        Map<String, Object> respuesta = new LinkedHashMap<>();

        respuesta.put("status", estado);
        respuesta.put("message", mensaje);

        return respuesta;
    }
}