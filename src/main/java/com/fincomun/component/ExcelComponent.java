package com.fincomun.component;

import java.io.File;
import java.util.Map;
import java.util.List;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.io.OutputStream;
import java.util.LinkedHashMap;
import java.io.FileOutputStream;
import lombok.extern.slf4j.Slf4j;
import com.fincomun.model.IneModel;
import com.fincomun.model.CurpModel;
import com.fincomun.model.IncodeModel;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.RegionUtil;
import com.fincomun.model.DatosBitacoraModel;
import java.util.concurrent.CompletableFuture;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.springframework.stereotype.Component;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;

@Slf4j
@Component
@EnableAsync
public class ExcelComponent {

    private final Path direccion_temporal = Paths.get(System.getProperty("java.io.tmpdir"), "excels");

    @Async
    public CompletableFuture<String> excel_asrincono(List<DatosBitacoraModel> resultados, String nombre_archivo, Integer tipo_archivo) {

        try {

            Files.createDirectories(direccion_temporal);

        } catch (Exception e) {

            log.error("EXCEPCION DIRECCION");
            log.error(e.getMessage());

        }

        String archivo_temporal = direccion_temporal.resolve(nombre_archivo.replace(".xlsx", ".tmp")).toString();
        String archivo_final = direccion_temporal.resolve(nombre_archivo).toString();

        try (OutputStream salida = new FileOutputStream(archivo_temporal)) {

            List<Map<String, Object>> datos = new ArrayList<>();

            for (DatosBitacoraModel bitacora : resultados) {

                Map<String, Object> datos_general = new LinkedHashMap<>();
                datos_general.put("nombre", bitacora.getNombre());
                datos_general.put("a_paterno", bitacora.getA_paterno());
                datos_general.put("a_materno", bitacora.getA_materno());
                datos_general.put("n_cliente", bitacora.getN_cliente());
                datos_general.put("folio_r", bitacora.getFolio_r());
                datos_general.put("registros", bitacora.getRegistros());

                Map<String, Object> registros = new LinkedHashMap<>();

                if (bitacora.getRegistros() != null) {

                    registros.put("CURP", datos_curp(bitacora.getRegistros().getCurp()));
                    registros.put("INE", datos_ine(bitacora.getRegistros().getIne()));
                    registros.put("INCODE", datos_incode(bitacora.getRegistros().getIncode()));

                }

                datos_general.put("registros", registros);
                datos.add(datos_general);

            }

            if (tipo_archivo == 1) {

                generar_documento_detallado(datos, salida);

            } else {

                generar_documento_concentado(datos, salida);

            }

            log.info("");
            log.info("EXCEL GENERADO DE FORMA CORRECTA");
            log.info("ARCHIVO: " + archivo_temporal);
            log.info("");
            log.info("");

            File nombre_temporal = new File(archivo_temporal);
            File nombre_final = new File(archivo_final);

            if (nombre_final.exists()) {

                nombre_final.delete();

            }

            if (nombre_temporal.renameTo(nombre_final)) {

                log.info("");
                log.info("ARCHIVO RENOMBRADO DE FORMA CORRECTA");
                log.info("");

            } else {

                log.error("");
                log.error("NO FUE POSIBILE RENOMBRAR EL ARCHIVO TEMPORAL");
                log.error("");
                return CompletableFuture.completedFuture(null);

            }

        } catch (Exception e) {

            log.error("");
            log.error("EXCEPCION EXCEL");
            log.error(e.getMessage());
            log.error("");
            log.error("");

            return CompletableFuture.completedFuture(null);

        }

        return CompletableFuture.completedFuture(archivo_final);

    }

    public File obtener_archivo(String nombre_archivo) {

        return direccion_temporal.resolve(nombre_archivo).toFile();

    }

    private Map<String, Object> datos_curp(CurpModel curp) {

        LinkedHashMap<String, Object> lista_curp = new LinkedHashMap<>();

        if (curp != null) {

            lista_curp.put("CURP INGRESADA", curp.getCurp_ingresada());
            lista_curp.put("HORA DE REGISTRO", curp.getHora_registro());
            lista_curp.put("DESCRIPCIÓN DEL ESTATUS", curp.getDescripcion_estatus());
            lista_curp.put("FECHA DE REGISTRO", curp.getFecha_registro());
            lista_curp.put("CURP REGISTRADA", curp.getCurp_registrada());
            lista_curp.put("GENERO", curp.getGenero());
            lista_curp.put("FECHA DE NACIMIENTO", curp.getFecha_nacimiento());
            lista_curp.put("VALOR DEL ESTATUS", curp.getValor_estatus());
            lista_curp.put("ENTIDAD DE NACIMIENTO", curp.getEntidad_nacimiento());

        }

        return lista_curp;

    }

