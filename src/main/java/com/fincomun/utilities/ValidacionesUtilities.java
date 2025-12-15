package com.fincomun.utilities;

import java.util.regex.Pattern;

public class ValidacionesUtilities {

    private static final Pattern PATRON_ENTERO_POSITIVO = Pattern.compile(
            "^[1-9][0-9]*$"
    );

    private static final Pattern PATRON_FECHAS = Pattern.compile(
            "^(0[1-9]|[12][0-9]|3[01])-(0[1-9]|1[0-2])-\\d{4}$"
    );

    public static boolean validar_entero_positivo(String numero) {

        return PATRON_ENTERO_POSITIVO.matcher(numero).matches();

    }

    public static boolean validar_fecha(String fecha) {

        return PATRON_FECHAS.matcher(fecha).matches();

    }

}
