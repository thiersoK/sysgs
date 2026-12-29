/**
 * utilitaire pour la conversion des montants en lettres
 */

package cd.elshaddai.sysgs.common.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class FrenchAmountToWordsConverter {

    private static final String[] UNITS = {
            "", "un", "deux", "trois", "quatre", "cinq", "six", "sept", "huit", "neuf",
            "dix", "onze", "douze", "treize", "quatorze", "quinze", "seize", "dix-sept",
            "dix-huit", "dix-neuf"
    };

    private static final String[] TENS = {
            "", "dix", "vingt", "trente", "quarante", "cinquante", "soixante",
            "soixante-dix", "quatre-vingts", "quatre-vingt-dix"
    };

    public static String convert(BigDecimal amount, String currencySymbol) {
        if (amount == null) {
            return "zéro " + currencySymbol;
        }

        BigDecimal normalized = amount.setScale(2, RoundingMode.HALF_UP);
        long integralPart = normalized.longValue();
        int decimalPart = normalized.remainder(BigDecimal.ONE).multiply(new BigDecimal("100")).intValue();

        StringBuilder result = new StringBuilder();

        if (integralPart == 0) {
            result.append("zéro");
        } else {
            result.append(convertNumber(integralPart));
        }

        result.append(" ").append(currencySymbol);

        if (decimalPart > 0) {
            result.append(" et ").append(convertNumber(decimalPart)).append(" centimes");
        }

        return result.toString().trim().replaceAll("\\s+", " ");
    }

    private static String convertNumber(long number) {
        if (number < 0) {
            return "moins " + convertNumber(-number);
        }
        if (number < 20) {
            return UNITS[(int) number];
        }
        if (number < 100) {
            int tens = (int) (number / 10);
            int units = (int) (number % 10);

            if (tens == 7) {
                return "soixante-" + (units == 1 ? "et-onze" : UNITS[10 + units]);
            }
            if (tens == 9) {
                return "quatre-vingt-" + UNITS[10 + units];
            }
            if (tens == 8 && units == 0) {
                return "quatre-vingts";
            }

            String separator = (units == 1) ? "-et-" : "-";
            return TENS[tens] + (units > 0 ? separator + UNITS[units] : "");
        }
        if (number < 1000) {
            int hundreds = (int) (number / 100);
            int remainder = (int) (number % 100);
            String hundredStr = (hundreds == 1) ? "cent" : UNITS[hundreds] + " cents";
            if (hundreds > 1 && remainder > 0) {
                hundredStr = UNITS[hundreds] + " cent";
            }
            return hundredStr + (remainder > 0 ? " " + convertNumber(remainder) : "");
        }
        if (number < 1_000_000) {
            long thousands = number / 1000;
            long remainder = number % 1000;
            String thousandStr = (thousands == 1) ? "mille" : convertNumber(thousands) + " mille";
            return thousandStr + (remainder > 0 ? " " + convertNumber(remainder) : "");
        }
        if (number < 1_000_000_000) {
            long millions = number / 1_000_000;
            long remainder = number % 1_000_000;
            String millionStr = (millions == 1) ? "un million" : convertNumber(millions) + " millions";
            return millionStr + (remainder > 0 ? " " + convertNumber(remainder) : "");
        }

        long billions = number / 1_000_000_000;
        long remainder = number % 1_000_000_000;
        String billionStr = (billions == 1) ? "un milliard" : convertNumber(billions) + " milliards";
        return billionStr + (remainder > 0 ? " " + convertNumber(remainder) : "");
    }
}



