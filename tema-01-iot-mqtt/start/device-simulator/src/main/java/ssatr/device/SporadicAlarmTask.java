package ssatr.device;

import java.util.Locale;
import java.util.concurrent.BlockingQueue;

/**
 * TASK SPORADIC: tratează alarmele de temperatură.
 *
 * Evenimentele sosesc în coada alarmEvents (puse de taskul periodic).
 * Intervalul minim între sosiri este MIN_INTERARRIVAL_MS: între două eliberări
 * ale taskului (două alarme publicate) trebuie să treacă cel puțin atât.
 * Intervalul este impus de cod: evenimentele care sosesc mai des sunt
 * respinse, ca să nu fie inundat brokerul.
 */
public class SporadicAlarmTask implements Runnable {

    static final long MIN_INTERARRIVAL_MS = 5000;

    private final String deviceId;
    private final MqttConnection mqtt;
    private final BlockingQueue<Double> alarmEvents;
    private long lastRelease = 0;
    private final PeriodicTelemetryTask periodic;


    public SporadicAlarmTask(String deviceId, MqttConnection mqtt, BlockingQueue<Double> alarmEvents, PeriodicTelemetryTask periodic) {
        this.deviceId = deviceId;
        this.mqtt = mqtt;
        this.alarmEvents = alarmEvents;
        this.periodic = periodic;
    }

    @Override
    public void run() {
        // TODO 2: implementați taskul sporadic:
        //   - așteptați un eveniment: alarmEvents.take()
        //   - dacă de la ultima eliberare au trecut mai puțin de
        //     MIN_INTERARRIVAL_MS, respingeți evenimentul (afișați un mesaj)
        //   - altfel publicați pe Config.alarmTopic(deviceId) mesajul
        //     "deviceId;timestamp;temperatura;prag"
        //     (pragul curent poate fi transmis împreună cu temperatura sau
        //      citit din PeriodicTelemetryTask; alegeți și justificați în raport)
        //
        // Vezi exemplul exemple/01-taskuri/.../SporadicTaskExample.java


        while (!Thread.currentThread().isInterrupted()) {

            double temperature;

            try {
                // Așteaptă până când apare un eveniment în coadă
                temperature = alarmEvents.take();

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            // Verifică timpul trecut de la ultima eliberare
            long now = System.nanoTime();

            long elapsedMs = (now - lastRelease) / 1_000_000;

            // Respinge evenimentul dacă intervalul minim nu a fost respectat
            if (lastRelease != 0 && elapsedMs < MIN_INTERARRIVAL_MS) {

                System.out.println(
                        "Alarma respinsa: interval minim nerespectat."
                );
                continue;
            }

            // Construiește mesajul de alarmă
            long timestamp = System.currentTimeMillis();

            String message = String.format(
                    Locale.US,
                    "%s;%d;%.2f;%.2f",
                    deviceId,
                    timestamp,
                    temperature,
                    periodic.getThreshold()
            );

            // Publică alarma prin MQTT
            System.out.println("Publicare alarma: " + message);

            mqtt.publish(Config.alarmTopic(deviceId), message);

            // Actualizează momentul ultimei eliberări
            lastRelease = System.nanoTime();
        }
    }
}
