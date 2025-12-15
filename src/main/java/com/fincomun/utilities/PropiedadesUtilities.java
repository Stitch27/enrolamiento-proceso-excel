package com.fincomun.utilities;

public class PropiedadesUtilities {

    public static class Weblogic {

        public Weblogic() {

        }

        public static final String WEBLOGIC_USUARIO = ConfiguracionPropiedadesUtilities.propiedad("weblogic.usuario");
        public static final String WEBLOGIC_CLAVE = ConfiguracionPropiedadesUtilities.propiedad("weblogic.clave");

    }

    public static class BaseOracle {

        public BaseOracle() {

        }

        public static final String ESQUEMA_BASE_DATOS_ORACLE = ConfiguracionPropiedadesUtilities.propiedad("esquema.base.datos.oracle");
        public static final String PAQUETE_MIDDLEWARE_ENROLAMIENTO_ORACLE = ConfiguracionPropiedadesUtilities.propiedad("paquete.middleware.enrolamiento.oracle");
        public static final String PROCEDIMIENTO_CONSULTAR_REGISTROS_FECHA = ConfiguracionPropiedadesUtilities.propiedad("procedimiento.consultar.registros.fecha");

    }

}