    private Map<String, Object> datos_ine(IneModel ine) {

        LinkedHashMap<String, Object> lista_ine = new LinkedHashMap<>();

        if (ine != null) {

            lista_ine.put("CÓDIGO DE IDENTIFICACIÓN", ine.getC_identificacion());
            lista_ine.put("HORA DE REGISTRO", ine.getHora_registro());
            lista_ine.put("CLAVE DE ELECTOR", ine.getC_elector());
            lista_ine.put("DESCRIPCIÓN DEL ESTATUS", ine.getDescripcion_estatus());
            lista_ine.put("AÑO DE REGISTRO", ine.getA_registro());
            lista_ine.put("FECHA DE REGISTRO", ine.getFecha_registro());
            lista_ine.put("AÑO DE EMISIÓN", ine.getA_emision());
            lista_ine.put("VALOR DEL ESTATUS", ine.getValor_estatus());
            lista_ine.put("NÚMERO DE EMISIÓN", ine.getN_emision());
            lista_ine.put("OCR", ine.getOcr());

        }

        return lista_ine;

    }

    private Map<String, Object> datos_incode(IncodeModel incode) {

        LinkedHashMap<String, Object> lista_incode = new LinkedHashMap<>();

        if (incode != null) {

            lista_incode.put("IDENTIFICADOR DE INCODE", incode.getIdentificador_incode());
            lista_incode.put("HORA DE REGISTRO", incode.getHora_registro());
            lista_incode.put("DESCRIPCIÓN DEL ESTATUS", incode.getDescripcion_estatus());
            lista_incode.put("PRUEBA DE VIDA", incode.getPrueba_vida());
            lista_incode.put("FECHA DE REGISTRO", incode.getFecha_registro());
            lista_incode.put("SELFIE", incode.getSelfie());
            lista_incode.put("VALOR DEL ESTATUS", incode.getValor_estatus());
            lista_incode.put("VIDEO SELFIE", incode.getVideo_selfie());

        }

        return lista_incode;

    }

