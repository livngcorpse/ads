package engine;

/**
 * EngineModule - Central module for the Transaction Engine.
 * Provides access to all engine components.
 *
 * @author Financial System
 * @version 1.0
 */
public class EngineModule {

    private final TransactionEngine engine;

    public EngineModule() {
        this.engine = new TransactionEngine();
    }

    public TransactionEngine getEngine() {
        return engine;
    }
}
