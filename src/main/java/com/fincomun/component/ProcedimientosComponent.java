package com.fincomun.component;

import java.util.List;
import java.sql.ResultSet;
import java.sql.Connection;
import java.util.ArrayList;
import oracle.jdbc.OracleTypes;
import lombok.extern.slf4j.Slf4j;
import java.sql.CallableStatement;
import com.fincomun.model.IneModel;
import com.fincomun.model.CurpModel;
import com.fincomun.model.IncodeModel;
import com.fincomun.model.DatosBitacoraModel;
import org.springframework.stereotype.Component;
import com.fincomun.utilities.ConexionUtilities;
import com.fincomun.model.RegistrosBitacoraModel;
import com.fincomun.utilities.PropiedadesUtilities;

@Slf4j
@Component
public class ProcedimientosComponent extends ConexionUtilities {

    private Connection abrir_conexion() {

        try {

            return this.conexion();

        } catch (Exception e) {

            log.error("ERROR AL ABRIR LA CONEXION DE BASE DE DATOS");
            log.error("");
            log.error(e.getMessage());
            log.error("");
            log.error("");

            return null;

        }

    }

    private void cerrar_conexion(Integer tipo, CallableStatement declaracion, ResultSet resultado, Connection conexion) {

        try {

            if (tipo == 1) {

                conexion.close();
                declaracion.close();
                resultado.close();

            } else {

                conexion.close();
                declaracion.close();

            }

        } catch (Exception e) {

            log.error("ERROR AL CERRAR LA CONEXION DE BASE DE DATOS");
            log.error("");
            log.error(e.getMessage());
            log.error("");
            log.error("");

        }

    }

    public List<DatosBitacoraModel> registros_fecha(String fecha_consulta) {

        ResultSet registros = null;
        CallableStatement declaracion = null;
        List<DatosBitacoraModel> datos = new ArrayList<>();

        Connection conexion = abrir_conexion();

        if (conexion != null) {

            String consulta = "BEGIN " + PropiedadesUtilities.BaseOracle.ESQUEMA_BASE_DATOS_ORACLE + "."
                    + PropiedadesUtilities.BaseOracle.PAQUETE_MIDDLEWARE_ENROLAMIENTO_ORACLE + "."
                    + PropiedadesUtilities.BaseOracle.PROCEDIMIENTO_CONSULTAR_REGISTROS_FECHA + "(?, ?); END;";

            try {

                declaracion = conexion.prepareCall(consulta);

                declaracion.setString(1, fecha_consulta);
                declaracion.registerOutParameter(2, OracleTypes.CURSOR);
                declaracion.execute();

                registros = (ResultSet) declaracion.getObject(2);

                while (registros.next()) {

                    IneModel ine = null;
                    IncodeModel incode = null;
                    CurpModel curp = new CurpModel();

                    curp.setCurp_ingresada(registros.getString("CURP_INGRESADA_VAR"));
                    curp.setCurp_registrada(registros.getString("CURP_REGISTRADA_VAR"));
                    curp.setFecha_nacimiento(registros.getString("FECHA_NACIMIENTO_VAR"));
                    curp.setFecha_registro(registros.getString("FECHA_REGISTRO_VAR"));
                    curp.setHora_registro(registros.getString("HORA_REGISTRO_VAR"));
                    curp.setGenero(registros.getString("GENERO_VAR"));
                    curp.setEntidad_nacimiento(registros.getString("ENTIDAD_NACIMIENTO_VAR"));
                    curp.setValor_estatus(registros.getString("ESTATUS_VALOR_CURP"));
                    curp.setDescripcion_estatus(registros.getString("ESTATUS_DESCRIPCION_CURP"));

                    if (registros.getString("A_REGISTRO_VAR") != null && !registros.getString("A_REGISTRO_VAR").trim().isEmpty()) {

                        ine = new IneModel();

                        ine.setA_registro(registros.getString("A_REGISTRO_VAR"));
                        ine.setA_emision(registros.getString("A_EMISION_VAR"));
                        ine.setN_emision(registros.getString("N_EMISION_VAR"));
                        ine.setC_identificacion(registros.getString("CODIGO_IDENTIFICACION_VAR"));
                        ine.setC_elector(registros.getString("CLAVE_ELECTOR_VAR"));
                        ine.setOcr(registros.getString("OCR_VAR"));
                        ine.setFecha_registro(registros.getString("FECHA_REGISTRO_INE"));
                        ine.setHora_registro(registros.getString("HORA_REGISTRO_INE"));
                        ine.setValor_estatus(registros.getString("ESTATUS_VALOR_INE"));
                        ine.setDescripcion_estatus(registros.getString("ESTATUS_DESCRIPCION_INE"));

                    }

                    if (registros.getString("SELFIE_VAR") != null && !registros.getString("SELFIE_VAR").trim().isEmpty()) {

                        incode = new IncodeModel();

                        incode.setIdentificador_incode(registros.getString("IDENTIFICADOR_INCODE_VAR"));
                        incode.setSelfie(registros.getString("SELFIE_VAR"));
                        incode.setVideo_selfie(registros.getString("VIDEO_SELFIE_VAR"));
                        incode.setPrueba_vida(registros.getString("PRUEBA_VIDA_VAR"));
                        incode.setFecha_registro(registros.getString("FECHA_REGISTRO_INCODE"));
                        incode.setHora_registro(registros.getString("HORA_REGISTRO_INCODE"));
                        incode.setValor_estatus(registros.getString("ESTATUS_VALOR_INCODE"));
                        incode.setDescripcion_estatus(registros.getString("ESTATUS_DESCRIPCION_INCODE"));

                    }

                    RegistrosBitacoraModel registros_bitacora = new RegistrosBitacoraModel();

                    registros_bitacora.setCurp(curp);
                    registros_bitacora.setIne(ine);
                    registros_bitacora.setIncode(incode);

                    DatosBitacoraModel bitacora = new DatosBitacoraModel();

                    bitacora.setNombre(registros.getString("NOMBRE_VAR"));
                    bitacora.setA_paterno(registros.getString("APELLIDO_PATERNO_VAR"));
                    bitacora.setA_materno(registros.getString("APELLIDO_MATERNO_VAR"));
                    bitacora.setN_cliente(registros.getString("NUMERO_CLIENTE_VAR"));
                    bitacora.setFolio_r(registros.getString("FOLIO_VAR"));
                    bitacora.setRegistros(registros_bitacora);

                    datos.add(bitacora);

                }

                cerrar_conexion(1, declaracion, registros, conexion);

                return datos;

            } catch (Exception e) {

                cerrar_conexion(0, declaracion, null, conexion);

                log.error("ERROR AL CONSULTAR LOS REGISTROS DE LOS CLIENTES POR FECHA");
                log.error("");
                log.error(e.getMessage());
                log.error("");
                log.error("");

                return null;

            }

        } else {

            return null;

        }

    }

}
