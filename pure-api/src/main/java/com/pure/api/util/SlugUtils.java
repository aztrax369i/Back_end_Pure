package com.pure.api.util;

import java.text.Normalizer;
import java.util.Locale;

// Convierte textos en identificadores seguros para URL, SKU y nombres de archivo
public final class SlugUtils {

    private SlugUtils() {
    }

    // Minusculas, sin acentos y con guiones
    public static String slug(String text) {
        if (text == null) {
            return "";
        }
        String plain = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT);
        return plain.replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
    }

    // Slug recortado sin dejar guiones al final
    public static String slug(String text, int maxLength) {
        String value = slug(text);
        if (value.length() > maxLength) {
            value = value.substring(0, maxLength).replaceAll("-+$", "");
        }
        return value;
    }

    // Prefijo de tres letras, por ejemplo Hombre da hom
    public static String prefix(String text) {
        String value = slug(text).replace("-", "");
        return value.length() > 3 ? value.substring(0, 3) : value;
    }
}
