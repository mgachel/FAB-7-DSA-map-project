package ug.navigate;


/**
 * TrafficModel applies a simple time-of-day multiplier to travel time.
 * We'll start with OFF_PEAK only; later we'll add MORNING/MIDDAY/EVENING.
 */

public class TrafficModel {
    public enum Period {OFF_PEAK, MORNING, MIDDAY, EVENING}
    
    private final Period period;
    
    public TrafficModel(Period period) {
        this.period = period;
    }

    public double factor() {
        return switch (period) {
            case MORNING -> 1.25;
            case MIDDAY -> 1.10; 
            case EVENING -> 1.30;
            default -> 1.0;
        };
    }

    public double edgeMinutes(Edge e){
        double hours = (e.distanceM / 1000.0)/ e.baseSpeedKmh;
        return hours * 60.0 * factor(); // convert to minutes and apply factor
    }
}
