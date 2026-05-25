package br.com.estudo.ticket_flow.integration;

public interface AfterCommitExecutor {

    void execute(Runnable action);
}
