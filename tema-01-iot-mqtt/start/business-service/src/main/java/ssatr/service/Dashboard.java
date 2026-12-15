package ssatr.service;

import java.util.HashMap;
import java.util.Map;

/**
 * Ultima stare cunoscută a fiecărui device: ultima temperatură, momentul
 * ultimului mesaj, numărul de alarme etc.
 *
 * Este actualizată de thread-urile MessageProcessor și citită de CommandConsole,
 * deci accesul trebuie sincronizat.
 */
public class Dashboard {

    // TODO 5: alegeți structura de date pentru starea device-urilor
    //   (de exemplu un Map<String, ...> cu cheia deviceId)
    //   și adăugați metodele de actualizare apelate din MessageProcessor.

    private final Map<String, DeviceState> devices = new HashMap<>();

    public synchronized void updateTelemetry(String deviceId, long timestamp, double temperature) {
        DeviceState state = devices.computeIfAbsent(deviceId, id -> new DeviceState());

        state.setLastTemperature(temperature);
        state.setLastMessageTime(timestamp);
    }

    public synchronized void updateAlarm(String deviceId, long timestamp, double temperature) {
        DeviceState state = devices.computeIfAbsent(deviceId, id -> new DeviceState());

        state.setLastTemperature(temperature);
        state.setLastMessageTime(timestamp);
        state.incrementAlarmCount();
    }

    public synchronized void updateStatus(String deviceId, long timestamp) {
        DeviceState state = devices.computeIfAbsent(deviceId, id -> new DeviceState());

        state.setLastMessageTime(timestamp);
    }


    /** Afișează un tabel cu starea tuturor device-urilor. */
    public void print() {
        // TODO 5: afișați câte un rând pentru fiecare device, de exemplu:
        //   DEVICE     TEMP    ULTIMUL MESAJ   ALARME
        //   device-1   23.41   acum 1 s        2
        System.out.println("\n========== DASHBOARD ==========");
        System.out.printf("%-12s %-10s %-20s %-10s%n",
                "DEVICE", "TEMP", "ULTIMUL MESAJ", "ALARME");

        long now = System.currentTimeMillis();

        for (Map.Entry<String, DeviceState> entry : devices.entrySet()) {
            String deviceId = entry.getKey();
            DeviceState state = entry.getValue();

            long secondsAgo = (now - state.getLastMessageTime()) / 1000;

            System.out.printf("%-12s %-10.2f acum %d s       %-10d%n",
                    deviceId,
                    state.getLastTemperature(),
                    secondsAgo,
                    state.getAlarmCount());
        }

        System.out.println("===============================\n");
    }
}
