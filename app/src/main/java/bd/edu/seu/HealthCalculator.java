package bd.edu.seu;

/**
 * Pure BMI/BMR calculations, kept separate from the UI so they can be
 * unit-tested on the host JVM.
 *
 * <p>BMR uses the original Harris-Benedict equations with weight in
 * kilograms, height in centimetres and age in years. BMI uses kilograms
 * and metres. These are estimates for general information, not medical advice.
 */
public final class HealthCalculator {

    private HealthCalculator() {
    }

    public static double poundsToKilograms(double pounds) {
        requirePositiveFinite(pounds, "pounds");
        return pounds * 0.453592;
    }

    public static double feetInchesToMeters(double feet, double inches) {
        if (!Double.isFinite(feet) || !Double.isFinite(inches)
                || feet < 0 || inches < 0 || inches >= 12 || (feet == 0 && inches == 0)) {
            throw new IllegalArgumentException(
                    "feet must be non-negative and inches must be between 0 and 11");
        }
        return (feet * 0.3048) + (inches * 0.0254);
    }

    public static double bmi(double weightKg, double heightM) {
        requirePositiveFinite(weightKg, "weightKg");
        requirePositiveFinite(heightM, "heightM");
        return weightKg / (heightM * heightM);
    }

    public static double bmr(String gender, double weightKg, double heightCm, double ageYears) {
        requirePositiveFinite(weightKg, "weightKg");
        requirePositiveFinite(heightCm, "heightCm");
        requirePositiveFinite(ageYears, "ageYears");
        if (gender != null && gender.equalsIgnoreCase("Male")) {
            return 66.47 + (13.75 * weightKg) + (5.003 * heightCm) - (6.755 * ageYears);
        }
        if (gender != null && gender.equalsIgnoreCase("Female")) {
            return 655.1 + (9.563 * weightKg) + (1.85 * heightCm) - (4.676 * ageYears);
        }
        throw new IllegalArgumentException("gender must be Male or Female");
    }

    public static String category(double bmi) {
        requirePositiveFinite(bmi, "bmi");
        if (bmi < 18.5) {
            return "Underweight";
        } else if (bmi < 24.9) {
            return "Healthy Weight";
        } else if (bmi < 30) {
            return "Overweight";
        }
        return "Obese";
    }

    public static double idealWeightMinKg(double heightM) {
        requirePositiveFinite(heightM, "heightM");
        return 18.5 * (heightM * heightM);
    }

    public static double idealWeightMaxKg(double heightM) {
        requirePositiveFinite(heightM, "heightM");
        return 24.9 * (heightM * heightM);
    }

    private static void requirePositiveFinite(double value, String name) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(name + " must be a positive number");
        }
    }
}
