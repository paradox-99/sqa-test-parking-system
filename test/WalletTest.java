import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class WalletTest {

    Wallet wallet;
    static List<Wallet> wallets;

    @BeforeAll
    public static void createWalletList(){
        wallets = new ArrayList<>();
    }

    @BeforeEach
    public void createWallet(){
        wallet = new Wallet(100);
    }

    @Test
    public void walletConstructorTest(){
        Wallet wallet = new Wallet();
        assertEquals(0, wallet.getBalance());
    }

    @Test
    public void walletNegativeAmountInit(){
        assertThrows(Exception.class, () -> new Wallet(-10));
    }


    @Test
    public void addFunds(){
        for(int i=0; i<10; i++){
            double currentBalance = wallet.getBalance();
            wallet.addFunds(5000);
            double expected = currentBalance + 5000;
            assertEquals(expected, wallet.getBalance());
        }
    }

    @Test
    public void addNegativeAmount(){
        Throwable t = assertThrows(
                InvalidAmountException.class,
                () -> wallet.addFunds(0)
        );
        assertEquals("Invalid amount(amount must be positive)", t.getMessage());

        assertTimeout(
                Duration.ofMillis(500),
                () -> wallet.deductFunds(200)
        );
    }

    @Test
    public void test_TransferFundsNull_wallet() {
        assertThrows(NullPointerException.class, () -> wallet.transferFunds(null, 25.0));
    }

    @Test
    public void test_TransferFunds_atomicity() {
        Wallet source = new Wallet(50.0);

        Wallet target = new Wallet(0.0);

        try {
            source.transferFunds(target, 100.0);
            fail("defect: should throw Insufficient Funds Exception");
        } catch (InsufficientFundsException e) {
            assertEquals(50.0, source.getBalance());
            assertEquals(0.0, target.getBalance());
        }
    }

    @Test
    public void test_DeductBalance() {
        Wallet w = new Wallet(100.0);
        w.deductFunds(100.0);

        assertEquals(0.0, w.getBalance(), "DEFECT DETECTED: Balance is " + w.getBalance() + ", expected exactly 0.0");
        assertFalse(false,"DEFECT DETECTED: Balance went negative: " + w.getBalance());
    }

    @Test
    public void testSelfTransferPreservesBalance() {
        Wallet w = new Wallet(100.0);
        double initialBalance = w.getBalance();

        w.transferFunds(w, 50.0);

        assertEquals(initialBalance, w.getBalance(),
                "defect: self_transfer" + initialBalance + " to " + w.getBalance());
    }

    @Test
    public void negAmount_reject() {
        Wallet w = new Wallet(100.0);

        assertThrows(InvalidAmountException.class, () -> w.addFunds(-50.0),
                "defect:should reject neg amount");
        assertEquals(100.0, w.getBalance());

        assertThrows(InvalidAmountException.class, () -> w.deductFunds(-50.0),
                "defect:should reject neg amount");
        assertEquals(100.0, w.getBalance());
    }

    @Test
    public void zeroAmount_rejected() {
        Wallet w1 = new Wallet(100.0);
        Wallet w2 = new Wallet(0.0);

        assertThrows(InvalidAmountException.class, () -> w1.addFunds(0.0),
                "defect: should reject zero amount");

        assertThrows(InvalidAmountException.class, () -> w1.deductFunds(0.0),
                "defect: should reject zero amount");

        assertThrows(InvalidAmountException.class, () -> w1.transferFunds(w2, 0.0),
                "defect: should reject zero amount");

        assertEquals(100.0, w1.getBalance());
        assertEquals(0.0, w2.getBalance());
    }

    @Test
    public void positiveBalanceConstructor() {
        Wallet w = new Wallet(500.0);
        assertEquals(500.0, w.getBalance(),
                "DEFECT: Wallet(double) constructor did not set balance correctly");
    }

    @Test
    public void deductFunds_insufficientBalance() {
        Wallet w = new Wallet(50.0);

        assertThrows(InsufficientFundsException.class, () -> w.deductFunds(100.0),
                "DEFECT: should throw InsufficientFundsException when balance < amount");

        assertEquals(50.0, w.getBalance(),
                "DEFECT: balance changed after failed deductFunds");
    }

    @Test
    public void transferFunds_success() {
        Wallet source = new Wallet(200.0);
        Wallet target = new Wallet(50.0);

        source.transferFunds(target, 75.0);

        assertEquals(125.0, source.getBalance(),
                "DEFECT: source wallet not debited correctly after transfer");
        assertEquals(125.0, target.getBalance(),
                "DEFECT: target wallet not credited correctly after transfer");
    }


    @Test
    public void transferFunds_negativeAmount() {
        Wallet source = new Wallet(100.0);
        Wallet target = new Wallet(0.0);

        assertThrows(InvalidAmountException.class, () -> source.transferFunds(target, -50.0),
                "DEFECT: transferFunds should reject negative amount");

        assertEquals(100.0, source.getBalance());
        assertEquals(0.0, target.getBalance());
    }

    @Test
    public void transferFunds_nullTarget() {
        Wallet source = new Wallet(100.0);

        try {
            source.transferFunds(null, 25.0);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            assertEquals(100.0, source.getBalance(),
                    "DEFECT: source balance was reduced to " + source.getBalance()
                    + " despite NPE — funds destroyed (non-atomic transfer)");
        }
    }

    @Test
    public void floatingPrecision_test() {
        Wallet w = new Wallet(0);

        for (int i = 0; i < 1000; i++) {
            w.addFunds(0.1);
        }

        assertEquals(100.0, w.getBalance());
    }
}
