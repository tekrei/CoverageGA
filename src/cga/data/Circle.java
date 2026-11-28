package cga.data;

import java.awt.geom.Point2D;
import java.util.List;

public class Circle {
	private int id;
	private final Point2D.Float point;

	public Circle(final int id, final float x, final float y) {
		this.id = id;
		this.point = new Point2D.Float(x, y);
	}

	public float computeArcAngle(final Circle circle) {
		final float distance = (float) point.distance(circle.getPoint());
		if (distance == 0f) {
			return (float) Math.PI;
		}
		final float ratio = Math.min(1.0f, distance / (2.0f * SensorInfo.getInstance().parameter.sensorRadius));
		return (float) Math.acos(ratio);
	}

	public float distance(final Circle circle) {
		return (float) point.distance(circle.getPoint());
	}

	public int getId() {
		return id;
	}

	public Point2D.Float[] getIntersectionPoints(final Circle circle) {
		final float dx = circle.getPoint().x - point.x;
		final float dy = circle.getPoint().y - point.y;
		final float d2 = dx * dx + dy * dy;
		final float d = sqrt(d2);
		final float r = SensorInfo.getInstance().parameter.sensorRadius;

		if (d > 2.0f * r || d == 0.0f) {
			return null;
		}

		final float a = d2 / (2.0f * d);
		final float hSq = r * r - a * a;
		if (hSq < 0.0f) {
			return null;
		}
		final float h = sqrt(hSq);
		final float x2 = point.x + a * dx / d;
		final float y2 = point.y + a * dy / d;

		final float paX = x2 + h * dy / d;
		final float paY = y2 - h * dx / d;
		final float pbX = x2 - h * dy / d;
		final float pbY = y2 + h * dx / d;

		return new Point2D.Float[] { new Point2D.Float(paX, paY), new Point2D.Float(pbX, pbY) };
	}

	public Point2D.Float getPoint() {
		return point;
	}

	public float getX() {
		return point.x;
	}

	public float getY() {
		return point.y;
	}

	public void intersect(final Circle circle, final List<Arc> intersections) {
		final double twoPi = 2.0 * Math.PI;
		if (Float.compare(this.getX(), circle.getX()) == 0 && Float.compare(this.getY(), circle.getY()) == 0) {
			intersections.add(new Arc(0f, (float) twoPi));
			return;
		}

		final float distance = this.distance(circle);
		final float r = SensorInfo.getInstance().parameter.sensorRadius;
		if (distance > 2.0f * r) {
			return;
		}

		final double cosVal = Math.max(-1.0, Math.min(1.0, distance / (2.0 * r)));
		final float offset = (float) Math.acos(cosVal);

		double slope = Math.atan2(circle.getY() - getY(), circle.getX() - getX()) + twoPi;
		if (slope >= twoPi) {
			slope -= twoPi;
		}

		float alpha = (float) (slope - offset);
		if (alpha < 0f) {
			alpha += (float) twoPi;
		}

		float beta = (float) (slope + offset);
		if (beta > twoPi) {
			beta -= (float) twoPi;
		}

		if (alpha > beta) {
			intersections.add(new Arc(0f, beta));
			intersections.add(new Arc(alpha, (float) twoPi));
		} else {
			intersections.add(new Arc(alpha, beta));
		}
	}

	public void setId(final int id) {
		this.id = id;
	}

	public void setX(final float x) {
		point.x = x;
	}

	public void setY(final float y) {
		point.y = y;
	}

	protected float sqrt(final float number) {
		return (float) Math.sqrt(number);
	}

	@Override
	public String toString() {
		return "id:" + id + " x:" + point.x + " y:" + point.y;
	}
}
