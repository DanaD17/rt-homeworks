package ssatr.service;

public class DeviceState {

    private double lastTemperature;
    private long lastMessageTime;
    private int alarmCount;

    public DeviceState() {
        this.lastTemperature = 0.0;
        this.lastMessageTime = 0;
        this.alarmCount = 0;
    }

    public double getLastTemperature() {
        return lastTemperature;
    }

    public void setLastTemperature(double lastTemperature) {
        this.lastTemperature = lastTemperature;
    }

    public long getLastMessageTime() {
        return lastMessageTime;
    }

    public void setLastMessageTime(long lastMessageTime) {
        this.lastMessageTime = lastMessageTime;
    }

    public int getAlarmCount() {
        return alarmCount;
    }

    public void incrementAlarmCount() {
        this.alarmCount++;
    }
}