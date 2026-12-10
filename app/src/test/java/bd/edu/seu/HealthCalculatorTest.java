package bd.edu.seu;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class HealthCalculatorTest {

    @Test
    public void bmi_usesKilogramsAndMeters() {
        assertEquals(22.857142857, HealthCalculator.bmi(70, 1.75), 0.000001);
    }

    @Test
    public void bmr_maleHarrisBenedict() {
        assertEquals(1701.845, HealthCalculator.bmr("Male", 70, 175, 30), 0.000001);
    }

    @Test
    public void bmr_femaleHarrisBenedict() {
        assertEquals(1393.85, HealthCalculator.bmr("Female", 60, 165, 30), 0.000001);
    }

    @Test
    public void category_boundaries() {
        assertEquals("Underweight", HealthCalculator.category(18.49));
        assertEquals("Healthy Weight", HealthCalculator.category(18.5));
        assertEquals("Healthy Weight", HealthCalculator.category(24.89));
        assertEquals("Overweight", HealthCalculator.category(24.9));
        assertEquals("Overweight", HealthCalculator.category(29.99));
        assertEquals("Obese", HealthCalculator.category(30));
    }

    @Test
    public void unitConversions() {
        assertEquals(45.3592, HealthCalculator.poundsToKilograms(100), 0.000001);
        assertEquals(1.7526, HealthCalculator.feetInchesToMeters(5, 9), 0.000001);
    }

    @Test
    public void idealWeightRange() {
        assertEquals(56.65625, HealthCalculator.idealWeightMinKg(1.75), 0.000001);
        assertEquals(76.25625, HealthCalculator.idealWeightMaxKg(1.75), 0.000001);
    }

    @Test
    public void invalidInputsRejected() {
        assertThrows(IllegalArgumentException.class, () -> HealthCalculator.bmi(0, 1.75));
        assertThrows(IllegalArgumentException.class, () -> HealthCalculator.bmi(70, Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> HealthCalculator.bmr("Male", 70, 175, -1));
        assertThrows(IllegalArgumentException.class,
                () -> HealthCalculator.bmr("Unknown", 70, 175, 30));
        assertThrows(IllegalArgumentException.class,
                () -> HealthCalculator.category(Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> HealthCalculator.poundsToKilograms(0));
        assertThrows(IllegalArgumentException.class,
                () -> HealthCalculator.feetInchesToMeters(5, 12));
    }
}
