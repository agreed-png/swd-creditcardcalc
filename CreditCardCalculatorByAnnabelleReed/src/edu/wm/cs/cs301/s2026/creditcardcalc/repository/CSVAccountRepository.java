package edu.wm.cs.cs301.s2026.creditcardcalc.repository;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Loads {@link Account} data from a CSV file.
 *
 * <p>Expected CSV format (no header row):
 * <pre>
 *   date, category, amount, [ignored columns...]
 *   2025-01-01,Balance,4000,...
 *   2025-01-15,Groceries,600,...
 *   2025-01-20,Payment,-1000,...
 * </pre>
 *
 * <p>Only the first three columns are used:
 * <ul>
 *   <li>0 – date (ISO-8601: yyyy-MM-dd)</li>
 *   <li>1 – category (e.g. Groceries, Gas, Payment, Balance)</li>
 *   <li>2 – amount (negative for payments, positive for purchases)</li>
 * </ul>
 *
 * <p>The "Balance" row is treated as an opening-balance purchase so the
 * starting balance is correctly reflected in the simulation.
 * Any extra columns beyond the first three are silently ignored.
 *
 * <p>Design Pattern: Repository Implementation
 */
public class CSVAccountRepository implements AccountRepository {

    private static final int COL_DATE     = 0;
    private static final int COL_CATEGORY = 1;
    private static final int COL_AMOUNT   = 2;
    private static final int MIN_COLS     = 3; // only need the first 3; extras are ignored

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final AccountConfiguration defaultConfiguration;

    /**
     * Constructs a CSVAccountRepository with a default account configuration
     * applied to every loaded account.
     *
     * @param defaultConfiguration APR and billing rules; must not be null
     */
    public CSVAccountRepository(AccountConfiguration defaultConfiguration) {
        if (defaultConfiguration == null) {
            throw new IllegalArgumentException("defaultConfiguration must not be null");
        }
        this.defaultConfiguration = defaultConfiguration;
    }

    @Override
    public boolean supports(File source) {
        if (source == null || !source.exists() || !source.isFile()) return false;
        return source.getName().toLowerCase().endsWith(".csv");
    }

    @Override
    public Account load(File source) throws RepositoryException {
        if (source == null || !source.exists()) {
            throw new RepositoryException("File does not exist: " + source);
        }
        if (!supports(source)) {
            throw new RepositoryException("Unsupported file type: " + source.getName());
        }

        String accountId = source.getName().replaceFirst("[.][^.]+$", "");
        Account account  = new Account(accountId, accountId, defaultConfiguration);

        try (BufferedReader reader = new BufferedReader(new FileReader(source))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                // Skip blank lines
                if (line.isBlank()) continue;

                // Skip a header row if present (starts with non-date text like "Date")
                if (lineNumber == 1 && !line.matches("\\d{4}-\\d{2}-\\d{2}.*")) continue;

                String[] cols = line.split(",", -1);

                if (cols.length < MIN_COLS) {
                    throw new RepositoryException(
                            String.format("Line %d has only %d column(s); need at least %d. Line: [%s]",
                                    lineNumber, cols.length, MIN_COLS, line));
                }

                Transaction transaction = parseTransaction(cols, lineNumber);
                if (transaction != null) {
                    account.addTransaction(transaction);
                }
            }
        } catch (IOException e) {
            throw new RepositoryException("Failed to read file: " + source.getName(), e);
        }

        return account;
    }

    // ─── Private helpers ──────────────────────────────────────────────────────

    /**
     * Converts a column array into a {@link Transaction}.
     *
     * <p>Type is inferred from the amount sign: negative = PAYMENT, positive = PURCHASE.
     * Rows with a zero amount are skipped (returns null) since they carry no financial data.
     *
     * @param cols       the parsed CSV columns for one row
     * @param lineNumber used in error messages
     * @return a Transaction, or null if the row should be skipped
     * @throws RepositoryException if a field cannot be parsed
     */
    private Transaction parseTransaction(String[] cols, int lineNumber)
            throws RepositoryException {
        try {
            LocalDate date = LocalDate.parse(cols[COL_DATE].trim(), DATE_FORMAT);

            String category = cols[COL_CATEGORY].trim();
            if (category.isEmpty()) category = "UNCATEGORIZED";

            BigDecimal amount = new BigDecimal(cols[COL_AMOUNT].trim());

            // Skip zero-amount rows (they appear in the CSV as same-day category splits
            // with no gap days, carrying no actual transaction value)
            if (amount.compareTo(BigDecimal.ZERO) == 0) return null;

            // Infer transaction type from sign
            Transaction.Type type;
            if (amount.compareTo(BigDecimal.ZERO) < 0) {
                type   = Transaction.Type.PAYMENT;
                amount = amount.negate(); // store as a positive value
            } else {
                // Both purchases and the opening Balance row are treated as debits
                type = Transaction.Type.PURCHASE;
            }

            return new Transaction(date, category, amount, type, "");

        } catch (DateTimeParseException e) {
            throw new RepositoryException(
                    "Invalid date on line " + lineNumber + ": " + cols[COL_DATE], e);
        } catch (NumberFormatException e) {
            throw new RepositoryException(
                    "Invalid amount on line " + lineNumber + ": " + cols[COL_AMOUNT], e);
        }
    }
}