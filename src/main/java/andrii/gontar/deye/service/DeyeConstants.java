package andrii.gontar.deye.service;

public final class DeyeConstants {
    public final class InvertorState {
        public static final int ONLINE = 1;
        public static final int ALERT = 2;
        public static final int OFFLINE = 3;
        public static final String ONLINE_VALUE = "Online";
        public static final String ALERT_VALUE = "Alert";
        public static final String OFFLINE_VALUE = "Offline";
    }

    public static class GridState {
        public static final String ONLINE = "Purchasing energy";
        public static final String OFFLINE = "Static";
    }

    public static class State {
        public static final String GRID = "Grid";
        public static final String GENERATOR = "Generator";
        public static final String BATTERY = "Battery";
    }

    public static class Url {
        public static final String LOGIN = "v1.0/account/token";
        public static final String DEVICE = "v1.0/device/latest";
    }

    public static class Key {
        public static final String COLLECTION_TIME = "collectionTime";
        public static final String DEVICE_STATE = "deviceState";
        public static final String GRID_STATUS = "GridStatus";
        public static final String GRID_VOLTAGE_L1 = "GridVoltageL1";
        public static final String GRID_VOLTAGE_L2 = "GridVoltageL2";
        public static final String GRID_VOLTAGE_L3 = "GridVoltageL3";
        public static final String GRID_FREQUENCY = "GridFrequency";
        public static final String STATE_OF_CHARGE = "SOC";
        public static final String INVERTER_OUTPUT_POWER = "TotalInverterOutputPower";
    }
}