    private void generar_documento_detallado(List<Map<String, Object>> clientes, OutputStream salida) {

        XSSFWorkbook libro_trabajo = new XSSFWorkbook();

        XSSFCellStyle bordes = libro_trabajo.createCellStyle();
        bordes.setBorderTop(BorderStyle.THIN);
        bordes.setBorderBottom(BorderStyle.THIN);
        bordes.setBorderLeft(BorderStyle.THIN);
        bordes.setBorderRight(BorderStyle.THIN);

        Font fuente_normal = libro_trabajo.createFont();
        fuente_normal.setFontName("Courier New");
        fuente_normal.setFontHeightInPoints((short) 10);

        Font fuente_negrita = libro_trabajo.createFont();
        fuente_negrita.setBold(true);
        fuente_negrita.setFontName("Courier New");
        fuente_negrita.setFontHeightInPoints((short) 10);

        Font fuente_blanco_negrita = libro_trabajo.createFont();
        fuente_blanco_negrita.setBold(true);
        fuente_blanco_negrita.setFontName("Courier New");
        fuente_blanco_negrita.setFontHeightInPoints((short) 10);
        fuente_blanco_negrita.setColor(IndexedColors.WHITE.getIndex());

        Font fuente_titulo = libro_trabajo.createFont();
        fuente_titulo.setBold(true);
        fuente_titulo.setFontName("Courier New");
        fuente_titulo.setFontHeightInPoints((short) 18);

        XSSFCellStyle estilo_titulo = libro_trabajo.createCellStyle();
        estilo_titulo.setFont(fuente_titulo);
        estilo_titulo.setAlignment(HorizontalAlignment.CENTER);
        estilo_titulo.setVerticalAlignment(VerticalAlignment.CENTER);

        XSSFCellStyle estilo_encabezado = libro_trabajo.createCellStyle();
        estilo_encabezado.cloneStyleFrom(bordes);
        estilo_encabezado.setFont(fuente_blanco_negrita);

        XSSFColor personalizado_azul = new XSSFColor(new java.awt.Color(91, 155, 231), null);
        estilo_encabezado.setFillForegroundColor(personalizado_azul);
        estilo_encabezado.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        estilo_encabezado.setAlignment(HorizontalAlignment.CENTER);
        estilo_encabezado.setVerticalAlignment(VerticalAlignment.CENTER);

        XSSFCellStyle seccion_estilo = libro_trabajo.createCellStyle();
        seccion_estilo.cloneStyleFrom(bordes);
        seccion_estilo.setFont(fuente_negrita);
        seccion_estilo.setAlignment(HorizontalAlignment.CENTER);
        seccion_estilo.setVerticalAlignment(VerticalAlignment.CENTER);

        XSSFColor fuente_gris = new XSSFColor(new java.awt.Color(200, 200, 200), null);
        seccion_estilo.setFillForegroundColor(fuente_gris);
        seccion_estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        XSSFCellStyle estilo_datos = libro_trabajo.createCellStyle();
        estilo_datos.cloneStyleFrom(bordes);
        estilo_datos.setFont(fuente_negrita);
        estilo_datos.setAlignment(HorizontalAlignment.CENTER);
        estilo_datos.setVerticalAlignment(VerticalAlignment.CENTER);

        XSSFCellStyle estilo_indice = libro_trabajo.createCellStyle();
        estilo_indice.cloneStyleFrom(seccion_estilo);
        estilo_indice.setFont(fuente_negrita);

        int registros_por_hoja = 1000;
        int total_registros = clientes.size();
        int hojas = (int) Math.ceil((double) total_registros / registros_por_hoja);

        int contador_general = 1;

        for (int hoja = 0; hoja < hojas; hoja++) {

            int inicio = hoja * registros_por_hoja;
            int fin = Math.min((hoja + 1) * registros_por_hoja, total_registros);

            String nombre_hoja = "Registros " + (inicio + 1) + " - " + fin;
            XSSFSheet pagina = libro_trabajo.createSheet(nombre_hoja);

            pagina.setMargin(Sheet.LeftMargin, 0.5);
            pagina.setMargin(Sheet.RightMargin, 0.5);
            pagina.setMargin(Sheet.TopMargin, 0.5);
            pagina.setMargin(Sheet.BottomMargin, 0.5);

            int fila = 0;
            Row titulo_fila = pagina.createRow(fila++);

            Cell titulo_celda = titulo_fila.createCell(0);
            titulo_celda.setCellValue("REPORTE DE CLIENTES");
            titulo_celda.setCellStyle(estilo_titulo);

            pagina.addMergedRegion(new CellRangeAddress(0, 0, 0, 10));
            pagina.createRow(fila++);

            for (int contador = inicio; contador < fin; contador++) {

                Map<String, Object> datos = clientes.get(contador);

                if (fila > 2) {

                    for (int j = 0; j < 3; j++) {

                        pagina.createRow(fila++);

                    }

                }

                Row indice_fila = pagina.createRow(fila++);

                Cell indice_celda = indice_fila.createCell(1);
                indice_celda.setCellValue(contador_general);
                indice_celda.setCellStyle(estilo_indice);

                contador_general++;

                String[] encabezados_generales = {"Nombre", "Apellido Paterno", "Apellido Materno", "Número Cliente", "Folio"};
                String[] llave_datos = {"nombre", "a_paterno", "a_materno", "n_cliente", "folio_r"};
                int contador_principal = 1;

                Row encabezado_fila = pagina.createRow(fila++);

                for (int indice = 0; indice < encabezados_generales.length; indice++) {

                    Cell encabezado_celda = encabezado_fila.createCell(contador_principal + indice);
                    encabezado_celda.setCellValue(encabezados_generales[indice].toUpperCase());
                    encabezado_celda.setCellStyle(estilo_encabezado);

                }

                Row valor_fila = pagina.createRow(fila++);

                for (int indice = 0; indice < llave_datos.length; indice++) {

                    Cell valor_celda = valor_fila.createCell(contador_principal + indice);

                    Object valor = datos.get(llave_datos[indice]);
                    valor_celda.setCellValue(valor != null ? valor.toString() : "");
                    valor_celda.setCellStyle(estilo_datos);

                }

                fila++;
                Map<String, Object> registros = (Map<String, Object>) datos.get("registros");

                if (registros != null) {

                    for (Map.Entry<String, Object> registro : registros.entrySet()) {

                        Map<String, Object> campos = (Map<String, Object>) registro.getValue();
                        boolean tiene_datos = campos != null && campos.values().stream().anyMatch(valor -> valor != null && !valor.toString().trim().isEmpty());

                        if (!tiene_datos) {

                            continue;

                        }

                        int color_sangria = 2;
                        int color_inicio = color_sangria;

                        Row titulo = pagina.createRow(fila++);

                        Cell celda = titulo.createCell(color_inicio);
                        celda.setCellValue(registro.getKey().toUpperCase());
                        celda.setCellStyle(seccion_estilo);

                        Row encabezado = pagina.createRow(fila++);
                        int color_indice = color_inicio;
                        String[] titulos;

                        if ("INE".equalsIgnoreCase(registro.getKey())) {

                            titulos = new String[]{
                                "CÓDIGO DE IDENTIFICACIÓN", "HORA DE REGISTRO", "CLAVE DE ELECTOR", "DESCRIPCIÓN DEL ESTATUS",
                                "AÑO DE REGISTRO", "FECHA DE REGISTRO", "AÑO DE EMISIÓN", "VALOR DEL ESTATUS",
                                "NÚMERO DE EMISIÓN", "OCR"
                            };

                        } else if ("INCODE".equalsIgnoreCase(registro.getKey())) {

                            titulos = new String[]{
                                "IDENTIFICADOR DE INCODE", "HORA DE REGISTRO", "DESCRIPCIÓN DEL ESTATUS",
                                "PRUEBA DE VIDA", "FECHA DE REGISTRO", "SELFIE", "VALOR DEL ESTATUS", "VIDEO SELFIE"
                            };

                        } else if ("CURP".equalsIgnoreCase(registro.getKey())) {

                            titulos = new String[]{
                                "CURP INGRESADA", "HORA DE REGISTRO", "DESCRIPCIÓN DEL ESTATUS",
                                "FECHA DE REGISTRO", "CURP REGISTRADA", "GENERO", "FECHA DE NACIMIENTO",
                                "VALOR DEL ESTATUS", "ENTIDAD DE NACIMIENTO"
                            };

                        } else {

                            titulos = campos.keySet().toArray(new String[0]);

                        }

                        for (String valor : titulos) {

                            Cell celdas = encabezado.createCell(color_indice++);
                            celdas.setCellValue(valor);
                            celdas.setCellStyle(estilo_encabezado);

                        }

                        Row valores_fila = pagina.createRow(fila++);
                        color_indice = color_inicio;

                        for (Object valor : campos.values()) {

                            Cell celdas = valores_fila.createCell(color_indice++);
                            celdas.setCellValue(valor != null ? valor.toString() : "");
                            celdas.setCellStyle(estilo_datos);

                        }

                    }

                }

            }

            int columna_maxima = 0;

            for (int registro = 0; registro < pagina.getPhysicalNumberOfRows(); registro++) {

                Row filas = pagina.getRow(registro);

                if (filas != null && filas.getLastCellNum() > columna_maxima) {

                    columna_maxima = filas.getLastCellNum();

                }

            }

            for (int registro = 0; registro < columna_maxima; registro++) {

                pagina.autoSizeColumn(registro, true);
                int ancho_actual = pagina.getColumnWidth(registro);
                pagina.setColumnWidth(registro, Math.min(ancho_actual + 2000, 255 * 256));

            }

        }

        try {

            libro_trabajo.write(salida);
            libro_trabajo.close();

        } catch (Exception e) {

            log.error("");
            log.error("EXCEPCION EXCEL DETALLADO");
            log.error(e.getMessage());
            log.error("");
            log.error("");

        }

    }

