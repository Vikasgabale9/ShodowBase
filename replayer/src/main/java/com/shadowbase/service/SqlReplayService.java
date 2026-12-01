package com.shadowbase.service;

import com.shadowbase.model.ShadowBaseMessage;

/**
 * Fail-closed placeholder until the Debezium event adapter and sandbox-specific
 * connection resolver are implemented. The previous implementation concatenated
 * event data into SQL and defaulted to the main ShadowBase database.
 */
public class SqlReplayService {
    private final ReplayMetrics metrics = new ReplayMetrics();

    public ReplayResult replay(ShadowBaseMessage message) {
        metrics.recordFailure();
        String reason = "Replay is disabled: a validated Debezium-to-ShadowBase event adapter "
                + "and sandbox-isolated database resolver are required. No SQL was executed.";
        System.err.println(reason + " Event=" + message);
        ReplayResult result = ReplayResult.failure("NOT_EXECUTED", reason);
        printMetrics();
        return result;
    }

    public void printMetrics() { metrics.printMetrics(); }
    public ReplayMetrics getMetrics() { return metrics; }
}
