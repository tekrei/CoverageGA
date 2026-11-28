package cga.data;

public class Arc {
	private static final float EPSILON = 1e-5f;
	private float alpha;
	private float beta;
	private int coverage = 1;

	public Arc(final float alpha, final float beta) {
		this.alpha = alpha;
		this.beta = beta;
	}

	public Arc mergeArcs(final Arc arc) {
		if (arc == null || beta < arc.getAlpha() || arc.getBeta() < alpha) {
			return null;
		}
		final float a = Math.min(alpha, arc.getAlpha());
		final float b = Math.max(beta, arc.getBeta());
		return new Arc(a, b);
	}

	public Arc getIntersection(final Arc arc) {
		if (arc == null) {
			return null;
		}
		final Arc arcToReturn;
		if (alpha < arc.getAlpha()) {
			if (beta < arc.getAlpha()) {
				return null;
			} else if (beta > arc.getBeta()) {
				arcToReturn = new Arc(arc.getAlpha(), arc.getBeta());
			} else {
				arcToReturn = new Arc(arc.getAlpha(), beta);
			}
		} else {
			if (alpha > arc.getBeta() && beta > arc.getBeta()) {
				return null;
			}
			if (beta > arc.getBeta()) {
				arcToReturn = new Arc(alpha, arc.getBeta());
			} else {
				arcToReturn = new Arc(alpha, beta);
			}
		}
		return canBeDiscarded(arcToReturn) ? null : arcToReturn;
	}

	public Arc[] getIntersectionDifference(final Arc arc) {
		final Arc[] difference = new Arc[2];
		final Arc intersection = this.getIntersection(arc);

		if (intersection == null) {
			difference[0] = new Arc(this.alpha, this.beta);
			return difference;
		}

		if (this.isEqual(intersection)) {
			return null;
		}

		if (alpha < intersection.getAlpha()) {
			difference[0] = new Arc(alpha, intersection.getAlpha());
			if (beta > intersection.getBeta()) {
				difference[1] = new Arc(intersection.getBeta(), beta);
			}
		} else if (beta > intersection.getBeta()) {
			difference[0] = new Arc(intersection.getBeta(), beta);
		} else {
			return null;
		}

		for (int i = 0; i < difference.length; i++) {
			if (difference[i] != null && canBeDiscarded(difference[i])) {
				difference[i] = null;
			}
		}
		return difference;
	}

	public float getAlpha() {
		return alpha;
	}

	public void setAlpha(final float alpha) {
		this.alpha = alpha;
	}

	public float getBeta() {
		return beta;
	}

	public void setBeta(final float beta) {
		this.beta = beta;
	}

	@Override
	public String toString() {
		return "Alpha:" + Math.toDegrees(alpha) + " Beta:" + Math.toDegrees(beta) + " Coverage:" + coverage + "\n";
	}

	public boolean isEqual(final Arc arc) {
		if (arc == null) {
			return false;
		}
		return Math.abs(this.alpha - arc.getAlpha()) < EPSILON && Math.abs(this.beta - arc.getBeta()) < EPSILON;
	}

	public int getCoverage() {
		return coverage;
	}

	public void setCoverage(final int coverage) {
		this.coverage = coverage;
	}

	private boolean canBeDiscarded(final Arc arc) {
		return Math.abs(arc.getBeta() - arc.getAlpha()) < EPSILON;
	}
}
