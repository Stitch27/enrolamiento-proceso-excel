package com.fincomun.service;

import java.io.File;
import java.util.List;
import java.util.HashMap;
import java.util.Objects;
import org.json.JSONObject;
import java.util.LinkedHashMap;
import java.time.LocalDateTime;
import java.io.FileInputStream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import java.time.format.DateTimeFormatter;
import org.springframework.http.HttpStatus;
import com.fincomun.model.GenerarExcelModel;
import org.springframework.http.HttpHeaders;
import com.fincomun.model.DatosBitacoraModel;
import javax.servlet.http.HttpServletRequest;
import com.fincomun.component.ExcelComponent;
import org.springframework.stereotype.Service;
import org.springframework.http.ResponseEntity;
import com.fincomun.utilities.ValidacionesUtilities;
import com.fincomun.component.ProcedimientosComponent;
import org.springframework.core.io.InputStreamResource;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@Service
public class ExcelService {

    @Autowired
    private ExcelComponent componente;

    @Autowired
    private ProcedimientosComponent procedimientos;

    public ResponseEntity<Object> generar_excel(GenerarExcelModel peticion, HttpServletRequest solicitud) {

        HashMap<String, Object> resultado = new LinkedHashMap<>();
        HashMap<String, Object> respuesta = new LinkedHashMap<>();

        if (Objects.isNull(peticion)) {

            resultado.put("codigo", "101");
            resultado.put("descripcion", "Petición vacía.");
            respuesta.put("resultado", resultado);

            log.info("RESULTADO");
            log.info("");
            log.info(new JSONObject(respuesta).toString());
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");

            return new ResponseEntity(respuesta, HttpStatus.BAD_REQUEST);

        }

        log.info("DATOS DE LA PETICION");
        log.info("");
        log.info("");
        log.info("FECHA DE CONSULTA: " + peticion.getFecha_consulta());
        log.info("TIPO DE ARCHIVO: " + peticion.getTipo_archivo());
        log.info("");
        log.info("");

        if (Objects.isNull(peticion.getFecha_consulta()) || peticion.getFecha_consulta().trim().isEmpty()) {

            resultado.put("codigo", "102");
            resultado.put("descripcion", "Ingresar la fecha de consulta.");
            respuesta.put("resultado", resultado);

            log.info("RESULTADO");
            log.info("");
            log.info(new JSONObject(respuesta).toString());
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");

            return new ResponseEntity(respuesta, HttpStatus.BAD_REQUEST);

        }

        if (Objects.isNull(peticion.getTipo_archivo()) || peticion.getTipo_archivo().trim().isEmpty()) {

            resultado.put("codigo", "103");
            resultado.put("descripcion", "Ingresar el tipo de archivo a generar.");
            respuesta.put("resultado", resultado);

            log.info("RESULTADO");
            log.info("");
            log.info(new JSONObject(respuesta).toString());
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");

            return new ResponseEntity(respuesta, HttpStatus.BAD_REQUEST);

        }

        if (!ValidacionesUtilities.validar_fecha(peticion.getFecha_consulta().trim())) {

            resultado.put("codigo", "104");
            resultado.put("descripcion", "El formato de la fecha de consulta no es el correcto, intente nuevamente con otro diferente por favor.");
            respuesta.put("resultado", resultado);

            log.info("RESULTADO");
            log.info("");
            log.info(new JSONObject(respuesta).toString());
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");

            return new ResponseEntity(respuesta, HttpStatus.BAD_REQUEST);

        }

        if (!ValidacionesUtilities.validar_entero_positivo(peticion.getTipo_archivo().trim())) {

            resultado.put("codigo", "105");
            resultado.put("descripcion", "El valor del campo tipo de archivo debe ser numérico.");
            respuesta.put("resultado", resultado);

            log.info("RESULTADO");
            log.info("");
            log.info(new JSONObject(respuesta).toString());
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");

            return new ResponseEntity(respuesta, HttpStatus.BAD_REQUEST);

        }

        Integer tipo_archivo = Integer.valueOf(peticion.getTipo_archivo().trim());

        if (tipo_archivo != 1 && tipo_archivo != 2) {

            resultado.put("codigo", "106");
            resultado.put("descripcion", "El valor del campo tipo de archivo debe ser 1 o 2.");
            respuesta.put("resultado", resultado);

            log.info("RESULTADO");
            log.info("");
            log.info(new JSONObject(respuesta).toString());
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");

            return new ResponseEntity(respuesta, HttpStatus.BAD_REQUEST);

        }

        List<DatosBitacoraModel> resultados = procedimientos.registros_fecha(peticion.getFecha_consulta().trim());

        if (Objects.isNull(resultados)) {

            resultado.put("codigo", "107");
            resultado.put("descripcion", "No fue posible consultar los registros de los clientes.");
            respuesta.put("resultado", resultado);

            log.info("RESULTADO");
            log.info("");
            log.info(new JSONObject(respuesta).toString());
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");

            return new ResponseEntity(respuesta, HttpStatus.CONFLICT);

        }

        if (resultados.isEmpty()) {

            resultado.put("codigo", "108");
            resultado.put("descripcion", "No se encontraron coincidencias en la búsqueda.");
            respuesta.put("resultado", resultado);

            log.info("RESULTADO");
            log.info("");
            log.info(new JSONObject(respuesta).toString());
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");

            return new ResponseEntity(respuesta, HttpStatus.OK);

        }

        String nombre_archivo = obtener_nombre_archivo(tipo_archivo);

        componente.excel_asrincono(resultados, nombre_archivo, tipo_archivo);

        resultado.put("codigo", "100");
        resultado.put("descripcion", "Petición realizada con éxito.");
        respuesta.put("resultado", resultado);
        respuesta.put("nombre_archivo", nombre_archivo);
        respuesta.put("descarga", obtener_direccion_descarga(solicitud, nombre_archivo));

        log.info("RESULTADO");
        log.info("");
        log.info(new JSONObject(respuesta).toString());
        log.info("");
        log.info("");
        log.info("");
        log.info("");
        log.info("");
        log.info("");

        return new ResponseEntity(respuesta, HttpStatus.OK);

    }

