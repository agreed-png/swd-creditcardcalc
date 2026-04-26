package edu.wm.cs.cs301.s2026.creditcardcalc.command;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.service.SimulationService;

import java.util.Objects;

/**
 * Command that executes a single simulation run using the provided
 * {@link SimulationConfiguration}.
 *
 * <p>Results are not returned directly — they are broadcast to all registered
 * observers via {@link edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationResultPublisher},
 * which is wired inside {@link SimulationService}.
 *
 * <p>Design Pattern: Command
 */
public class RunSimulationCommand implements Command {

    private final Account               account;
    private final SimulationConfiguration configuration;
    private final SimulationService     simulationService;

    /**
     * @param account           the account to simulate against
     * @param configuration     the validated simulation parameters
     * @param simulationService the service that runs the calculation
     */
    public RunSimulationCommand(Account account,
                                 SimulationConfiguration configuration,
                                 SimulationService simulationService) {
        this.account           = Objects.requireNonNull(account,           "account must not be null");
        this.configuration     = Objects.requireNonNull(configuration,     "configuration must not be null");
        this.simulationService = Objects.requireNonNull(simulationService, "simulationService must not be null");
    }

    @Override
    public void execute() throws CommandException {
        try {
            simulationService.runSimulation(account, configuration);
        } catch (Exception e) {
            throw new CommandException("Simulation failed: " + e.getMessage(), e);
        }
    }

    @Override
    public String getDescription() {
        return "Run Simulation ["
                + configuration.getStartDate() + " → " + configuration.getEndDate() + "]";
    }
}