    private void generar_documento_concentado(List<Map<String, Object>> clientes, OutputStream salida) {

        XSSFWorkbook libro = new XSSFWorkbook();

        XSSFCellStyle estilo_bordes = libro.createCellStyle();
        estilo_bordes.setBorderTop(BorderStyle.THIN);
        estilo_bordes.setBorderBottom(BorderStyle.THIN);
        estilo_bordes.setBorderLeft(BorderStyle.THIN);
        estilo_bordes.setBorderRight(BorderStyle.THIN);

        Font fuente = libro.createFont();
        fuente.setFontName("Courier New");
        fuente.setFontHeightInPoints((short) 10);

        Font fuente_titulo = libro.createFont();
        fuente_titulo.setFontName("Courier New");
        fuente_titulo.setFontHeightInPoints((short) 16);
        fuente_titulo.setBold(true);

        XSSFCellStyle estilo_titulo = libro.createCellStyle();
        estilo_titulo.setFont(fuente_titulo);
        estilo_titulo.setAlignment(HorizontalAlignment.CENTER);
        estilo_titulo.setVerticalAlignment(VerticalAlignment.CENTER);

        XSSFCellStyle estilo_encabezado = libro.createCellStyle();
        estilo_encabezado.cloneStyleFrom(estilo_bordes);

        Font fuente_blanco = libro.createFont();
        fuente_blanco.setFontName("Courier New");
        fuente_blanco.setFontHeightInPoints((short) 10);
        fuente_blanco.setBold(true);
        fuente_blanco.setColor(IndexedColors.WHITE.getIndex());

        estilo_encabezado.setFont(fuente_blanco);
        estilo_encabezado.setAlignment(HorizontalAlignment.CENTER);
        estilo_encabezado.setVerticalAlignment(VerticalAlignment.CENTER);
        estilo_encabezado.setFillForegroundColor(IndexedColors.BLACK.getIndex());
        estilo_encabezado.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        XSSFCellStyle estilo_datos_blanco = libro.createCellStyle();
        estilo_datos_blanco.cloneStyleFrom(estilo_bordes);
        estilo_datos_blanco.setFont(fuente);
        estilo_datos_blanco.setAlignment(HorizontalAlignment.CENTER);
        estilo_datos_blanco.setVerticalAlignment(VerticalAlignment.CENTER);
        estilo_datos_blanco.setWrapText(true);
        estilo_datos_blanco.setFillForegroundColor(IndexedColors.WHITE.getIndex());
        estilo_datos_blanco.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        XSSFCellStyle estilo_datos_gris = libro.createCellStyle();
        estilo_datos_gris.cloneStyleFrom(estilo_bordes);
        estilo_datos_gris.setFont(fuente);
        estilo_datos_gris.setAlignment(HorizontalAlignment.CENTER);
        estilo_datos_gris.setVerticalAlignment(VerticalAlignment.CENTER);
        estilo_datos_gris.setWrapText(true);
        estilo_datos_gris.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        estilo_datos_gris.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        XSSFSheet hoja = libro.createSheet("Registros");
        int fila = 0;

        Row fila_titulo = hoja.createRow(fila++);
        Cell celda_titulo = fila_titulo.createCell(1);
        celda_titulo.setCellValue("REPORTE DE CLIENTES");
        celda_titulo.setCellStyle(estilo_titulo);

        String[] encabezados = new String[]{
            "#", "NOMBRE", "APELLIDO PATERNO", "APELLIDO MATERNO", "NÚMERO CLIENTE", "FOLIO",
            "CURP INGRESADA", "CURP REGISTRADA", "ESTATUS CURP", "GENERO", "FECHA NACIMIENTO", "ENTIDAD NACIMIENTO",
            "CÓDIGO DE IDENTIFICACIÓN", "CLAVE DE ELECTOR", "ESTATUS INE", "AÑO DE REGISTRO", "AÑO DE EMISIÓN",
            "NÚMERO DE EMISIÓN", "OCR",
            "IDENTIFICADOR DE INCODE", "PRUEBA DE VIDA", "ESTATUS INCODE", "SELFIE", "VIDEO SELFIE"
        };

        int ultima_columna = encabezados.length;
        hoja.addMergedRegion(new CellRangeAddress(0, 0, 1, ultima_columna));
        fila++;

        Row fila_encabezados = hoja.createRow(fila++);

        for (int i = 0; i < encabezados.length; i++) {

            Cell celda = fila_encabezados.createCell(i + 1);
            celda.setCellValue(encabezados[i].toUpperCase());
            celda.setCellStyle(estilo_encabezado);

        }

        int consecutivo = 1;

        for (Map<String, Object> cliente : clientes) {

            Row fila_datos = hoja.createRow(fila++);
            int columna = 1;

            XSSFCellStyle estilo_fila = (consecutivo % 2 == 0) ? estilo_datos_gris : estilo_datos_blanco;

            Cell celda = fila_datos.createCell(columna++);
            celda.setCellValue(consecutivo++);
            celda.setCellStyle(estilo_fila);

            String[] claves_generales = {"nombre", "a_paterno", "a_materno", "n_cliente", "folio_r"};
            for (String clave : claves_generales) {

                Cell celdas = fila_datos.createCell(columna++);
                Object valor = cliente.get(clave);
                celdas.setCellValue(valor != null ? valor.toString() : "");
                celdas.setCellStyle(estilo_fila);

            }

            Map<String, Object> registros = cliente.get("registros") instanceof Map ? (Map<String, Object>) cliente.get("registros") : null;
            Map<String, Object> curp = registros != null && registros.get("CURP") instanceof Map ? (Map<String, Object>) registros.get("CURP") : null;
            String[] claves_curp = {"CURP INGRESADA", "CURP REGISTRADA", "DESCRIPCIÓN DEL ESTATUS", "GENERO", "FECHA DE NACIMIENTO", "ENTIDAD DE NACIMIENTO"};

            for (String curps : claves_curp) {

                Cell celdas = fila_datos.createCell(columna++);
                Object valor = curp != null ? curp.get(curps) : null;
                celdas.setCellValue(valor != null ? valor.toString() : "");
                celdas.setCellStyle(estilo_fila);

            }

            Map<String, Object> ine = registros != null && registros.get("INE") instanceof Map ? (Map<String, Object>) registros.get("INE") : null;
            String[] claves_ine = {"CÓDIGO DE IDENTIFICACIÓN", "CLAVE DE ELECTOR", "DESCRIPCIÓN DEL ESTATUS", "AÑO DE REGISTRO", "AÑO DE EMISIÓN", "NÚMERO DE EMISIÓN", "OCR"};

            for (String ines : claves_ine) {

                Cell celdas = fila_datos.createCell(columna++);
                Object valor = ine != null ? ine.get(ines) : null;
                celdas.setCellValue(valor != null ? valor.toString() : "");
                celdas.setCellStyle(estilo_fila);

            }

            Map<String, Object> incode = registros != null && registros.get("INCODE") instanceof Map ? (Map<String, Object>) registros.get("INCODE") : null;
            String[] claves_incode = {"IDENTIFICADOR DE INCODE", "PRUEBA DE VIDA", "DESCRIPCIÓN DEL ESTATUS", "SELFIE", "VIDEO SELFIE"};

            for (String incodes : claves_incode) {

                Cell celdas = fila_datos.createCell(columna++);
                Object valor = incode != null ? incode.get(incodes) : null;
                celdas.setCellValue(valor != null ? valor.toString() : "");
                celdas.setCellStyle(estilo_fila);

            }

        }

        for (int indice = 1; indice <= ultima_columna; indice++) {

            hoja.autoSizeColumn(indice);
            int ancho = hoja.getColumnWidth(indice);

            if (indice == 9) {

                hoja.setColumnWidth(indice, Math.min(ancho + 3000, 255 * 256));

            } else {

                hoja.setColumnWidth(indice, Math.min(ancho + 1500, 255 * 256));

            }

        }

        hoja.setColumnWidth(0, 2 * 256);
        hoja.setAutoFilter(new CellRangeAddress(fila_encabezados.getRowNum(), fila_encabezados.getRowNum(), 1, ultima_columna));
        hoja.createFreezePane(6, fila_encabezados.getRowNum() + 1);

        CellRangeAddress rango_tabla = new CellRangeAddress(fila_encabezados.getRowNum(), fila - 1, 1, ultima_columna);
        RegionUtil.setBorderTop(BorderStyle.MEDIUM, rango_tabla, hoja);
        RegionUtil.setBorderBottom(BorderStyle.MEDIUM, rango_tabla, hoja);
        RegionUtil.setBorderLeft(BorderStyle.MEDIUM, rango_tabla, hoja);
        RegionUtil.setBorderRight(BorderStyle.MEDIUM, rango_tabla, hoja);

        try {

            libro.write(salida);
            libro.close();

        } catch (Exception e) {

            log.error("");
            log.error("EXCEPCION EXCEL CONCENTRADO");
            log.error(e.getMessage());
            log.error("");
            log.error("");

        }

    }

}
