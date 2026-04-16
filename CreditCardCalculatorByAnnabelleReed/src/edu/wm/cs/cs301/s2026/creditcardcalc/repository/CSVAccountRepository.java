package edu.wm.cs.cs301.s2026.creditcardcalc.repository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;

/**
 * Loads account data from CSV files.
 *
 * Design Patterns:
 * - Repository Implementation
 */

public class CSVAccountRepository
        implements AccountRepository {
	
	private Account a;

    @Override
    public Account load(String source) {
    	DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M/d/yyyy");
    	
    	a = new Account();
        System.out.println("Loading CSV: " + source);
        try {
			Files.lines(Paths.get(source))
		     .map(line -> line.split(","))
		     .forEach(values -> a.addTransaction(		    		 
		    		 new Transaction(LocalDate.parse(values[0],formatter),
                     new BigDecimal(values[2].trim()),
                     values[1])));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        return a;
    }
    
    public Account getAccount() {
    	return a;
    }
}