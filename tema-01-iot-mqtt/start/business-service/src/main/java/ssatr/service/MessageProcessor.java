package ssatr.service;

import java.util.concurrent.BlockingQueue;

/**
 * Preia mesajele de un anumit tip ("telemetry", "alarm" sau "status") din coada
 * inbox, le salvează și actualizează dashboard-ul.
 *
 * Formatul mesajelor (câmpuri separate prin ";"):
 *   telemetry:  deviceId;timestamp;temperatura
 *   alarm:      deviceId;timestamp;temperatura;prag
 *   status:     deviceId;timestamp;text
 */
public class MessageProcessor implements Runnable {

    private final String kind;
    private final BlockingQueue<String> inbox;
    private final CsvStorage storage;
    private final Dashboard dashboard;

    public MessageProcessor(String kind, BlockingQueue<String> inbox, CsvStorage storage, Dashboard dashboard) {
        this.kind = kind;
        this.inbox = inbox;
        this.storage = storage;
        this.dashboard = dashboard;
    }

    @Override
    public void run() {
        // TODO 4: într-o buclă:
        //   - preluați un mesaj: inbox.take()
        //   - salvați mesajul în fișierul CSV: storage.append(kind, mesaj)
        //     (CsvStorage este gata implementată)
        //   - actualizați dashboard-ul, în funcție de kind
        //   - alarmele și confirmările se afișează imediat în consolă
        //   - un mesaj greșit (format invalid) nu trebuie să oprească thread-ul

        while (!Thread.currentThread().isInterrupted()) {

            try {
                String message = inbox.take();

                try {
                    String[] parts = message.split(";", 3);

                    if (parts.length < 3) {
                        throw new IllegalArgumentException("Format invalid");
                    }

                    String deviceId = parts[0];
                    long timestamp = Long.parseLong(parts[1]);

                    if (deviceId.isBlank() || timestamp <= 0) {
                        throw new IllegalArgumentException("Date invalide");
                    }

                    switch (kind) {

                        case "telemetry": {
                            if (parts.length != 3) {
                                throw new IllegalArgumentException("Format telemetry invalid");
                            }

                            double temperature = Double.parseDouble(parts[2]);

                            if (!Double.isFinite(temperature)) {
                                throw new IllegalArgumentException("Temperatura invalida");
                            }

                            storage.append(kind, message);

                            dashboard.updateTelemetry(
                                    deviceId, timestamp, temperature);

                            break;
                        }

                        case "alarm": {
                            String[] alarmParts = message.split(";");

                            if (alarmParts.length != 4) {
                                throw new IllegalArgumentException("Format alarm invalid");
                            }

                            double temperature = Double.parseDouble(alarmParts[2]);
                            double threshold = Double.parseDouble(alarmParts[3]);

                            if (!Double.isFinite(temperature) ||
                                    !Double.isFinite(threshold)) {
                                throw new IllegalArgumentException("Valori invalide");
                            }

                            storage.append(kind, message);

                            dashboard.updateAlarm(
                                    deviceId, timestamp, temperature);

                            System.out.println("[ALARM] " + message);

                            break;
                        }

                        case "status": {
                            if (parts.length != 3 || parts[2].isBlank()) {
                                throw new IllegalArgumentException("Format status invalid");
                            }

                            storage.append(kind, message);

                            dashboard.updateStatus(deviceId, timestamp);

                            System.out.println("[STATUS] " + parts[2]);

                            break;
                        }

                        default:
                            throw new IllegalArgumentException(
                                    "Tip de mesaj necunoscut: " + kind);
                    }

                } catch (IllegalArgumentException e) {
                    System.err.println(
                            "Mesaj invalid (" + kind + "): " +
                                    message + " - " + e.getMessage());
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

    }
}
