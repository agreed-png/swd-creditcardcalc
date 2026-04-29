package edu.wm.cs.cs301.s2026.creditcardcalc.repository;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for CSVAccountRepository — Use Case Steps 3–4 (choose file, parse CSV).
 */
class CSVAccountRepositoryTest {

    @TempDir
    Path tempDir;

    private CSVAccountRepository repository;

    @BeforeEach
    void setUp() {
        AccountConfiguration config = new AccountConfiguration(
                new BigDecimal("0.35"), 30, new BigDecimal("0.035"),
                new BigDecimal("30.00"), new BigDecimal("5000.00"), 25, 20);
        repository = new CSVAccountRepository(config);
    }

    // ── Step 3: user selects a file ───────────────────────────────────────────

    @Test
    void supports_returnsTrueForCsvFile() throws IOException {
        File csv = tempDir.resolve("account.csv").toFile();
        csv.createNewFile();
        assertTrue(repository.supports(csv));
    }

    @Test
    void supports_returnsFalseForNonCsvFile() throws IOException {
        File txt = tempDir.resolve("account.txt").toFile();
        txt.createNewFile();
        assertFalse(repository.supports(txt));
    }

    @Test
    void supports_returnsFalseForNull() {
        assertFalse(repository.supports(null));
    }

    @Test
    void supports_returnsFalseForNonexistentFile() {
        assertFalse(repository.supports(new File(tempDir.toFile(), "ghost.csv")));
    }

    @Test
    void load_throwsForMissingFile() {
        File missing = new File(tempDir.toFile(), "missing.csv");
        assertThrows(RepositoryException.class, () -> repository.load(missing));
    }

    // ── Step 4: system parses CSV ─────────────────────────────────────────────

    @Test
    void load_parsesPurchaseRow() throws Exception {
        File csv = writeCsv(
                "2025-01-15,Groceries,600.00\n");
        Account account = repository.load(csv);
        List<Transaction> txs = account.getTransactions();
        assertEquals(1, txs.size());
        assertEquals(Transaction.Type.PURCHASE, txs.get(0).getType());
        assertEquals(0, new BigDecimal("600.00").compareTo(txs.get(0).getAmount()));
    }

    @Test
    void load_parsesPaymentRow_negativeAmountBecomesPositivePayment() throws Exception {
        File csv = writeCsv(
                "2025-01-20,Payment,-500.00\n");
        Account account = repository.load(csv);
        List<Transaction> txs = account.getTransactions();
        assertEquals(1, txs.size());
        assertEquals(Transaction.Type.PAYMENT, txs.get(0).getType());
        assertEquals(0, new BigDecimal("500.00").compareTo(txs.get(0).getAmount()));
    }

    @Test
    void load_parsesBalanceRow_asPurchaseType() throws Exception {
        File csv = writeCsv(
                "2025-01-01,Balance,4000.00\n");
        Account account = repository.load(csv);
        List<Transaction> txs = account.getTransactions();
        assertEquals(1, txs.size());
        assertEquals(Transaction.Type.PURCHASE, txs.get(0).getType());
        assertEquals("Balance", txs.get(0).getCategory());
    }

    @Test
    void load_skipsHeaderRow() throws Exception {
        File csv = writeCsv(
                "Date,Category,Amount\n" +
                "2025-01-15,Groceries,600.00\n");
        Account account = repository.load(csv);
        assertEquals(1, account.getTransactions().size());
    }

    @Test
    void load_skipsZeroAmountRows() throws Exception {
        File csv = writeCsv(
                "2025-01-15,Groceries,0.00\n" +
                "2025-01-16,Gas,50.00\n");
        Account account = repository.load(csv);
        assertEquals(1, account.getTransactions().size());
    }

    @Test
    void load_skipsBlankLines() throws Exception {
        File csv = writeCsv(
                "2025-01-15,Groceries,600.00\n" +
                "\n" +
                "2025-01-20,Payment,-200.00\n");
        Account account = repository.load(csv);
        assertEquals(2, account.getTransactions().size());
    }

    @Test
    void load_ignoresExtraColumnsAfterThird() throws Exception {
        File csv = writeCsv(
                "2025-01-15,Groceries,600.00,extra,columns,here\n");
        Account account = repository.load(csv);
        assertEquals(1, account.getTransactions().size());
    }

