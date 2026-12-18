package zone.moddev.mc.victorianagefurniture;

import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition;

/** The two stools share the same upholstered top and different leg heights. */
public final class PaddedStool extends VictorianSeat {
	private static final SeatDefinition SHORT = design(7, 3);
	private static final SeatDefinition TALL = design(13, 3.4);

	private static SeatDefinition design(double top, double inset) {
		return SeatDefinition.builder()
			.frame(SeatFrameDefinition.builder()
				.seatWidthPixels(12)
				.seatTopHeightPixels(top - 1.5)
				.seatThicknessPixels(1.25)
				.cushionThicknessPixels(1.5)
				.riderInsetPixels(inset)
				.modelFacesSouth()
				.build())
			.build();
	}

	private PaddedStool(SeatDefinition design) {
		super(design);
	}

	static PaddedStool shortStool() {
		return new PaddedStool(SHORT);
	}

	static PaddedStool tallStool() {
		return new PaddedStool(TALL);
	}
}
