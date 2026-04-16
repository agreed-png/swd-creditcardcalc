package edu.wm.cs.cs301.s2026.creditcardcalc.command;

import edu.wm.cs.cs301.s2026.creditcardcalc.repository.AccountRepository;

public class LoadCSVCommand implements Command {

    private final AccountRepository repository;

    public LoadCSVCommand(AccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public void execute() {
        repository.load("data/transactions.csv");
    }
    
}