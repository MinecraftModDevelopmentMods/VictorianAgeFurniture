package zone.moddev.mc.victorianagefurniture;

import zone.moddev.mc.skysfurniturecore.api.seating.SeatDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition;
import zone.moddev.mc.skysfurniturecore.api.seating.SeatFrameDefinition.BackAlignment;

/** One broad seat with a carved back and two padded wooden arms. */
public final class Armchair extends VictorianSeat {
	private static final SeatDefinition DESIGN = SeatDefinition.builder()
		.frame(SeatFrameDefinition.builder()
			.seatWidthPixels(16)
			.seatDepthPixels(14)
			.centreZPixels(7.5)
			.seatTopHeightPixels(7)
			.seatThicknessPixels(1.5)
			.cushionThicknessPixels(2)
			.backHeightAboveSeatPixels(17)
			.backThicknessPixels(3)
			.backAlignment(BackAlignment.CENTRED)
			.armWidthPixels(1.5)
			.armHeightAboveSeatPixels(5.5)
			.riderInsetPixels(3.2)
			.modelFacesSouth()
			.build())
		.build();

	Armchair() {
		super(DESIGN);
	}
}