    public ResponseEntity<Object> validar_excel(String nombre_archivo) {

        HashMap<String, Object> resultado = new LinkedHashMap<>();
        HashMap<String, Object> respuesta = new LinkedHashMap<>();

        if (Objects.isNull(nombre_archivo) || nombre_archivo.trim().isEmpty()) {

            resultado.put("codigo", "101");
            resultado.put("descripcion", "Ingresar el nombre del archivo.");
            respuesta.put("resultado", resultado);

            log.info("RESULTADO");
            log.info("");
            log.info(new JSONObject(respuesta).toString());
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");

            return new ResponseEntity(respuesta, HttpStatus.CONFLICT);

        } else {

            log.info("ARCHIVO");
            log.info(nombre_archivo);
            log.info("");
            log.info("");

        }

        File archivo_temporal = componente.obtener_archivo(nombre_archivo.replace(".xlsx", ".tmp"));
        File archivo_final = componente.obtener_archivo(nombre_archivo);

        if (archivo_temporal.exists()) {

            resultado.put("codigo", "102");
            resultado.put("descripcion", "El archivo se está generando, espere un momento por favor.");
            respuesta.put("resultado", resultado);

            log.info("RESULTADO");
            log.info("");
            log.info(new JSONObject(respuesta).toString());
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");

            return new ResponseEntity(respuesta, HttpStatus.OK);

        } else if (archivo_final.exists()) {

            resultado.put("codigo", "100");
            resultado.put("descripcion", "El archivo está listo para descargarse.");
            respuesta.put("resultado", resultado);

            log.info("RESULTADO");
            log.info("");
            log.info(new JSONObject(respuesta).toString());
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");

            return new ResponseEntity(respuesta, HttpStatus.OK);

        } else {

            resultado.put("codigo", "103");
            resultado.put("descripcion", "El archivo no es válido.");
            respuesta.put("resultado", resultado);

            log.info("RESULTADO");
            log.info("");
            log.info(new JSONObject(respuesta).toString());
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");

            return new ResponseEntity(respuesta, HttpStatus.NOT_FOUND);

        }

    }

    public ResponseEntity<Object> descargar_excel(String nombre_archivo) {

        HashMap<String, Object> resultado = new LinkedHashMap<>();
        HashMap<String, Object> respuesta = new LinkedHashMap<>();

        if (Objects.isNull(nombre_archivo) || nombre_archivo.trim().isEmpty()) {

            resultado.put("codigo", "101");
            resultado.put("descripcion", "Ingresar el nombre del archivo.");
            respuesta.put("resultado", resultado);

            log.info("RESULTADO");
            log.info("");
            log.info(new JSONObject(respuesta).toString());
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");

            return new ResponseEntity(respuesta, HttpStatus.CONFLICT);

        } else {

            log.info("ARCHIVO");
            log.info(nombre_archivo);
            log.info("");
            log.info("");

        }

        File archivo = componente.obtener_archivo(nombre_archivo);

        try {

            InputStreamResource recurso = new InputStreamResource(new FileInputStream(archivo));

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombre_archivo + "\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(recurso);

        } catch (Exception e) {

            log.error("");
            log.error("EXCEPCION");
            log.error(e.getMessage());
            log.error("");
            log.error("");

            resultado.put("codigo", "-51");
            resultado.put("descripcion", "No fue posible descargar el archivo.");
            respuesta.put("resultado", resultado);

            log.info("RESULTADO");
            log.info("");
            log.info(new JSONObject(respuesta).toString());
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");
            log.info("");

            return new ResponseEntity(respuesta, HttpStatus.INTERNAL_SERVER_ERROR);

        }

    }

    private String obtener_nombre_archivo(Integer tipo_archivo) {

        DateTimeFormatter formato = DateTimeFormatter.ofPattern("HHmmss");
        String aleatorio = LocalDateTime.now().format(formato);

        if (tipo_archivo == 1) {

            return "reporte-clientes-detallado-" + aleatorio + ".xlsx";

        } else {

            return "reporte-clientes-concentado-" + aleatorio + ".xlsx";

        }

    }

    private String obtener_direccion_descarga(HttpServletRequest solicitud, String nombre_archivo) {

        String base = solicitud.getRequestURL().toString().replace(solicitud.getRequestURI(), solicitud.getContextPath());

        return base + "/fincomun/middleware/descargar-excel/" + nombre_archivo;

    }

}
