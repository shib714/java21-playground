package example.strategy.payment;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.example.strategy.payment.CreditCardPayment;
import com.example.strategy.payment.PayPalPayment;
import com.example.strategy.payment.PaymentStrategy;
import com.example.strategy.payment.ShoppingCart;
import com.example.strategy.payment.UPIPayment;

public class PaymentStrategyTest {

    @Test
    public void testEachConcreteStrategyPrintsItsPaymentMethod() {
        List<PaymentStrategy> strategies = List.of(
                new CreditCardPayment(),
                new PayPalPayment(),
                new UPIPayment());

        List<String> expectedOutputs = List.of(
                "Paid $100.0 using Credit Card",
                "Paid $100.0 using PayPal",
                "Paid $100.0 using UPI");

        for (int i = 0; i < strategies.size(); i++) {
            PaymentStrategy strategy = strategies.get(i);

            // Assert the output is as expected
            assertEquals(expectedOutputs.get(i), captureOutput(() -> strategy.pay(100)));
        }
    }

    @Test
    void testCartDelegatesToTheSelectedStrategy() {
        var paidAmounts = new java.util.ArrayList<Double>();
        PaymentStrategy recordingStrategy = paidAmounts::add;
        ShoppingCart cart = new ShoppingCart(recordingStrategy);

        cart.checkout(10);
        cart.checkout(20);

        assertEquals(List.of(10.0, 20.0), paidAmounts);
    }

    @Test
    void testCartCanSwapStrategiesAtRuntime() {
        var first = new java.util.ArrayList<Double>();
        var second = new java.util.ArrayList<Double>();
        ShoppingCart cart = new ShoppingCart(first::add);

        cart.checkout(10);
        cart.setPaymentStrategy(second::add);
        cart.checkout(20);

        assertEquals(List.of(10.0), first);
        assertEquals(List.of(20.0), second);
    }

    @Test
    void testCartRejectsNullStrategies() {
        assertThrows(NullPointerException.class, () -> new ShoppingCart(null));
        ShoppingCart cart = new ShoppingCart(amount -> {});
        assertThrows(NullPointerException.class, () -> cart.setPaymentStrategy(null));
    }

    private static String captureOutput(Runnable action) {
        // System.out is global state: don't run this helper concurrently with
        // other tests that redirect System.out.
        PrintStream original = System.out;
        var buffer = new ByteArrayOutputStream();
        try (var replacement = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            try {
                System.setOut(replacement);
                action.run();
            } finally {
                System.setOut(original);
            }
        }
        return buffer.toString(StandardCharsets.UTF_8).strip();
    }
}