    @Test
    void load_throwsForInvalidDate() throws Exception {
        // "not-a-date" would be silently skipped as a header because the repository
        // treats any line-1 that doesn't match \d{4}-\d{2}-\d{2}.* as a header.
        // Use a date-shaped string that passes that check but is calendar-invalid,
        // so the parser actually tries (and fails) to parse it.
        File csv = writeCsv("2025-13-45,Groceries,600.00\n");
        assertThrows(RepositoryException.class, () -> repository.load(csv));
    }

    @Test
    void load_throwsForInvalidAmount() throws Exception {
        File csv = writeCsv("2025-01-15,Groceries,not-a-number\n");
        assertThrows(RepositoryException.class, () -> repository.load(csv));
    }

    @Test
    void load_throwsForTooFewColumns() throws Exception {
        File csv = writeCsv("2025-01-15,Groceries\n");
        assertThrows(RepositoryException.class, () -> repository.load(csv));
    }

    @Test
    void load_parsesMultipleRows_allPresent() throws Exception {
        File csv = writeCsv(
                "2025-01-01,Balance,4000.00\n" +
                "2025-01-15,Groceries,600.00\n" +
                "2025-01-20,Payment,-1000.00\n");
        Account account = repository.load(csv);
        assertEquals(3, account.getTransactions().size());
    }

    @Test
    void load_accountIdMatchesFilenameWithoutExtension() throws Exception {
        File csv = writeCsvNamed("myAccount.csv",
                "2025-01-15,Groceries,100.00\n");
        Account account = repository.load(csv);
        assertEquals("myAccount", account.getAccountId());
    }

    // ── Account.replaceInjectedBalance ────────────────────────────────────────

    @Test
    void replaceInjectedBalance_addsOpeningBalance_whenNonePresent() throws Exception {
        File csv = writeCsv("2025-01-15,Groceries,600.00\n");
        Account account = repository.load(csv);
        account.replaceInjectedBalance(
                java.time.LocalDate.of(2025, 1, 1), new BigDecimal("1000.00"));
        long balanceRows = account.getTransactions().stream()
                .filter(t -> "Opening balance".equals(t.getDescription()))
                .count();
        assertEquals(1, balanceRows);
    }

    @Test
    void replaceInjectedBalance_replacesExistingInjectedBalance() throws Exception {
        File csv = writeCsv("2025-01-15,Groceries,600.00\n");
        Account account = repository.load(csv);
        account.replaceInjectedBalance(
                java.time.LocalDate.of(2025, 1, 1), new BigDecimal("1000.00"));
        account.replaceInjectedBalance(
                java.time.LocalDate.of(2025, 1, 1), new BigDecimal("2000.00"));

        List<Transaction> balances = account.getTransactions().stream()
                .filter(t -> "Opening balance".equals(t.getDescription()))
                .toList();
        assertEquals(1, balances.size(), "Should only have one injected balance");
        assertEquals(0, new BigDecimal("2000.00").compareTo(balances.get(0).getAmount()));
    }

    @Test
    void replaceInjectedBalance_removesInjected_whenAmountIsZero() throws Exception {
        File csv = writeCsv("2025-01-15,Groceries,600.00\n");
        Account account = repository.load(csv);
        account.replaceInjectedBalance(
                java.time.LocalDate.of(2025, 1, 1), new BigDecimal("1000.00"));
        account.replaceInjectedBalance(
                java.time.LocalDate.of(2025, 1, 1), BigDecimal.ZERO);

        long injected = account.getTransactions().stream()
                .filter(t -> "Opening balance".equals(t.getDescription()))
                .count();
        assertEquals(0, injected);
    }

    @Test
    void replaceInjectedBalance_withUserValue_removesCSVBalanceRow() throws Exception {
        File csv = writeCsv(
                "2025-01-01,Balance,4000.00\n" +
                "2025-01-15,Groceries,600.00\n");
        Account account = repository.load(csv);
        account.replaceInjectedBalance(
                java.time.LocalDate.of(2025, 1, 1), new BigDecimal("9999.00"));

        long balanceRows = account.getTransactions().stream()
                .filter(t -> "Balance".equalsIgnoreCase(t.getCategory()))
                .count();
        assertEquals(1, balanceRows, "User-supplied value should be the only Balance row");
        assertEquals(0, new BigDecimal("9999.00")
                .compareTo(account.getTransactions().stream()
                        .filter(t -> "Balance".equalsIgnoreCase(t.getCategory()))
                        .findFirst().get().getAmount()));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private File writeCsv(String content) throws IOException {
        return writeCsvNamed("test.csv", content);
    }

    private File writeCsvNamed(String name, String content) throws IOException {
        Path path = tempDir.resolve(name);
        Files.writeString(path, content);
        return path.toFile();
    }
}