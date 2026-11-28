package cga.data;

public class Parameter {
	private int areaHeight;
	private int areaWidth;
	public int kCovered;
	public int sensorRadius;
	public int totalArea;
	public int movementLimit = 3;

	public int getAreaHeight() {
		return areaHeight;
	}

	public int getAreaWidth() {
		return areaWidth;
	}

	public int getTotalArea() {
		return totalArea;
	}

	public void setAreaHeight(final int areaHeight) {
		this.areaHeight = areaHeight;
		this.totalArea = this.areaWidth * this.areaHeight;
	}

	public void setAreaWidth(final int areaWidth) {
		this.areaWidth = areaWidth;
		this.totalArea = this.areaWidth * this.areaHeight;
	}

	@Override
	public String toString() {
		return "A(" + areaWidth + "," + areaHeight + ")=" + totalArea
				+ " kCovered:" + kCovered + " Radius:" + sensorRadius
				+ " movementLimit:" + movementLimit;
	}
}
