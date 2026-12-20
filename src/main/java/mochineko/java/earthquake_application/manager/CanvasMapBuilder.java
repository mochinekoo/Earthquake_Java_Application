package mochineko.java.earthquake_application.manager;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import org.geotools.api.data.SimpleFeatureSource;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.filter.Filter;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.geotools.referencing.crs.DefaultGeographicCRS;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Polygon;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CanvasMapBuilder {

    private record Layer(List<Geometry> geometries, Paint paint, double lineWidth, boolean fill) {}

    private record MarkImage(Image image, double latitude, double longitude) {}

    private final SimpleFeatureSource featureSource;
    private final List<Layer> layers = new ArrayList<>();
    private final List<MarkImage> images = new ArrayList<>();
    private ReferencedEnvelope envelope;

    private double scale, offsetX, offsetY;

    public CanvasMapBuilder(SimpleFeatureSource source) {
        this.featureSource = source;
    }

    public SimpleFeatureSource getMapFeatureSource() {
        return featureSource;
    }

    public CanvasMapBuilder addFill(Color color, double opacity, Filter filter) {
        Color c = new Color(color.getRed(), color.getGreen(), color.getBlue(), opacity);
        layers.add(new Layer(loadGeometries(filter), c, 0, true));
        return this;
    }

    public CanvasMapBuilder addStroke(Color color, double thickness, Filter filter) {
        layers.add(new Layer(loadGeometries(filter), color, thickness, false));
        return this;
    }

    public CanvasMapBuilder addImage(Image image, double latitude, double longitude) {
        images.add(new MarkImage(image, latitude, longitude));
        return this;
    }

    private List<Geometry> loadGeometries(Filter filter) {
        List<Geometry> result = new ArrayList<>();
        try {
            SimpleFeatureCollection collection = (filter != null)
                    ? featureSource.getFeatures(filter)
                    : featureSource.getFeatures();
            try (SimpleFeatureIterator it = collection.features()) {
                while (it.hasNext()) {
                    SimpleFeature feature = it.next();
                    Object geom = feature.getDefaultGeometry();
                    if (geom instanceof Geometry g) result.add(g);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    public CanvasMapBuilder setDrawArea(List<ReferencedEnvelope> drawAreas) {
        double xMin = Double.MAX_VALUE, xMax = -Double.MAX_VALUE;
        double yMin = Double.MAX_VALUE, yMax = -Double.MAX_VALUE;
        for (ReferencedEnvelope env : drawAreas) {
            xMin = Math.min(xMin, env.getMinX());
            xMax = Math.max(xMax, env.getMaxX());
            yMin = Math.min(yMin, env.getMinY());
            yMax = Math.max(yMax, env.getMaxY());
        }
        this.envelope = new ReferencedEnvelope(xMin, xMax, yMin, yMax, DefaultGeographicCRS.WGS84);
        return this;
    }

    public CanvasMapBuilder setEnvelope(ReferencedEnvelope envelope) {
        this.envelope = envelope;
        return this;
    }

    public ReferencedEnvelope getEnvelope() {
        return envelope;
    }

    public void draw(GraphicsContext gc) {
        draw(gc, true, true);
    }

    public void draw(GraphicsContext gc, boolean drawFill, boolean drawStroke) {
        double width = gc.getCanvas().getWidth();
        double height = gc.getCanvas().getHeight();
        updateTransform(width, height);
        if (envelope == null) {
            envelope = new ReferencedEnvelope(featureSource.getSchema().getCoordinateReferenceSystem());
            try {
                envelope = featureSource.getBounds();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        gc.save();
        gc.setFillRule(FillRule.EVEN_ODD);
        gc.setLineJoin(StrokeLineJoin.ROUND);

        for (Layer layer : layers) {
            gc.beginPath();
            for (Geometry geom : layer.geometries()) {
                if (!envelope.intersects(geom.getEnvelopeInternal())) continue; // 範囲外はスキップ
                appendGeometry(gc, geom, layer.fill());
            }
            if (layer.fill()) {
                gc.setFill(layer.paint());
                gc.fill();
            } else {
                gc.setStroke(layer.paint());
                gc.setLineWidth(layer.lineWidth());
                gc.stroke();
            }
        }

        for (MarkImage mark : images) {
            double x = toX(mark.longitude()) - mark.image().getWidth() / 2.0;
            double y = toY(mark.latitude()) - mark.image().getHeight() / 2.0;
            gc.drawImage(mark.image(), x, y);
        }

        gc.restore();
    }

    private void updateTransform(double width, double height) {
        double sx = width / envelope.getWidth();
        double sy = height / envelope.getHeight();
        scale = Math.min(sx, sy);
        offsetX = (width - envelope.getWidth() * scale) / 2.0;
        offsetY = (height - envelope.getHeight() * scale) / 2.0;
    }

    public double toLon(double x) {
        return envelope.getMinX() + (x - offsetX) / scale;
    }

    public double toLat(double y) {
        return envelope.getMaxY() - (y - offsetY) / scale;
    }

    private double toX(double lon) {
        return offsetX + (lon - envelope.getMinX()) * scale;
    }

    private double toY(double lat) {
        return offsetY + (envelope.getMaxY() - lat) * scale; // 緯度は上が大きいので反転
    }

    private void appendGeometry(GraphicsContext gc, Geometry geom, boolean fill) {
        for (int i = 0; i < geom.getNumGeometries(); i++) {
            Geometry g = geom.getGeometryN(i);
            if (g instanceof Polygon polygon) {
                appendLine(gc, polygon.getExteriorRing(), true);
                for (int h = 0; h < polygon.getNumInteriorRing(); h++) {
                    appendLine(gc, polygon.getInteriorRingN(h), true);
                }
            } else if (g instanceof LineString line) {
                appendLine(gc, line, fill);
            }
        }
    }

    private void appendLine(GraphicsContext gc, LineString line, boolean close) {
        Coordinate[] coords = line.getCoordinates();
        if (coords.length == 0) return;
        gc.moveTo(toX(coords[0].x), toY(coords[0].y));
        for (int i = 1; i < coords.length; i++) {
            gc.lineTo(toX(coords[i].x), toY(coords[i].y));
        }
        if (close) gc.closePath();
    }

    public static void addCredit(GraphicsContext gc, String creditText) {
        final double STROKE_SIZE = 3.0;
        final double TEXT_SIZE = 15;
        final double START_Y = 50;

        gc.save();
        gc.setFont(Font.font("SansSerif", TEXT_SIZE));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setLineJoin(StrokeLineJoin.ROUND);

        String[] lines = creditText.split("\n");
        for (int i = 0; i < lines.length; i++) {
            double y = START_Y + TEXT_SIZE * i;
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(STROKE_SIZE);
            gc.strokeText(lines[i], 10, y);
            gc.setFill(Color.WHITE);
            gc.fillText(lines[i], 10, y);
        }
        gc.restore();
    }

}
