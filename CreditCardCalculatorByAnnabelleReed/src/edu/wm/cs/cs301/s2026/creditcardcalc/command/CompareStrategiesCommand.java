package edu.wm.cs.cs301.s2026.creditcardcalc.command;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.builder.SimulationConfigurationBuilder;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.service.SimulationService;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategy;

import java.util.List;
import java.util.Objects;

/**
 * Command that runs multiple payment strategies against the same account
 * and date range, publishing one {@link edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationResult}
 * per strategy so the chart can render them as overlapping series.
 *
 * <p>Internally, this command re-uses {@link SimulationService#runSimulation}
 * with a configuration whose {@code compareMode} flag is set to {@code true},
 * signalling the {@link edu.wm.cs.cs301.s2026.creditcardcalc.controller.ChartController}
 * to overlay all series on a single chart.
 *
 * <p>Design Pattern: Command
 */
public class CompareStrategiesCommand implements Command {

    private final Account                 account;
    private final SimulationConfiguration baseConfiguration;
    private final List<PaymentStrategy>   strategiesToCompare;
    private final SimulationService       simulationService;

    /**
     * @param account             the account to simulate against
     * @param baseConfiguration   the date range and interest strategy to use
     * @param strategiesToCompare the payment strategies to compare side-by-side
     * @param simulationService   the service that runs each calculation
     */
    public CompareStrategiesCommand(Account account,
                                     SimulationConfiguration baseConfiguration,
                                     List<PaymentStrategy> strategiesToCompare,
                                     SimulationService simulationService) {
        this.account             = Objects.requireNonNull(account);
        this.baseConfiguration   = Objects.requireNonNull(baseConfiguration);
        this.strategiesToCompare = Objects.requireNonNull(strategiesToCompare);
        this.simulationService   = Objects.requireNonNull(simulationService);

        if (strategiesToCompare.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one strategies required for comparison");
        }
    }

    @Override
    public void execute() throws CommandException {
        try {
            // Build a new configuration that carries all comparison strategies
            // and has compareMode = true so the ChartController overlays them.
            SimulationConfigurationBuilder builder = new SimulationConfigurationBuilder()
                    .startDate(baseConfiguration.getStartDate())
                    .endDate(baseConfiguration.getEndDate())
                    .interestStrategy(baseConfiguration.getInterestStrategy())
                    .compareMode(true);

            for (PaymentStrategy strategy : strategiesToCompare) {
                builder.addPaymentStrategy(strategy);
            }

            SimulationConfiguration compareConfig = builder.build();
            simulationService.runSimulation(account, compareConfig);

        } catch (Exception e) {
            throw new CommandException(
                    "Strategy comparison failed: " + e.getMessage(), e);
        }
    }

    @Override
    public String getDescription() {
        return "Compare " + strategiesToCompare.size() + " strategies ["
                + baseConfiguration.getStartDate()
                + " → " + baseConfiguration.getEndDate() + "]";
    }
}