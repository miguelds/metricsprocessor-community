package net.migueldiez.sensestack.metricsprocessor.metrics.domain.config;

public class MetricsConfigSingleton {

    private static volatile MetricsConfigSingleton instance;

    private MetricsConfigSingleton() {}

    public static MetricsConfigSingleton getInstance() {
        if (instance == null) {
            synchronized (MetricsConfigSingleton.class) {
                if (instance == null) {
                    instance = new MetricsConfigSingleton();
                }
            }
        }
        return instance;
    }

    public String getVersion() {
        return "1.0";
    }
}
