package com.fincomun.controller;

import lombok.extern.slf4j.Slf4j;
import com.fincomun.service.ExcelService;
import com.fincomun.model.GenerarExcelModel;
import javax.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@RestController
@RequestMapping(value = "/fincomun/middleware")
public class ExcelController {

    @Autowired
    private ExcelService servicio;

    @PostMapping("/generar-excel")
    public ResponseEntity<Object> generar_excel(@RequestBody(required = false) GenerarExcelModel peticion, HttpServletRequest solicitud) {

        log.info("");
        log.info("* . * . * . * . * . * . * . * . * . * . * . * . * . * . *");
        log.info("");
        log.info("METODO GENERAR EXCEL");
        log.info("");
        log.info("");
        log.info("");

        return servicio.generar_excel(peticion, solicitud);

    }

    @GetMapping("/validar-excel/{archivo}")
    public ResponseEntity<Object> validar_excel(@PathVariable String archivo) {

        log.info("");
        log.info("* . * . * . * . * . * . * . * . * . * . * . * . * . * . *");
        log.info("");
        log.info("METODO VALIDAR EXCEL");
        log.info("");
        log.info("");
        log.info("");

        return servicio.validar_excel(archivo);

    }

    @GetMapping("/descargar-excel/{archivo}")
    public ResponseEntity<Object> descargar_excel(@PathVariable String archivo) {

        log.info("");
        log.info("* . * . * . * . * . * . * . * . * . * . * . * . * . * . *");
        log.info("");
        log.info("METODO DESCARGAR EXCEL");
        log.info("");
        log.info("");
        log.info("");

        return servicio.descargar_excel(archivo);

    }

}
