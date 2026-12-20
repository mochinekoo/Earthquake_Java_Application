package mochineko.java.earthquake_application.manager;

import org.geotools.geometry.jts.ReferencedEnvelope;
import org.geotools.referencing.crs.DefaultGeographicCRS;

public class CanvasMapViewport {

    private ReferencedEnvelope envelope;
    private ReferencedEnvelope home;
    private final ReferencedEnvelope national;
    private boolean showingNational = false;

    public CanvasMapViewport(ReferencedEnvelope home, ReferencedEnvelope national) {
        this.home = new ReferencedEnvelope(home);
        this.national = new ReferencedEnvelope(national);
        this.envelope = new ReferencedEnvelope(home);
    }

    public ReferencedEnvelope get() { return envelope; }

    public void setHome(ReferencedEnvelope newHome) {
        this.home = new ReferencedEnvelope(newHome);
        reset();
    }

    public void reset() {
        envelope = new ReferencedEnvelope(home);
        showingNational = false;
    }

    public void showNational() {
        envelope = new ReferencedEnvelope(national);
        showingNational = true;
    }

    public void toggle() {
        if (showingNational) reset(); else showNational();
    }

    public void zoom(double factor, double lon, double lat) {
        double newW = envelope.getWidth() / factor;
        double newH = envelope.getHeight() / factor;

        double maxW = national.getWidth() * 1.5;
        double minW = national.getWidth() / 200.0;
        if (newW > maxW || newW < minW) return;

        double rx = (lon - envelope.getMinX()) / envelope.getWidth();
        double ry = (envelope.getMaxY() - lat) / envelope.getHeight();

        double minX = lon - newW * rx;
        double maxY = lat + newH * ry;
        envelope = new ReferencedEnvelope(minX, minX + newW, maxY - newH, maxY, DefaultGeographicCRS.WGS84);
        showingNational = false;
    }

    public void pan(double dLon, double dLat) {
        envelope = new ReferencedEnvelope(
                envelope.getMinX() + dLon, envelope.getMaxX() + dLon,
                envelope.getMinY() + dLat, envelope.getMaxY() + dLat,
                DefaultGeographicCRS.WGS84);
    }

}
