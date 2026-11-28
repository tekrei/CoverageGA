package cga.data;

public class Hotspot extends Circle {
	public Hotspot(final int id, final float x, final float y) {
		super(id, x, y);
	}

	@Override
	public String toString() {
		return "Hotspot " + super.toString();
	}
}
