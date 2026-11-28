package cga.data.ga;

public class Movement {
	private int xInc;
	private int yInc;

	public Movement(final int xInc, final int yInc) {
		this.xInc = xInc;
		this.yInc = yInc;
	}

	public Movement copy() {
		return new Movement(this.xInc, this.yInc);
	}

	public int getXInc() {
		return xInc;
	}

	public int getYInc() {
		return yInc;
	}

	public void setXInc(final int xInc) {
		this.xInc = xInc;
	}

	public void setYInc(final int yInc) {
		this.yInc = yInc;
	}

	@Override
	public String toString() {
		return xInc + " " + yInc;
	}
}
