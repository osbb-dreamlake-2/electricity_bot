package andrii.gontar.deye.service;

public final class DeyeConstants {
    public final class InvertorState {
        public static final int ONLINE = 1;
        public static final int ALERT = 2;
        public static final int OFFLINE = 3;
        public static final String ONLINE_VALUE = "Online";
        public static final String ALERT_VALUE = "Alert";
        public static final String OFFLINE_VALUE = "Offline";

        public static String getMessage(String state) {
            if (ONLINE_VALUE.equals(state)) {
                return "&#9989; Інвертор прайює справно.<br/>";
            }
            if (ALERT_VALUE.equals(state)) {
                return "&#9888; Зверніть увагу на повідомлення від інвертора.<br/>";
            }
            if (OFFLINE_VALUE.equals(state)) {
                return "&#128683; Інвертор не доступний.<br/>";
            }
            return "";
        }
    }

    public static class GridState {
        public static final String ONLINE = "Purchasing energy";
        public static final String OFFLINE = "Static";
    }

    public static class State {
        public static final String GRID = "Grid";
        public static final String GENERATOR = "Generator";
        public static final String BATTERY = "Battery";

        public static String getTitle(String state) {
            if (GRID.equals(state)) {
                return " &#128161; Світло з'явилось.<br/><br/>";
            }
            if (GENERATOR.equals(state)) {
                return "&#128293; Електромережа не стабільна (можливо електроенергія надходить від <u>генератора</u>).<br/><br/>";
            }
            if (BATTERY.equals(state)) {
                return "&#128267; Світло зникло.<br/><br/>";
            }
            return "";
        }

        public static String getDuration(String state, long hour, long minutes) {
            if (GRID.equals(state)) {
                return "&#128340; Світло було " + hour + "год " + minutes + "хв<br/>";
            }
            if (GENERATOR.equals(state)) {
                return "&#128340; Мережа стабілізувалась за "+hour+"год "+minutes+"хв<br/>";
            }
            if (BATTERY.equals(state)) {
                return "&#128340; Інвертор працював "+hour+"год "+minutes+"хв<br/>";
            }
            return "";
        }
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
